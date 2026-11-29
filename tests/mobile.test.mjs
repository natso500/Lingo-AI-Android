import test from 'node:test';
import assert from 'node:assert/strict';
import vm from 'node:vm';
import fs from 'node:fs';
const asset=name=>fs.readFileSync(new URL('../app/src/main/assets/'+name,import.meta.url),'utf8');
function setup(host,path,platform,raw){
 const video={isConnected:true,currentTime:3,getBoundingClientRect:()=>({width:500,height:300,left:0,top:0,bottom:300}),textTracks:[],querySelectorAll:()=>[]};
 const context=vm.createContext({location:{hostname:host,pathname:path,origin:'https://'+host,href:'https://'+host+path},document:{querySelectorAll:()=>[video]},setInterval:()=>{},URL,AbortSignal,console});
 context.window=context;context.top=context;context.YouTubeCaptions={assetId:()=> 'abc12345678',read:async()=>raw};context.UdemyCaptions={assetId:()=> '123',read:async()=>raw};
 if(platform==='coursera')video.textTracks=[{language:'en',cues:raw.map(c=>({startTime:c.start,endTime:c.end,text:c.text}))}];
 vm.runInContext(asset('core.js'),context);vm.runInContext(asset('mobile.js'),context);return context;
}
const input=[{start:4,end:6,text:' Second '},{start:0,end:4,text:'First'},{start:6,end:5,text:'Invalid'}];
for(const [host,path,platform] of [['www.youtube.com','/watch?v=abc12345678','youtube'],['www.coursera.org','/learn/example/lecture/123/title','coursera'],['www.udemy.com','/course/a/learn/lecture/99','udemy']])test(platform+' extraction adapter, normalize and IDs',async()=>{
 const c=setup(host,path,platform,input);await c.LingoMobile.begin();const r=c.LingoMobile.result();assert.ok(r.key.startsWith(platform+':'));assert.deepEqual(JSON.parse(JSON.stringify(r.cues)),[{id:0,start:0,end:4,text:'First'},{id:1,start:4,end:6,text:'Second'}]);
});
test('empty subtitle file rejected',async()=>{const c=setup('www.youtube.com','/watch?v=abc12345678','youtube',[]);await c.LingoMobile.begin();assert.ok(c.LingoMobile.result().error);});
test('rejects lecture change during extraction',async()=>{const c=setup('www.udemy.com','/course/a/learn/lecture/99','udemy',input);c.UdemyCaptions.read=async()=>{c.location.pathname='/course/a/learn/lecture/100';return input;};await c.LingoMobile.begin();assert.ok(c.LingoMobile.result().error);});
test('clears old result',async()=>{const c=setup('www.youtube.com','/watch?v=abc12345678','youtube',input);await c.LingoMobile.begin();c.LingoMobile.clear();assert.equal(c.LingoMobile.result(),null);});
test('VTT parser reused',()=>{const c=setup('www.youtube.com','/watch?v=abc12345678','youtube',input);const cues=c.LingoCore.parse('WEBVTT\n\n00:00:01.000 --> 00:00:02.000\nHello');assert.equal(cues[0].text,'Hello');assert.equal(cues[0].start,1);});

// Test actual positioning against a simulated visible video and measured subtitle box.
async function visualSetup(host='www.youtube.com',path='/watch?v=abc12345678',platform='youtube'){
 const c=setup(host,path,platform,input);const v=c.document.querySelectorAll()[0];
 const overlay={style:{},hidden:true,textContent:'',getBoundingClientRect:()=>({height:40})};
 const body={append(el){el.parentNode=this;}};
 Object.assign(c.document,{body,createElement:()=>overlay});c.innerWidth=500;c.innerHeight=300;
 await c.LingoMobile.begin();const r=c.LingoMobile.result();r.cues[0].ar='النص المترجم';c.LingoMobile.show(r);
 return {c,v,overlay};
}
for(const [host,path,platform] of [['www.youtube.com','/watch?v=abc12345678','youtube'],['www.coursera.org','/learn/example/lecture/123/title','coursera'],['www.udemy.com','/course/a/learn/lecture/99','udemy']])test(platform+' caption appearance: top, center, bottom and font',async()=>{
 const {c,overlay}=await visualSetup(host,path,platform);
 c.LingoMobile.appearance(24,0);assert.equal(overlay.style.fontSize,'24px');assert.equal(overlay.style.top,'6px');assert.equal(overlay.hidden,false);
 c.LingoMobile.appearance(18,50);assert.equal(overlay.style.top,'130px');
 c.LingoMobile.appearance(36,100);assert.equal(overlay.style.top,'254px');assert.equal(overlay.style.fontSize,'36px');assert.match(overlay.textContent,/النص المترجم/);
});
test('caption appearance bounds and invalid input',async()=>{
 const {c,overlay}=await visualSetup();c.LingoMobile.appearance(100,200);assert.equal(overlay.style.fontSize,'36px');assert.equal(overlay.style.top,'254px');
 c.LingoMobile.appearance(-1,-1);assert.equal(overlay.style.fontSize,'12px');assert.equal(overlay.style.top,'6px');c.LingoMobile.appearance(NaN,'bad');assert.equal(overlay.style.fontSize,'12px');assert.equal(overlay.style.top,'6px');
});
test('caption follows visible bounds while scrolling; hides offscreen',async()=>{
 const {c,v,overlay}=await visualSetup();v.getBoundingClientRect=()=>({width:500,height:300,left:0,top:-150,bottom:150});c.LingoMobile.appearance(20,100);assert.equal(overlay.style.top,'104px');assert.equal(overlay.style.maxHeight,'138px');
 v.getBoundingClientRect=()=>({width:500,height:300,left:0,top:-400,bottom:-100});c.LingoMobile.appearance(20,100);assert.equal(overlay.hidden,true);
});
test('appearance changes do not clear translated text and dual toggle still works',async()=>{
 const {c,overlay}=await visualSetup();c.LingoMobile.appearance(20,25);assert.match(overlay.textContent,/First/);c.LingoMobile.dual(false);assert.equal(overlay.textContent,'النص المترجم');c.LingoMobile.dual(true);assert.match(overlay.textContent,/First/);
});
