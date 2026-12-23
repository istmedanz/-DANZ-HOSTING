'use strict';
const http = require('http');
const fs = require('fs');
const path = require('path');
const { Worker } = require('worker_threads');

const ROOT = process.argv[2] || '/storage/emulated/0/DANZ-HOSTING';
const PROJECTS = path.join(ROOT, 'Projects');
const LOGS = path.join(ROOT, 'Logs');
fs.mkdirSync(PROJECTS, {recursive:true});
fs.mkdirSync(LOGS, {recursive:true});
const workers = new Map();

function log(name, line) {
  const file = path.join(LOGS, name + '.log');
  fs.appendFileSync(file, new Date().toISOString() + ' ' + String(line) + '\n');
}
function safeName(n) { return String(n || '').replace(/[^A-Za-z0-9_-]/g, '-'); }
const server = http.createServer((req, res) => {
  const u = new URL(req.url, 'http://127.0.0.1');
  const name = safeName(u.searchParams.get('name'));
  res.setHeader('Content-Type','application/json');
  if (u.pathname === '/status') {
    res.end(JSON.stringify({runtime:process.version, projects:[...workers.keys()]})); return;
  }
  if (u.pathname === '/start' && req.method === 'POST') {
    const dir = path.join(PROJECTS, name);
    if (!name || !fs.existsSync(dir)) { res.statusCode=404;res.end(JSON.stringify({error:'project_not_found'}));return; }
    if (workers.has(name)) { res.end(JSON.stringify({status:'already_running'}));return; }
    const pkgPath=path.join(dir,'package.json');
    let entry='main.js';
    if(fs.existsSync(pkgPath)){try{entry=require(pkgPath).main || 'index.js';}catch(e){}}
    const entryPath=path.resolve(dir,entry);
    if(!entryPath.startsWith(path.resolve(dir)+path.sep) || !fs.existsSync(entryPath)){res.statusCode=400;res.end(JSON.stringify({error:'entry_not_found'}));return;}
    const worker=new Worker(path.join(__dirname,'worker.js'),{workerData:{name,dir,entry:entryPath}});
    workers.set(name,worker);
    worker.on('message',m=>log(name,m));
    worker.on('error',e=>{log(name,'WORKER ERROR '+e.stack);workers.delete(name);});
    worker.on('exit',code=>{log(name,'WORKER EXIT '+code);workers.delete(name);});
    log(name,'START requested');
    res.end(JSON.stringify({status:'starting',name}));return;
  }
  if (u.pathname === '/stop' && req.method === 'POST') {
    const w=workers.get(name);
    if(!w){res.statusCode=404;res.end(JSON.stringify({error:'not_running'}));return;}
    w.terminate().then(()=>{workers.delete(name);log(name,'Stopped by panel');});
    res.end(JSON.stringify({status:'stopping',name}));return;
  }
  res.statusCode=404;res.end(JSON.stringify({error:'not_found'}));
});
server.listen(37291,'127.0.0.1',()=>console.log('DANZ Node manager listening on 127.0.0.1:37291'));
