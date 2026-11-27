const html=htm.bind(React.createElement);
const {useState,useEffect}=React;
const categories=['GENERAL','TECHNICAL','ACCOUNT','BILLING'], priorities=['LOW','MEDIUM','HIGH'], states=['OPEN','IN_PROGRESS','RESOLVED'];
const label=s=>s.replaceAll('_',' ').toLowerCase();
const options=values=>values.map(v=>html`<option key=${v} value=${v}>${label(v)}</option>`);
const values=e=>Object.fromEntries(new FormData(e.currentTarget));
function App(){
 const [session,setSession]=useState(null),[page,go]=useState('login'),[rows,setRows]=useState([]),[ticket,setTicket]=useState(null);
 const [comments,setComments]=useState([]),[activity,setActivity]=useState([]),[error,fail]=useState(''),[busy,wait]=useState(false);
 const [filters,filter]=useState({status:'',priority:''});
 const admin=session?.user.role==='ADMIN';
 async function api(path,method='GET',body,token=session?.accessToken){
   const res=await fetch('/api/v1'+path,{method,headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},body:body?JSON.stringify(body):undefined});
   if(res.status===204)return;
   const data=await res.json();
   if(!res.ok){if(res.status===401 && session)logout();throw Error(data.message||'Request failed. Check the form and try again.');}
   return data;
 }
 function logout(){setSession(null);setRows([]);setTicket(null);filter({status:'',priority:''});go('login');}
 async function run(fn){if(busy)return;wait(true);fail('');try{await fn();}catch(e){fail(e.message);}finally{wait(false);}}
 async function list(s=session,f=filters){const path=s.user.role==='ADMIN'?'/admin/tickets?'+new URLSearchParams(f):'/tickets';setRows(await api(path,'GET',null,s.accessToken));go('list');}
 async function detail(id){const base='/tickets/'+id;const [t,c,a]=await Promise.all([api(base),api(base+'/comments'),api(base+'/activity')]);setTicket(t);setComments(c);setActivity(a);go('detail');}
 const button=(name,fn,cls='secondary')=>html`<button type="button" className=${cls} disabled=${busy} onClick=${()=>run(fn)}>${name}</button>`;
 const submit=(name)=>html`<button disabled=${busy}>${busy?'Working…':name}</button>`;
 const form=fn=>e=>{e.preventDefault();const data=values(e);const el=e.currentTarget;run(()=>fn(data,el));};
 const next={OPEN:'IN_PROGRESS',IN_PROGRESS:'RESOLVED',RESOLVED:'OPEN'};
 let view;
 if(!session){const register=page==='register';view=html`<section className="auth"><h1>${register?'Create account':'Sign in'}</h1><form key=${page} onSubmit=${form(async d=>{if(register){await api('/auth/register','POST',d);go('login');}else{const s=await api('/auth/login','POST',d);setSession(s);await list(s);}})}>
 ${register&&html`<label>Name<input name="name" required minLength="2" maxlength="100"/></label>`}
 <label>Email<input name="email" type="email" autoComplete="username" required/></label>
 <label>Password<input name="password" type="password" minLength=${register?12:1} autoComplete=${register?'new-password':'current-password'} required/></label>${submit(register?'Create account':'Sign in')}
 ${button(register?'Back to sign in':'Create an account',()=>go(register?'login':'register'))}</form></section>`;}
 else if(page==='list'){view=html`<div className="toolbar between"><h1>${admin?'Support queue':'My tickets'}</h1>${admin?button('Refresh',()=>list()):button('New ticket',()=>go('create'), '')}</div>
 ${admin&&html`<section><form className="toolbar" onSubmit=${form(async f=>{await list(session,f);filter(f);})}><label>Status<select name="status" defaultValue=${filters.status}><option value="">All statuses</option>${options(states)}</select></label><label>Priority<select name="priority" defaultValue=${filters.priority}><option value="">All priorities</option>${options(priorities)}</select></label>${submit('Apply filters')}</form></section>`}
 <section><h2>${rows.length} ${rows.length===1?'ticket':'tickets'}</h2>${rows.length?rows.map(t=>html`<button key=${t.id} className="row" disabled=${busy} onClick=${()=>run(()=>detail(t.id))}><small>#${t.id}</small><strong>${t.title}</strong>${admin&&t.owner}<span className="badge">${label(t.status)}</span><small>${label(t.priority)}</small></button>`):html`<p>No tickets to show.</p>`}</section>`;}
 else if(page==='create'||page==='edit'){const edit=page==='edit',t=edit?ticket:{};view=html`${button('← Tickets',()=>list())}<h1>${edit?'Edit ticket':'New ticket'}</h1><section><form onSubmit=${form(async d=>{const saved=await api(edit?'/tickets/'+t.id:'/tickets',edit?'PATCH':'POST',d);await detail(saved.id);})}><label>Title<input name="title" defaultValue=${t.title} required minLength="5" maxLength="150"/></label><label>Description<textarea aria-label="Description" name="description" defaultValue=${t.description} required minLength="10" maxLength="5000"/></label><label>Category<select name="category" defaultValue=${t.category}>${options(categories)}</select></label>${!edit&&html`<label>Priority<select name="priority" defaultValue="MEDIUM">${options(priorities)}</select></label>`}${submit(edit?'Save changes':'Create ticket')}</form></section>`;}
 else if(ticket){const t=ticket,base='/tickets/'+t.id;view=html`${button('← Tickets',()=>list())}<h1>${t.title}</h1><section><div className="toolbar"><strong>#${t.id} · ${t.owner}</strong><span className="badge">${label(t.status)}</span><small>${label(t.category)} · ${label(t.priority)} priority</small></div><p>${t.description}</p>
 ${admin?html`<div className="toolbar">${button('Move to '+label(next[t.status]),async()=>{await api('/admin'+base+'/status','PATCH',{status:next[t.status]});await detail(t.id);})}<form className="toolbar" onSubmit=${form(async d=>{await api('/admin'+base+'/priority','PATCH',d);await detail(t.id);})}><label>Priority<select name="priority" defaultValue=${t.priority}>${options(priorities)}</select></label>${submit('Save priority')}</form></div>`:t.status==='OPEN'&&html`<div className="toolbar">${button('Edit',()=>go('edit'))}${button('Delete',async()=>{if(confirm('Delete this ticket?')){await api(base,'DELETE');await list();}},'danger')}</div>`}</section>
 <section><h2>Conversation</h2>${comments.length?comments.map(c=>html`<article key=${c.id}><strong>${c.author}</strong><small>${new Date(c.created_at).toLocaleString()}</small><p>${c.body}</p></article>`):html`<p>No replies yet.</p>`}${t.status!=='RESOLVED'&&html`<form onSubmit=${form(async(d,el)=>{await api(base+'/comments','POST',d);el.reset();await detail(t.id);})}><label>Reply<textarea name="body" required maxLength="2000"/></label>${submit('Send reply')}</form>`}</section>
 <section><h2>Activity</h2>${activity.map(a=>html`<article key=${a.id}><strong>${a.detail}</strong><small>${a.actor} · ${new Date(a.created_at).toLocaleString()}</small></article>`)}</section>`;}
 return html`<header><strong>Relay</strong> Helpdesk <span>${session?.user.name}</span>${session&&button('Sign out',logout)}</header><main>${error&&html`<p role="alert" className="error">${error}</p>`}${view}</main>`;
}
ReactDOM.createRoot(document.getElementById('app')).render(html`<${App}/>`);