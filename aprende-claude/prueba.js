/* Prueba de extremo a extremo: juega todo el curso como un usuario. Uso: node prueba.js [carpeta-capturas] */
const {chromium}=require("playwright"),http=require("http"),fs=require("fs"),path=require("path");
const out=process.argv[2];
(async()=>{const srv=http.createServer((q,r)=>{const f=path.join(__dirname,q.url==="/"?"index.html":path.basename(q.url));if(!fs.existsSync(f)){r.writeHead(404);return r.end()}r.writeHead(200,{"content-type":f.endsWith("js")?"text/javascript":"text/html"});fs.createReadStream(f).pipe(r)}).listen(0);
const url="http://localhost:"+srv.address().port+"/",b=await chromium.launch(),errs=[];
const nueva=async o=>{const c=await b.newContext({reducedMotion:"reduce",...o}),p=await c.newPage();p.on("pageerror",e=>errs.push(e.message));await p.route(/googleapis|gstatic/,r=>r.abort());await p.goto(url);return p};
const juega=async(p,falla=0)=>p.evaluate(async falla=>{const $=i=>document.getElementById(i),z=()=>new Promise(r=>setTimeout(r,0)),EJ=[];CURSO.forEach(u=>u.l.forEach(l=>l.e.forEach(e=>EJ.push(e))));let n=0;
 if($("go")&&/Empezar/.test($("go").textContent))$("go").click();
 for(let k=0;k<60;k++){if(document.querySelector(".end"))return n;const q=document.querySelector("#pC .q")?.textContent||document.querySelector("#pC .apr h3").textContent,vis=[...document.querySelectorAll("#pC .opt,#pC .flow button")].map(x=>x.textContent);
  const e=EJ.find(x=>x.q===q&&(x.k!=="mc"||vis.includes(x.o[0])));if(!e)throw Error("sin ejercicio: "+q);const B=(t,r=document)=>[...r.querySelectorAll("#pC button")].find(x=>x.textContent===t&&!x.classList.contains("gone"));const mal=falla-->0;
  if(e.k==="mc")B(mal?e.o[1]:e.o[0]).click();if(e.k==="vf")B((mal?!e.a:e.a)?"Verdadero":"Falso").click();if(e.k==="ok")B((mal?!e.a:e.a)?"Permitir una vez":"Rechazar").click();
  if(e.k==="par")for(const [a,c] of e.p){B(a).click();B(c).click()}
  if(e.k==="ord"||e.k==="arma"){for(const t of mal?[...e.s].reverse():e.s)B(t).click()}
  if(e.k==="clas")for(const [t,c] of e.i){const f=[...document.querySelectorAll("#pC .opts>div")].find(x=>x.querySelector("p").textContent===t);f.querySelectorAll("button")[mal?1-c:c].click()}
  if(e.k==="caza")e.s.forEach(([t,m])=>{if(!!m!==mal)B(t).click()});
  if(e.k==="term"){$("tI").value=mal?"xyz":e.sol;$("tI").oninput()}
  if(["ord","arma","clas","caza","term"].includes(e.k))$("go").click();
  await z();const clase=$("pF").className,esp=mal&&e.k!=="par"?"no":"ok";if(!clase.includes(esp))throw Error("esperaba "+esp+": "+q);n++;$("go").click();await z()}throw Error("no termina")},falla);
const p=await nueva({viewport:{width:390,height:844}});let tot=0;
const foto=async(n,pg=p)=>{if(out)await pg.screenshot({path:path.join(out,n+".png")})};
await foto("1-inicio");
for(let i=0;i<27;i++){const id=await p.evaluate(()=>document.querySelector(".hello [data-les]").dataset.les);await p.click(".hello [data-les]");if(i===0)await foto("2-tip");tot+=await juega(p,i===1?2:0);if(i===0)await foto("3-fin");await p.click("#go")}
console.log("lecciones completas:",await p.evaluate(()=>Object.keys(JSON.parse(localStorage["aprende-claude"]).l).length),"ejercicios:",tot);
const antes=await p.evaluate(()=>localStorage["aprende-claude"]);await p.reload();console.log("persiste:",antes===await p.evaluate(()=>localStorage["aprende-claude"]));
await p.goto(url+"#practicar");await p.waitForSelector(".modes");await foto("4-practicar");await p.click("[data-modo=rep]");console.log("repasados:",await juega(p));await p.click("#go");
await p.click("[data-modo=rush]");console.log("contrarreloj abre:",await p.isVisible("#pC .opt"));await foto("5-rush");
await p.reload();await p.goto(url+"#laboratorio");await p.waitForSelector("#labT");await foto("6-lab");await p.goto(url+"#progreso");await p.waitForSelector(".badges");await foto("7-progreso");
const x=await nueva({viewport:{width:1280,height:900},colorScheme:"dark"});await foto("8-pc",x);await x.click('[data-exam="2"]');await juega(x,2);await x.click("#go");console.log("examen avanzado abre nivel:",await x.evaluate(()=>document.querySelectorAll(".lvl2 .lock").length)<=6);await x.click('[data-exam="0"]');await juega(x,4);console.log("reprueba con 73 %:",/Aún falta/.test(await x.textContent(".end")));
for(const w of [360,700,1280])for(const h of ["camino","practicar","laboratorio","progreso"]){const y=await nueva({viewport:{width:w,height:800}});await y.goto(url+"#"+h);const d=await y.evaluate(()=>document.documentElement.scrollWidth-innerWidth);if(d>0)errs.push(`desborde ${w} ${h}: ${d}`);await y.context().close()}
await b.close();srv.close();console.log(errs.length?"ERRORES: "+errs.join(" | "):"sin errores ni desbordes");process.exit(errs.length?1:0)})().catch(e=>{console.error(e);process.exit(1)});
