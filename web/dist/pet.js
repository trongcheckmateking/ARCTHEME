'use strict';
// Same discrete half-hour simulation and daily care rules as Android's PetState.
const companions=['Mèo mướp','Cún Shiba','Thỏ sữa','Gấu trúc'];
const defaultNames=['Miu','Đậu','Bông','Trúc'];
const intervalPet=1800000,replyDuration=4800;
const companionIds=[3,4,1,8,12,14],powerLabels=['Đang dùng','Đang sạc','Pin yếu'];
let powerMode=0,replyTimer;
data.petMove48??=true;
if(!Number.isInteger(data.petWidgets48))data.petWidgets48=3;
const motionQuery=window.matchMedia?.('(prefers-reduced-motion: reduce)');
motionQuery?.addEventListener?.('change',()=>paintPet());
if(!Array.isArray(data.pet47))data.pet47=[];
if(!Number.isInteger(data.activePet)||!companions[data.activePet])data.activePet=0;
function petRead(id=data.activePet,now=Date.now(),today=machineDay()){
 const p=data.pet47[id]??={name:defaultNames[id],food:62,joy:72,energy:85,xp:0,day:today,mask:0,time:now,asleep:false,reply:0,until:0};
 if(today>p.day){p.day=today;p.mask=0}
 if(now<p.time){p.time=now;p.until=0}
 const steps=Math.floor((now-p.time)/intervalPet);
 if(steps>0){
  const n=Math.min(192,steps);
  p.food=Math.max(0,p.food-(p.asleep?1:2)*n);
  p.joy=Math.max(0,p.joy-n);
  p.energy=Math.min(100,Math.max(0,p.energy+(p.asleep?9:-1)*n));
  p.time+=steps*intervalPet;
 }
 if(now>=p.until||p.until-now>replyDuration)p.reply=0;
 return p;
}
function petCare(p,k,now=Date.now()){
 if(k===3){p.asleep=!p.asleep;p.time=now;p.reply=p.asleep?4:7;p.until=now+replyDuration;return}
 if(p.asleep||![0,1,2].includes(k))return;
 p.until=now+replyDuration;
 if(k===2&&(p.food<12||p.energy<15)){p.reply=p.food<12?5:6;return}
 let changed=true;
 if(k===1){changed=p.food<100;p.food=Math.min(100,p.food+24)}
 if(k===2){p.food-=8;p.energy-=15;p.joy=Math.min(100,p.joy+27)}
 if(k===0){changed=p.joy<100;p.joy=Math.min(100,p.joy+11)}
 p.reply=k+1;
 const bit=1<<k;
 if(!(p.mask&bit)){p.mask|=bit;p.xp+=15+(p.mask===7?20:0)}
 else if(changed)p.xp+=3;
}
function petPose(p){return p.asleep?4:p.reply||(p.food<25?5:p.energy<20?6:p.joy<25?1:0)}
function canMove(){return data.petMove48&&!motionQuery?.matches}
function petPic(id,pose=0,xp=0,moving=false){
 const gear=xp>=180?2:xp>=60?1:0,clip=pose===7?0:pose;
 const file=moving&&canMove()&&clip<=4?'move/pal_'+id+'_'+clip+'_'+gear:'pet/'+id+'-'+pose+'-'+gear;
 return '<img width="168" height="168" alt="" src="img/'+file+'.webp">';
}
function petInvite(){
 return btn('petRoom',petPic(data.activePet,1)+'<span><b>Chăm thú cưng</b><small>Đưa bé lên Pin, Đồng hồ và 4 widget khác</small></span><span class="petArrow">→</span>','','petInvite');
}
function petBox(o){
 const id=data.activePet,p=petRead(),pose=petPose(p),lv=1+Math.floor(p.xp/60);
 const reply=['Chạm để vuốt ve','Thích quá đi!','Ngon quá!','Chơi nữa đi!',p.energy===100?'Ngủ đủ rồi!':'Khò khò…','Cho tớ ăn nhé','Tớ cần ngủ','Chào bạn!'][pose];
 const tasks=['Vuốt ve','Cho ăn','Chơi cùng'],done=tasks.filter((_,k)=>p.mask&(1<<k)).length;
 const mission=done===3?'Đủ 3 việc hôm nay · +20 XP':'Hôm nay '+done+'/3 · '+tasks.find((_,i)=>!(p.mask&(1<<i)));
 const stats=[p.food,p.joy,p.energy].map((n,i)=>'<div class="petStat"><span>'+['No','Vui','Sức'][i]+'</span><i><i style="width:'+n+'%"></i></i><b>'+n+'</b></div>').join('');
 return '<div class="widget w16'+(R[o.id].bright?' pale':'')+'" style="'+wPaint(o)+'">'+
  '<div class="petHeader"><b>'+esc(p.name)+'</b><span>Cấp '+lv+' · '+p.xp%60+'/60 XP</span></div>'+
  '<div class="petBody"><button type="button" aria-label="Vuốt ve '+esc(p.name)+'" class="petImage" data-a="petAct:0" '+(p.asleep?'disabled':'')+'>'+petPic(id,pose,p.xp,true)+'</button>'+
  '<div><div aria-live="polite" class="petReply">'+(!p.reply&&!p.asleep&&p.joy<25&&p.food>=25&&p.energy>=20?'Vuốt ve tớ nhé':reply)+'</div>'+stats+'</div></div>'+
  '<div class="petMission">'+mission+'</div><div class="petActions">'+['Cho ăn','Chơi',p.asleep?'Dậy':'Ngủ'].map((s,i)=>'<button type="button" data-a="petAct:'+(i+1)+'" '+(i<2&&p.asleep?'disabled':'')+'>'+s+'</button>').join('')+'</div></div>';
}
function petRoom(){
 pop.close();f=-1;home=0;edit=null;header();
 document.title='Arc Studio · Thú cưng';document.body.classList.remove('inside');
 main.className='wrap petPage';
 const bar=$('header .tools');bar.innerHTML=dl();
 main.innerHTML='<div class="petIntro"><div>'+btn('home:0','Kho chủ đề','back','link')+'<h1>Thú cưng</h1></div>'+btn('quickWidgets','Tất cả widget','widget','btn')+'</div>'+mewInvite()+'<section id="petEditor"></section><section id="petCompanions"></section><section class="petGallery"><div class="row"><h2>Chủ đề mới</h2>'+btn('petNew','Xem 24 bộ →','','link')+'</div><div class="cards">'+firstRow.slice(0,6).map(i=>'<article><button type="button" class="card" data-a="open:'+pack(i).id+'"><span class="poster" style="'+surface(pack(i))+'">'+mainSet.slice(0,3).map(k=>icon(pack(i),k)).join('')+'</span><span class="caption"><b>'+F[i].name+'</b><small>'+cats[21+Math.floor((i-140)/4)]+'</small></span></button></article>').join('')+'</div></section>';
 paintPet();keep();scrollTo(0,0);
}
function paintPet(){
 const editor=$('#petEditor');
 if(!editor&&!$('.w16,.miniPet'))return;
 const current=petRead(),left=current.until-Date.now();
 if(replyTimer)clearTimeout(replyTimer);
 if(!current.asleep&&left>0&&current.reply)replyTimer=setTimeout(()=>paintPet(),left+30);
 if(!editor){
  const w=widgetData();
  for(const i of [16,...companionIds]){
   const card=$('#wCard'+i);
   if(card)card.outerHTML=widgetCard(w[i],i);
  }
  return;
 }
 const p=current,o=skinOf(16,data.common);
 const choose=companions.map((name,k)=>'<button type="button" data-a="petPick:'+k+'" aria-pressed="'+(k===data.activePet)+'">'+petPic(k,0,data.pet47[k]?.xp||0)+'<span>'+name+'</span></button>').join('');
 const skins=[...new Set([0,140,144,148,152,156,160,124,128,132,136,139,family(o)])].map(i=>'<button type="button" style="'+surface(pack(i))+'" data-a="petTheme:'+i+'" aria-label="Nền '+esc(F[i].name)+'" aria-pressed="'+(family(o)===i)+'">'+icon(pack(i),mainSet[0])+'</button>').join('');
 const offset=editor.querySelector('.skinRow')?.scrollLeft||0;
 editor.innerHTML='<div class="petDisplay">'+petBox(o)+'<p class="petNote">Chạm để vuốt ve bé. Tiến độ lưu riêng trên trình duyệt.</p></div>'+
  '<div class="petControls"><div class="row"><h2>Chọn bé</h2>'+btn('petEdit','Đổi tên','','mini43')+'</div><div class="animalRow">'+choose+'</div>'+
  '<div class="row"><h3>Nền widget</h3><small>'+esc(F[family(o)].name)+'</small></div><div class="skinRow">'+skins+'</div>'+
  motionToggle()+'<div class="petUnlock"><b>'+(p.xp>=180?'Đã mở khăn và vương miện':p.xp>=60?'Cấp 4 mở vương miện':'Cấp 2 mở khăn cổ')+'</b><p>Vuốt ve, cho ăn và chơi đủ ba việc để nhận thêm 20 XP mỗi ngày. Cho bé ngủ để hồi sức.</p></div></div>';
 editor.querySelector('.skinRow').scrollLeft=offset;
 $('#petCompanions').innerHTML=petPanel(p);
}
function petAct(i,source){
 const p=petRead();petCare(p,i);keep();paintPet();
 const root=$('.w16');
 if(root){
  if(canMove())root.classList.add('react');
  if(source===undefined)root.querySelector('[data-a="petAct:'+i+'"]')?.focus({preventScroll:true});
 }
 if(source!==undefined)$('[data-a="petMini:'+source+'"]')?.focus({preventScroll:true});
}
function petPick(i){
 if(!companions[i])return;
 data.activePet=i;petRead();keep();paintPet();
 $('#petEditor .animalRow [aria-pressed="true"]')?.focus({preventScroll:true});
}
function petEdit(){
 dialog('Đổi tên',field43(companions[data.activePet],'petName',petRead().name,'text',14)+btn('petName','Lưu','','btn stretch primary'));
 $('#petName').select();$('#petName').onkeydown=e=>{if(e.key==='Enter'&&!e.isComposing){e.preventDefault();petName()}};
}
function petName(){
 petRead().name=$('#petName').value.trim().replace(/\s+/g,' ').slice(0,14)||defaultNames[data.activePet];
 keep();pop.close();paintPet();
}

// The control is a sibling of the widget link so the two targets stay independent.
function batteryLevel(){return [82,54,12][powerMode]}
function batterySample(){
 const n=batteryLevel();
 return '<strong>'+n+'%</strong><meter max="100" value="'+n+'"></meter><span>'+powerLabels[powerMode]+'</span>';
}
function miniEnabled(i){
 const bit=companionIds.indexOf(i);
 return bit>=0&&(data.petWidgets48&(1<<bit))!==0;
}
function miniMood(i,p){
 if(i===3&&!p.asleep&&!p.reply){
  if(powerMode===1)return 3;
  if(batteryLevel()<=15)return 6;
 }
 return petPose(p);
}
function withMini(box,i,label){
 if(!miniEnabled(i))return box;
 const p=petRead(),verb=p.asleep?'Đánh thức ':'Vuốt ve ';
 return '<div class="petHost">'+box+'<button type="button" class="miniPet" data-a="petMini:'+i+'" aria-label="'+verb+esc(p.name)+' trên '+esc(label)+'">'+petPic(data.activePet,miniMood(i,p),p.xp,true)+'</button></div>';
}
function motionToggle(){
 return '<button class="motionSwitch" data-a="petMotion" type="button" aria-pressed="'+data.petMove48+'"><span>Chuyển động tự động</span><i></i></button>'+
 (motionQuery?.matches&&data.petMove48?'<small>Đang dùng ảnh tĩnh theo cài đặt giảm chuyển động.</small>':'');
}
function petPanel(p){
 const cards=widgetData(),shown=companionIds.filter(miniEnabled);
 const chips=companionIds.map((i,bit)=>'<button type="button" aria-label="Hiện bé trên '+cards[i][0]+'" data-a="petShow:'+bit+'" aria-pressed="'+miniEnabled(i)+'">'+ic(miniEnabled(i)?'ok':cards[i][1])+cards[i][0]+'</button>').join('');
 const scenes=shown.map(i=>withMini(wBox(cards[i],i,data.common),i,cards[i][0])).join('');
 const power='<div class="powerPlay"><span>Thử pin mẫu</span><div>'+powerLabels.map((s,i)=>'<button type="button" data-a="petPower:'+i+'" aria-pressed="'+(powerMode===i)+'">'+s+'</button>').join('')+'</div></div>';
 return '<div class="pairHead"><h2>Đi cùng '+esc(p.name)+'</h2><span>'+shown.length+'/6 widget</span></div>'+
 '<div class="petChips">'+chips+'</div>'+
 (shown.length?'<div class="pairGrid">'+scenes+'</div>':'<p class="petNote">Chọn widget ở trên để bé xuất hiện.</p>')+
 (miniEnabled(3)?power:'')+
 (p.asleep?'<p class="petNote">Chạm bé trên widget để đánh thức.</p>':'');
}
function petUpdate(key){
 keep();paintPet();
 if($('#petEditor'))$('[data-a="'+key+'"]')?.focus({preventScroll:true});
}
