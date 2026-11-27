package com.helpdesk;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.*;
import com.nimbusds.jwt.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/v1/auth")
class Auth {
    final JdbcClient db;
    final byte[] key;
    final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    Auth(JdbcClient db,@Value("${helpdesk.key}") String key) {
        this.db=db; this.key=key.getBytes(StandardCharsets.UTF_8);
        if(this.key.length<32) throw new IllegalArgumentException("JWT key must contain 32 bytes");
    }
    record Registration(String name,String email,String password){}
    record Login(String email,String password){}
    record Actor(long id,String name,String role){}
    static String clean(String value,int min,int max){
        String s=value==null?"":value.strip();
        if(s.length()<min || s.length()>max) throw new Problem(400,"Check the length of the highlighted or required fields.");
        return s;
    }
    @Bean ApplicationRunner provision(@Value("${helpdesk.admin-password}") String password){
        return args -> db.sql("insert into users(name,email,password_hash,role) values ('Support Admin','admin@helpdesk.local',?,'ADMIN') on conflict(email) do nothing")
            .param(passwords.encode(password)).update();
    }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    Actor register(@RequestBody Registration r){
        String email=clean(r.email,3,254).toLowerCase(Locale.ROOT);
        if(!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new Problem(400,"Enter a valid email address.");
        if(r.password==null || r.password.length()<12 || r.password.getBytes(StandardCharsets.UTF_8).length>72) throw new Problem(400,"Use at least 12 characters and at most 72 password bytes.");
        String name=clean(r.name,2,100);
        var id=db.sql("insert into users(name,email,password_hash,role) values (?,?,?,'USER') on conflict(email) do nothing returning id").param(name).param(email).param(passwords.encode(r.password)).query(Long.class).optional().orElseThrow(()->new Problem(409,"Email already registered."));
        return new Actor(id,name,"USER");
    }
    @PostMapping("/login") Map<String,Object> login(@RequestBody Login r) throws Exception {
        var row=db.sql("select * from users where email=?").param(clean(r.email,1,254).toLowerCase(Locale.ROOT)).query().listOfRows().stream().findFirst().orElseThrow(Auth::invalid);
        if(r.password==null || r.password.getBytes(StandardCharsets.UTF_8).length>72 || !passwords.matches(r.password,(String)row.get("password_hash"))) throw invalid();
        Actor a=new Actor(((Number)row.get("id")).longValue(),(String)row.get("name"),(String)row.get("role"));
        SignedJWT jwt=new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),new JWTClaimsSet.Builder().issuer("mini-helpdesk").subject(""+a.id).claim("name",a.name).claim("role",a.role).expirationTime(Date.from(Instant.now().plusSeconds(3600))).build());
        jwt.sign(new MACSigner(key));
        return Map.of("accessToken",jwt.serialize(),"user",a,"expiresInSeconds",3600,"tokenType","Bearer");
    }
    static Problem invalid(){return new Problem(401,"Invalid credentials or expired session.");}
    Actor actor(String header){
        try{
            if(header==null || !header.startsWith("Bearer ")) throw invalid();
            SignedJWT jwt=SignedJWT.parse(header.substring(7));
            var c=jwt.getJWTClaimsSet();
            if(!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(key)) || !"mini-helpdesk".equals(c.getIssuer()) || !c.getExpirationTime().after(new Date())) throw invalid();
            return new Actor(Long.parseLong(c.getSubject()),c.getStringClaim("name"),c.getStringClaim("role"));
        }catch(Exception e){throw invalid();}
    }
}
class Problem extends RuntimeException {
    final int status;
    Problem(int status,String message){super(message);this.status=status;}
}
@RestControllerAdvice
class ApiErrors {
    @ExceptionHandler(Problem.class)
    org.springframework.http.ResponseEntity<?> problem(Problem e){
        return org.springframework.http.ResponseEntity.status(e.status).body(Map.of("message",e.getMessage(),"code",e.status));
    }
}