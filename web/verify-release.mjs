import fs from 'node:fs';
import vm from 'node:vm';
import assert from 'node:assert/strict';
import crypto from 'node:crypto';
const {catalog:{families,recipes},marks}=vm.runInNewContext(['themes','library'].map(n=>fs.readFileSync('dist/'+n+'.js','utf8')).join('\n')+'\n;({catalog,marks})');
const assets=new Set(), ids=new Set();
families.forEach((f,i)=>f.ids.forEach(id=>{
 assert.equal(recipes[id].family,i);
 assert(!ids.has(id));ids.add(id);
 assets.add('set/'+id);
 for(const mode of ['','b'])assets.add('back/'+(id<12?'g'+id:'f'+i)+mode);
}));
assert.equal(ids.size,recipes.length);
marks.forEach(([n,t,k],i)=>{assert(n&&k>=-1&&k<8);assets.add('marks/'+Math.floor(i/100))});
for(let i=0;i<4;i++)for(let j=0;j<8;j++)for(let k=0;k<3;k++)assets.add('pet/'+i+'-'+j+'-'+k);
let frameCount=0;
for(let id=0;id<4;id++)for(let mood=0;mood<5;mood++)for(let gear=0;gear<3;gear++){
 const file='move/pal_'+id+'_'+mood+'_'+gear;
 const bytes=fs.readFileSync('dist/img/'+file+'.webp');
 assert.equal(bytes.readUInt32LE(4)+8,bytes.length,file);
 let frames=0,loop=false,end=12;
 while(end<bytes.length){
  const tag=bytes.toString('ascii',end,end+4),n=bytes.readUInt32LE(end+4);
  if(tag==='ANIM')loop=bytes.readUInt16LE(end+12)===0;
  if(tag==='ANMF'){frames++;assert(bytes.readUIntLE(end+20,3)>0,file)}
  end+=8+n+(n%2);
 }
 assert.equal(end,bytes.length);assert(loop,file);
 assert.equal(frames,[40,14,12,18,10][mood],file);frameCount+=frames;
 assets.add(file);
}
assert.equal(frameCount,1128);
for(const file of assets)assert.equal(fs.readFileSync('dist/img/'+file+'.webp').subarray(8,12).toString(),'WEBP',file);
const web=fs.readFileSync('dist/arc.js','utf8');
const release='https://github.com/trongcheckmateking/ARCTHEME/releases/download/v5.1/Arc-Studio-5.1.apk';
for(const line of fs.readFileSync('assets/SHA256SUMS','utf8').trim().split('\n')){
 const [hash,path]=line.split(/\s+/);
 assert.equal(crypto.createHash('sha256').update(fs.readFileSync('assets/'+path)).digest('hex'),hash);
}
assert(web.includes('href="'+release+'"'));
assert(web.includes('aria-label="Tải APK Arc Studio 5.1"'));
console.log({families:families.length,recipes:ids.size,logos:marks.length,images:assets.size,frames:frameCount});

// Exercise the widget helpers with fixed dates and no network.
const context=vm.createContext({
 document:{addEventListener(){},querySelector(){return {addEventListener(){}}},hidden:false},
 window:{addEventListener(){},matchMedia(){return {matches:false}}},setTimeout(){},Intl,
 localStorage:{getItem(){return '{"note":"<b>note</b>"}'},setItem(){}}
});
const loadScript=n=>fs.readFileSync('dist/'+n+'.js','utf8')+'\n';
const result=vm.runInContext(['themes','library','arc','widgets','pet'].map(loadScript).join('\n')+`
;(()=>{
 const fixture=widgetData();
 data.widgetThemes[12]={id:358};
 widgetSkin=false;
 return {days:[diffDays('2028-03-01','2028-02-28'),diffDays('2026-12-29','2026-12-29'),diffDays('2026-12-28','2026-12-29')],
  name:fixture[12][0],sample:fixture[6][2],wCount:fixture.length,available:new Set(wOrder).size,
  newCount:filters43[1][1].length,overridden:skinOf(12).id,generic:skinOf(11).id,
  zones:cities.map((c,i)=>wTime(i)),generated:fixture.every((w,i)=>wBox(w,i).includes('class="widget ')&&Boolean(art[w[1]]))};
})()`,context);
assert.deepEqual(Array.from(result.days),['Còn 2 ngày','Hôm nay','Đã qua 1 ngày']);
assert.equal(result.wCount,17);assert.equal(result.available,17);assert.equal(result.newCount,6);
assert.equal(result.overridden,358);assert.equal(result.generic,9);assert(result.generated);
assert.equal(result.name,'Đếm ngược');assert(!result.sample.includes('<b>note</b>'));
assert.equal(result.zones.length,17);
assert.equal(families.length,176);assert.equal(recipes.length,1048);
assert.equal(families.filter(g=>g.tags.includes(0)).length,12);
for(const k of [12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29]){
 const group=families.filter(g=>g.tags.includes(k));
 assert.equal(group.length,k<14?16:k<17?8:4);assert(group.every(g=>g.tags.includes(0)===(k>=27)&&g.ids.length===6));
}
assert.equal(vm.runInContext("new Set(order).size",context),176);
assert.equal(vm.runInContext("order.length",context),176);
assert(vm.runInContext("firstRow.every((f,i)=>F[f].tags.includes(i<12?27+i%3:21+i%6))",context));
assert.equal(families.filter(g=>g.tags.includes(11)).length,13);
console.log({widgets:result.wCount,added:result.newCount,cities:result.zones.length});

const testSamples=code=>JSON.parse(JSON.stringify(vm.runInContext(code,context)));
assert.deepEqual(testSamples("normalizeSamples([6,6,9999]).slice(0,3)"),[6,0,301]);
assert.deepEqual(testSamples("normalizeSamples([6,3,232]).slice(0,3)"),[6,3,232]);
assert.deepEqual(testSamples("(()=>{const items=[6,3,232];swapSample(items,0,3);return items})()"),[3,6,232]);
assert.equal(testSamples("new Set(normalizeSamples([1,2,3])).size"),8);
assert.deepEqual(testSamples("mainSet.slice(0,3)"),[0,301,13]);
// Every material keeps a stable target. The browser must not rewrite saved overrides.
const packs=vm.runInContext(`
(()=>{
 const before=JSON.stringify(data.common);
 const names=new Set(),slots=new Set();
 for(let id=0;id<R.length;id++){
  t={id};f=family(t);
  let file=packFile();
  if(!file.startsWith('Arc-'+String(f+1).padStart(2,'0')+'-')||!file.endsWith('.apk'))throw new Error(file);
  slots.add(file.split('-')[1]);names.add(packName());
 }
 t={id:358};f=family(t);data.apps[0]={id:9,logo:18,x:7,y:-3,scale:83,ink:'#123456'};
 const old=JSON.stringify(data.apps);preserve=true;
 const initial=packLook(0);preserve=false;
 const merged=packLook(0);
 appOnly=false;apply();appOnly=true;apply();
 return {slots:slots.size,names:names.size,unchanged:JSON.stringify(data.apps)===old&&JSON.stringify(data.common)===before,
    start:initial.id,material:merged.id,logo:merged.logo,x:merged.x,scale:merged.scale,file:packFile(),url:suffix(4)};
})()`,context);
assert.deepEqual(JSON.parse(JSON.stringify(packs)),{
 slots:176,names:176,unchanged:true,start:9,material:358,logo:18,x:7,scale:83,file:"Arc-62-senviet-hotay.apk",url:"/apk"
});
console.log('Theme pack checks',packs.slots,'independent IDs and',recipes.length,'variants');

// Pet state, day rollover, progress, escaping, permissions-free preview.
const petChecks=vm.runInContext(`(()=>{
 const d='2026-12-30',t=1798588800000;
 const p=petRead(1,t,d);
 [0,1,2].forEach(i=>petCare(p,i,t));
 const first=[p.xp,p.food,p.joy,p.energy,p.mask,petPose(p)];
 petCare(p,1,t);petCare(p,1,t);petCare(p,3,t);
 const frozen=p.food;petCare(p,2,t);
 const asleep=p.food===frozen&&p.asleep&&petPose(p)===4;
 petRead(1,t+4*intervalPet,d);
 const full=p.energy===100;
 petCare(p,3,t+4*intervalPet);
 petRead(1,t+48*intervalPet,'2026-12-31');
 const today=p.mask;petRead(1,t,d);petCare(p,2,t);
 const tired=petPose(p)===5;
 data.activePet=2;petRead(2).name='<p>Thỏ</p>';
 const safe=!petBox({id:9}).includes('<p>Thỏ</p>');
 return {first,xp:p.xp,asleep,full,today,tired,safe,other:petRead(2).xp};
})()`,context);
assert.deepEqual(JSON.parse(JSON.stringify(petChecks)),{
 first:[65,78,100,70,7,3],xp:68,asleep:true,full:true,today:0,tired:true,safe:true,other:0
});
console.log('Pet care passed');

const proof=testSamples(`(()=>{
 data.activePet=0;const a=petRead(0),time=Date.now(),w=widgetData();
 const defaults=companionIds.filter(miniEnabled);
 const ids=Array.from({length:17},(_,i)=>i);
 data.petWidgets48=63;
 const switches=ids.filter(i=>widgetCard(w[i],i).includes('data-a="petMini:'));
 powerMode=1;const charging=miniMood(3,a);
 powerMode=2;const low=miniMood(3,a);
 const clock=miniMood(4,a);
 petCare(a,0,time);
 const love=miniMood(3,a);
 petRead(0,time+replyDuration);
 const reset=miniMood(3,a);
 petCare(a,3,time+replyDuration);
 const sleeping=miniMood(3,a);
 const card=withMini(wBox(w[3],3,{id:9}),3,w[3][0]);
 const working=card.includes('petMini:3')&&card.includes('widget:3')&&card.includes('Đánh thức')&&card.includes('pal_0_4_0');
 data.petMove48=false;
 const still=petPic(1,0,69,true).includes('pet/1-0-1');
 data.petMove48=true;motionQuery.matches=true;
 const reduced=petPic(2,1,180,true).includes('pet/2-1-2');
 motionQuery.matches=false;data.petWidgets48=0;
 const none=ids.every(i=>!miniEnabled(i));
 return {defaults,switches,charging,low,clock,love,reset,sleeping,working,still,reduced,none};
})()`);
assert.deepEqual(proof,{defaults:[3,4],switches:[1,3,4,8,12,14],charging:3,low:6,clock:0,love:1,reset:6,sleeping:4,working:true,still:true,reduced:true,none:true});
console.log('Animation files, tap priority, power states, 6 widget switches and reduced motion passed');

const test50=vm.runInNewContext(fs.readFileSync('dist/gauge.js','utf8')+'\n;({skins50,power50,night50})');
assert.equal(new Set(test50.skins50).size,12);
for(const mode of [0,1,2,3])for(const plug of [true,false])for(const low of [5,15,50]){
 for(const level of [0,low,low+1,100])assert.equal(test50.power50({mode,plug,low,level}),[false,false,true,plug||level<=low][mode]);
}
for(const [from,until,n] of [[23,7,8],[10,13,3],[0,0,0],[23,0,1]]) {
 const hours=[...Array(24).keys()].filter(h=>test50.night50({night:true,from,until},h));
 assert.equal(hours.length,n);
 if(n>0)assert(hours.includes(from)&&!hours.includes(until));
}
assert(!test50.night50({night:false,from:23,until:7},1));
console.log('Mew 2.0 checks passed for twelve meters, 96 automatic switches and 4 sleep schedules');

// Compare against saved per-app styles, preserving each logo and its position by default.
const compareCheck=testSamples(`(()=>{
 const prev=JSON.stringify(data.apps),before=JSON.stringify(data.common);
 t={id:982};edit={id:1006,x:5,scale:95,logo:13};keys=[0,9];groupScope=false;
 const [a,b]=comparison51(0),[c,d]=comparison51(9);
 groupScope=true;const [,e]=comparison51(0);
 const same=prev===JSON.stringify(data.apps)&&before===JSON.stringify(data.common);
 return [a.id,b.id,b.logo,b.x,b.scale,c.id,d.id,e.logo,same,collectionHashes[27],collectionHashes[28],collectionHashes[29]];
})()`);
assert.deepEqual(compareCheck,[9,1006,18,7,83,9,1006,13,true,'#sac-viet','#bong-mem','#kinh-mau']);
assert.deepEqual(testSamples("order.slice(0,7)"),[0,164,168,172,165,169,173]);
let paints=0;
class Path {
 constructor(source){if(typeof source==='string')assert(!/NaN|undefined/.test(source))}
}
const primitive=(...a)=>{for(const n of a)if(typeof n==='number')assert(Number.isFinite(n));paints++};
for(const k of ['moveTo','lineTo','closePath','arc','ellipse','roundRect'])Path.prototype[k]=primitive;
const ctx=new Proxy({createLinearGradient:()=>({addColorStop:primitive})},{get:(t,k)=>t[k]??primitive});
const renderGauge=vm.runInNewContext(fs.readFileSync('dist/gauge.js','utf8')+'\n;gauge50',{Path2D:Path});
for(let k=0;k<12;k++)for(const step of [0,1,15,78,99,100])for(const charge of [true,false]){
 const n=paints;
 renderGauge({width:128,height:128,getContext:()=>ctx},k,step,charge,'#7dfaff',2.25,77);
 assert(paints>n);
}
console.log('Comparison, new routes and 144 canvas combinations passed');
assert.equal(testSamples("fresh51.length"),12);
assert.deepEqual(testSamples("fresh51.slice(0,6).map(group51)"),['Sắc Việt','Bông mềm','Kính màu','Sắc Việt','Bông mềm','Kính màu']);
assert.equal(testSamples("new Set(fresh51).size"),12);
assert(testSamples("widgetData()[0][2]").includes("12 chủ đề mới"));
assert(!fs.readFileSync('dist/pet.js','utf8').includes('Xem 24 bộ'));
