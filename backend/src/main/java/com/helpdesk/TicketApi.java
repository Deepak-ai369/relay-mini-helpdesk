package com.helpdesk;

import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import jakarta.servlet.http.HttpServletRequest;

record TicketEvent(long ticket,long actor,String type,String detail){}
@Component
class ActivityLog {
    final JdbcClient db;
    ActivityLog(JdbcClient db){this.db=db;}
    @EventListener public void record(TicketEvent e){
        db.sql("insert into ticket_activity(ticket_id,actor_id,event_type,detail) values(?,?,?,?)")
          .param(e.ticket()).param(e.actor()).param(e.type()).param(e.detail()).update();
    }
}
@RestController
@RequestMapping("/api/v1")
@Transactional
class TicketApi {
    final JdbcClient db; final Auth auth; final HttpServletRequest request; final ApplicationEventPublisher events;
    TicketApi(JdbcClient db,Auth auth,HttpServletRequest request,ApplicationEventPublisher events){
        this.db=db;this.auth=auth;this.request=request;this.events=events;
    }
    static final String SELECT="select t.*,u.name as owner from tickets t join users u on u.id=t.owner_id where not t.deleted";
    static final Set<String> PRIORITIES=Set.of("LOW","MEDIUM","HIGH"), CATEGORIES=Set.of("GENERAL","TECHNICAL","ACCOUNT","BILLING"), STATES=Set.of("OPEN","IN_PROGRESS","RESOLVED");
    Auth.Actor actor(){return auth.actor(request.getHeader("Authorization"));}
    Auth.Actor require(String role){var a=actor();if(!role.equals(a.role()))throw new Problem(403,"Role does not permit this action.");return a;}
    static String choice(String s,Set<String> options){if(s==null || !options.contains(s))throw new Problem(400,"Choose a valid option.");return s;}
    Map<String,Object> find(long id,Auth.Actor a,boolean lock){
        return db.sql(SELECT+" and t.id=? and (?='ADMIN' or t.owner_id=?)"+(lock?" for update of t":"")).param(id).param(a.role()).param(a.id()).query().listOfRows().stream().findFirst().orElseThrow(()->new Problem(404,"Ticket unavailable."));
    }
    void event(long id,Auth.Actor a,String type,String detail){events.publishEvent(new TicketEvent(id,a.id(),type,detail));}
    record Draft(String title,String description,String category,String priority){}
    @PostMapping("/tickets") @ResponseStatus(HttpStatus.CREATED)
    Map<String,Object> create(@RequestBody Draft d){
        var a=require("USER");
        long id=db.sql("insert into tickets(owner_id,title,description,category,priority) values(?,?,?,?,?) returning id")
          .param(a.id()).param(Auth.clean(d.title,5,150)).param(Auth.clean(d.description,10,5000)).param(choice(d.category,CATEGORIES)).param(choice(d.priority==null?"MEDIUM":d.priority,PRIORITIES)).query(Long.class).single();
        event(id,a,"TICKET_CREATED","Ticket opened");return find(id,a,false);
    }
    @GetMapping("/tickets") List<?> mine(){return db.sql(SELECT+" and t.owner_id=? order by t.id desc").param(require("USER").id()).query().listOfRows();}
    @GetMapping("/admin/tickets") List<?> queue(@RequestParam(defaultValue="") String status,@RequestParam(defaultValue="") String priority){
        require("ADMIN");
        if(!status.isEmpty())choice(status,STATES);
        if(!priority.isEmpty())choice(priority,PRIORITIES);
        return db.sql(SELECT+" and (?='' or status=?) and (?='' or priority=?) order by t.id desc").param(status).param(status).param(priority).param(priority).query().listOfRows();
    }
    @GetMapping("/tickets/{id}") Map<String,Object> detail(@PathVariable long id){return find(id,actor(),false);}
    static void open(Map<String,Object> t){if(!"OPEN".equals(t.get("status")))throw new Problem(409,"Only open tickets can be edited or deleted.");}
    @PatchMapping("/tickets/{id}") Map<String,Object> edit(@PathVariable long id,@RequestBody Map<String,String> changes){
        var a=require("USER");var t=find(id,a,true);open(t);
        if(changes.isEmpty() || !Set.of("title","description","category").containsAll(changes.keySet()))throw new Problem(400,"Invalid edit fields.");
        String title=Auth.clean(changes.getOrDefault("title",(String)t.get("title")),5,150);
        String description=Auth.clean(changes.getOrDefault("description",(String)t.get("description")),10,5000);
        String category=choice(changes.getOrDefault("category",(String)t.get("category")),CATEGORIES);
        if(title.equals(t.get("title")) && description.equals(t.get("description")) && category.equals(t.get("category")))return t;
        db.sql("update tickets set title=?,description=?,category=?,updated_at=now() where id=?").param(title).param(description).param(category).param(id).update();
        event(id,a,"TICKET_UPDATED","Ticket details edited");return find(id,a,false);
    }
    @DeleteMapping("/tickets/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable long id){
        var a=require("USER");open(find(id,a,true));db.sql("update tickets set deleted=true where id=?").param(id).update();event(id,a,"TICKET_DELETED","Ticket deleted");
    }
    record Priority(String priority){} record Status(String status){} record Reply(String body){}
    @PatchMapping("/admin/tickets/{id}/priority") Map<String,Object> prioritize(@PathVariable long id,@RequestBody Priority p){
        var a=require("ADMIN");var t=find(id,a,true);choice(p.priority,PRIORITIES);
        if(!p.priority.equals(t.get("priority"))){
            db.sql("update tickets set priority=?,updated_at=now() where id=?").param(p.priority).param(id).update();
            event(id,a,"TICKET_UPDATED","Priority changed to "+p.priority);
        } return find(id,a,false);
    }
    @PatchMapping("/admin/tickets/{id}/status") Map<String,Object> transition(@PathVariable long id,@RequestBody Status s){
        var a=require("ADMIN");var t=find(id,a,true);choice(s.status,STATES);
        if(s.status.equals(t.get("status")))return t;
        if(!s.status.equals(Map.of("OPEN","IN_PROGRESS","IN_PROGRESS","RESOLVED","RESOLVED","OPEN").get(t.get("status"))))throw new Problem(409,"Invalid status transition.");
        db.sql("update tickets set status=?,updated_at=now(),resolved_at=case when ?='RESOLVED' then now() else null end where id=?").param(s.status).param(s.status).param(id).update();
        event(id,a,"STATUS_CHANGED","Status changed to "+s.status);
        if("RESOLVED".equals(s.status))event(id,a,"TICKET_RESOLVED","Ticket resolved");
        return find(id,a,false);
    }
    @GetMapping("/tickets/{id}/comments") List<?> comments(@PathVariable long id){find(id,actor(),false);return db.sql("select c.id,c.body,c.created_at,u.name as author from comments c join users u on u.id=c.author_id where ticket_id=? order by c.id").param(id).query().listOfRows();}
    @PostMapping("/tickets/{id}/comments") @ResponseStatus(HttpStatus.CREATED) Map<String,Object> comment(@PathVariable long id,@RequestBody Reply reply){
        var a=actor();var t=find(id,a,true);if("RESOLVED".equals(t.get("status")))throw new Problem(409,"Reopen this ticket before replying.");
        String body=Auth.clean(reply.body,1,2000);
        var row=db.sql("insert into comments(ticket_id,author_id,body) values(?,?,?) returning id,body,created_at").param(id).param(a.id()).param(body).query().singleRow();
        event(id,a,"COMMENT_ADDED","Comment added");var result=new HashMap<>(row);result.put("author",a.name());return result;
    }
    @GetMapping("/tickets/{id}/activity") List<?> activity(@PathVariable long id){find(id,actor(),false);return db.sql("select e.id,event_type,detail,e.created_at,u.name as actor from ticket_activity e join users u on u.id=e.actor_id where ticket_id=? order by e.id").param(id).query().listOfRows();}
}