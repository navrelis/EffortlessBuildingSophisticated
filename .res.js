// usage: node .res.js file pick1,pick2,... (o=ours,t=theirs,b=both ours first,B=both theirs first)
const fs=require('fs');const [f,p]=process.argv.slice(2);const picks=p.split(',');let i=0;
const L=fs.readFileSync(f,'utf8').split('\n');const out=[];let st=0,a=[],b=[];
for(const l of L){
 if(l.startsWith('<<<<<<<')){st=1;a=[];b=[];continue}
 if(st==1&&l.startsWith('=======')){st=2;continue}
 if(st==2&&l.startsWith('>>>>>>>')){const k=picks[Math.min(i++,picks.length-1)];
  out.push(...(k=='o'?a:k=='t'?b:k=='b'?[...a,...b]:[...b,...a]));st=0;continue}
 if(st==1)a.push(l);else if(st==2)b.push(l);else out.push(l);}
fs.writeFileSync(f,out.join('\n'));
