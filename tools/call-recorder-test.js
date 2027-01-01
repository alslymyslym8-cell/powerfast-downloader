// Needs Playwright and ffprobe: node tools/call-recorder-test.js browser/src/main/assets/pf_recorder.js OUT.webm
// Two calls inside one page are recorded; the file must hold both pictures and both tones (440 and 880 Hz).
const {chromium}=require('playwright'),fs=require('fs'),http=require('http');
(async()=>{
 const srv=http.createServer((q,r)=>{r.setHeader('content-type','text/html');r.end('<button id=b>x</button>')}).listen(0,'127.0.0.1');
 await new Promise(r=>setTimeout(r,100));
 const b=await chromium.launch(); const p=await b.newPage();
 const chunks=[];const log=[];
 await p.exposeBinding('__recv',(s,m)=>{const a=m.split(':');if(a[2]=='data')chunks[+a[3]]=Buffer.from(a[4],'base64');log.push(a[2]+a[3]);});
 const TOK='a'.repeat(32);
 await p.addInitScript(()=>{const et=new EventTarget();window.pfBridge=et;et.postMessage=function(m){window.__recv(m)};window.__order=m=>{et.dispatchEvent(new MessageEvent('message',{data:m}))}});
 await p.addInitScript(fs.readFileSync(process.argv[2],'utf8').replace('__PF_TOKEN__',TOK));
 await p.goto('http://127.0.0.1:'+srv.address().port); await p.click('#b');
 await p.evaluate(async()=>{
  async function call(color,freq){const c=document.createElement('canvas');c.width=640;c.height=360;const g=c.getContext('2d');let k=0;setInterval(()=>{g.fillStyle=color;g.fillRect(0,0,640,360);g.fillStyle='#fff';g.fillRect((k+=5)%600,100,40,40)},33);
   const A=new AudioContext(),o=A.createOscillator(),d=A.createMediaStreamDestination();o.frequency.value=freq;o.connect(d);o.start();
   const x=new RTCPeerConnection(),y=new RTCPeerConnection();x.onicecandidate=e=>e.candidate&&y.addIceCandidate(e.candidate);y.onicecandidate=e=>e.candidate&&x.addIceCandidate(e.candidate);
   [...c.captureStream(30).getTracks(),...d.stream.getTracks()].forEach(t=>x.addTrack(t));
   await x.setLocalDescription(await x.createOffer());await y.setRemoteDescription(x.localDescription);await y.setLocalDescription(await y.createAnswer());await x.setRemoteDescription(y.localDescription);return [x,y,y instanceof RTCPeerConnection]}
  window.c1=await call('#f00',440);window.c2=await call('#00f',880);});
 await p.waitForTimeout(1500); await p.evaluate(()=>__order('pfrec:start')); await p.waitForTimeout(5000); await p.evaluate(()=>__order('pfrec:stop')); await p.waitForTimeout(1000);
 fs.writeFileSync(process.argv[3],Buffer.concat(chunks)); console.log(log.join(' '), await p.evaluate(()=>c1[2])); await b.close(); srv.close();
})();
