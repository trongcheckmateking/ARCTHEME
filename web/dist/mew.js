'use strict';
function arcTabs50(){
 art.cat='M3 5Q3 2 5 3L9 6Q12 5 15 6L19 3Q21 2 21 5V14Q21 21 12 21Q3 21 3 14Z M8 12v1 M16 12v1 M11 16h2';
 art.user='M16 7a4 4 0 1 1-8 0a4 4 0 1 1 8 0M4 21a8 7 0 1 1 16 0Z';
 const current=f>=0?section===3?2:1:location.hash==='#mew'||location.hash==='#pet'?3:location.hash==='#ca-nhan'||home?4:0;
 return ['Khám phá','Studio','Widget','Mew','Cá nhân'].map((n,i)=>btn(['home:0','goStudio','quickWidgets','goMew','goMe'][i],n,['stack','tune','widget','cat','user'][i],i===current?'on':'')).join('')
}
function mewInvite(){
 return '<a class="mew-invite" href="#mew"><img src="img/pet/0-1-1.webp" alt=""><span><b>Mew 2.0</b><small>Đi dạo cùng bạn bè và 12 kiểu pin động</small></span><strong>Thử ngay ↗</strong></a>';
}
function area50(className,title){
 pop.close();f=-1;section=0;edit=null;home=0;header();document.body.classList.remove('inside');
 document.title=title+' · Arc Studio 5.1';main.className='wrap '+className;
 $('header .tools').innerHTML=dl();scrollTo(0,0)
}
function profile50(){
 area50('arcProfile','Cá nhân');
 data.mixes50??=[];
 main.innerHTML='<h1>Cá nhân</h1><div class="me-shelf">'+btn('home:1','Yêu thích','heart','btn')+btn('home:2','Đã lưu','save','btn')+btn('goMew','Mew và pin động','cat','btn')+'<a class="btn" href="https://github.com/trongcheckmateking/ARCTHEME/releases/latest" rel="noreferrer" target="_blank">Bản cập nhật ↗</a></div><h2>Bản phối trên máy</h2><p class="muted">Lưu kiểu icon chung và tùy chọn Mew trên trình duyệt này.</p><section class="me-sets">'+[0,1,2].map(k=>{
  const z=data.mixes50[k],u=z?.common||data.common;
  return '<article><div class="me-cover" style="'+surface(u)+'">'+icon(u,0)+icon(u,5)+'<img alt="" src="img/pet/'+(z?.pet??data.activePet)+'-1-1.webp"></div><h3>Ô '+(k+1)+' · '+(z?esc(F[family(u)].name):'Chưa lưu')+'</h3><button class="btn" data-slot="'+k+'">'+(z?'Ghi đè':'Lưu bản phối')+'</button> '+(z?'<button class="btn primary" data-restore="'+k+'">Khôi phục</button>':'')+'</article>'
 }).join('')+'</section>';
 main.querySelectorAll('[data-slot]').forEach(b=>b.onclick=()=>{
  const i=+b.dataset.slot;if(data.mixes50[i]&&!confirm('Thay bản phối đã lưu trong ô này?'))return;
  data.mixes50[i]={common:{...data.common},mew:{...data.mew50},pet:data.activePet};keep('Đã lưu bản phối');profile50()
 });
 main.querySelectorAll('[data-restore]').forEach(b=>b.onclick=()=>{
  if(!confirm('Khôi phục kiểu chung và Mew trên trình duyệt?'))return;
  let z=data.mixes50[+b.dataset.restore];data.common={...z.common};data.mew50={...z.mew};data.activePet=z.pet;keep('Đã khôi phục');location.hash='mew'
 })
}
function mewStudio(){
 area50('m50','Mew 2.0');
 const defs={mode:3,pet:data.activePet,level:68,plug:true,size:76,speed:42,alpha:100,tint:0,hue:-1,motion:true,react:true,skin:0,low:15,amp:58,digits:true,showPet:true,
   gear:0,extra:0,kind:0,route:0,fall:false,ball:true,play:true,friends:0,night:false,from:23,until:7,touch:true,mad:true,fx:true,wx:.18,wy:.73,bx:.86,by:.045};
 let o={...defs,...(data.mew50||data.mew49||{})},screen=0;
 const modes=['Màn hình chính','Đi dạo','Kèm pin','Tự đổi'],tabs=['Pin động','Mew 2.0','Hành vi'];
 const choice=(key,list,cl='')=>'<div class="m-picks '+cl+'">'+list.map((label,k)=>'<button data-pick="'+key+'" data-k="'+k+'">'+label+'</button>').join('')+'</div>';
 const range=(k,name,min,max,unit='')=>'<label class="m-range"><span>'+name+' <output id="mv-'+k+'"></output></span><input type="range" aria-label="'+name+'" min="'+min+'" max="'+max+'" data-val="'+k+'" data-unit="'+unit+'"></label>';
 const check=(k,name)=>'<label class="m-switch">'+name+'<input type="checkbox" data-val="'+k+'"></label>';
 const heading=s=>'<h3>'+s+'</h3>';
 const group=(idx,html)=>'<div class="m-page" id="m-page-'+idx+'">'+html+'</div>';
 const pickPet=(name,i)=>'<img draggable="false" alt="" src="img/pet/'+i+'-0-1.webp"><span>'+esc(petRead(i).name)+'</span>';
 const time=(key,label)=>'<label>'+label+' <select aria-label="'+label+'" data-val="'+key+'">'+Array.from({length:24},(_,i)=>'<option value="'+i+'">'+('0'+i).slice(-2)+':00</option>').join('')+'</select></label>';
 const size=range('size','Kích thước',48,100,' dp')+range('alpha','Độ đậm',40,100,'%');
 const simulation='<div class="m-sim"><div class="m-simtop"><strong>Pin mô phỏng</strong>'+check('plug','Đang sạc')+'</div>'+range('level','Mức pin',0,100,'%')+'</div>';
 main.innerHTML='<div class="m-heading"><div><h1>Mew <em>2.0</em></h1><p>Thú cưng và pin động</p></div><div><button class="btn m-plain" id="m-reset">Đặt lại</button><button class="btn primary" id="m-save">'+ic('check')+' Lưu bản thử</button></div></div>'+
 '<div class="m-layout"><section class="m-left"><div class="m-sticky"><div class="m-phone" id="m-stage">'+
 '<div class="m-sky"></div><div class="m-ribbon"></div><div class="m-bottomwave"></div>'+
 '<div class="m-bar"><b>'+now()+'</b><i></i><span>5G <b id="mbat"></b></span></div>'+
 '<div class="m-time">'+now()+'<small>'+dateVN()+'</small></div>'+
 '<div id="m-strip"></div><div class="m-homeicons">'+[6,0,3,5].map(k=>icon(data.common,k)).join('')+'</div><i class="m-handle"></i>'+
 '<button id="m-run" type="button"><span class="m-crew"></span><canvas width="168" height="168"></canvas><b></b></button></div>'+
 '<div class="m-guide" role="status"></div>'+simulation+'</div></section>'+
 '<section class="m-options"><div class="m-section"><h2>Vị trí của bé</h2>'+choice('mode',modes,'m-places')+'<p class="m-description"></p></div>'+
 '<div class="m-section m-lab"><div class="m-tabs" role="group" aria-label="Tùy chỉnh">'+tabs.map((n,i)=>'<button data-page="'+i+'">'+ic(['charge','cat','tune'][i])+n+'</button>').join('')+'</div>'+
 group(0,'<div class="m-skins">'+skins50.map((label,i)=>'<button data-pick="skin" data-k="'+i+'"><canvas width="136" height="136"></canvas>'+label+'</button>').join('')+'</div>'+
 '<div class="m-palette"><b>Màu hiển thị</b>'+['Bạc hà','Đào','Tím','Băng'].map((n,k)=>'<button style="--t:'+colors50[k]+'" data-pick="tint" data-k="'+k+'" aria-label="'+n+'">'+ic('check')+'</button>').join('')+'</div>'+
 range('hue','Sắc màu',-1,359,'°')+range('low','Ngưỡng pin yếu',5,50,'%')+range('amp','Cường độ',0,100,'%')+
 check('react','Phản ứng theo pin')+check('digits','Hiện phần trăm')+check('showPet','Kèm thú cưng'))+
 group(1,heading('Bé chính')+choice('pet',companions.map(pickPet),'m-pets')+
 '<div class="m-pet-actions"><button data-care="0">Vuốt ve</button><button data-care="1">Cho ăn</button><button data-care="2">Chơi</button><button data-care="3"></button></div><p class="m-life"></p>'+
 heading('Bạn đi cùng')+'<div class="m-picks m-pets">'+companions.map((n,i)=>'<button data-friend="'+i+'">'+pickPet(n,i)+'</button>').join('')+'</div>'+
 '<p class="m-note">Khi đi dạo, bé chính có thể dẫn thêm ba bạn. Thẻ pin chỉ giữ một bé.</p>'+
 heading('Trang phục')+choice('gear',['Theo cấp','Cơ bản','Vòng cổ','Vương miện'])+heading('Phối thêm')+choice('extra',['Không','Kính tròn','Nơ hồng','Áo tím'])+
 '<a href="#pet" class="btn m-more">'+ic('heart')+' Đổi tên và chăm bé</a>')+
 group(2,heading('Tính cách')+choice('kind',['Dịu dàng','Tinh nghịch','Mơ màng'])+
 heading('Đường đi')+choice('route',['Đi ngang','Leo mép','Sát đáy'])+range('speed','Tốc độ',0,90,' dp/s')+
 check('motion','Chuyển động')+check('play','Tự nhảy và vươn vai')+check('ball','Chuyền bóng cùng nhau')+check('fall','Rơi và nảy khi thả')+
 check('touch','Cho phép vuốt ve')+check('mad','Dỗi khi chạm liên tục')+check('fx','Tim và hiệu ứng ngủ')+check('night','Ngủ theo giờ')+'<div class="m-hours">'+time('from','Ngủ')+time('until','Dậy')+'</div>')+
 '</div><div id="m-size" class="m-section">'+size+'</div><p class="m-note">Bản thử lưu riêng trên trình duyệt. Mở Mew trong Arc 5.1 trên điện thoại để dùng pin thật và cấp quyền hiển thị nổi nếu cần.</p><div class="m-backtop"><button class="btn" id="m-view">↑ Xem thử</button><button class="btn primary" id="m-save-end">Lưu bản thử</button></div></section></div>';
 const stage=$('#m-stage'),pet=$('#m-run'),crew=$('.m-crew'),meter=$('#m-run canvas'),num=$('#m-run b');
 const all=q=>Array.from(main.querySelectorAll(q)),clamp=(x,l=0,h=1)=>Math.max(l,Math.min(h,x));
 const reduce=()=>motionQuery?.matches||!o.motion;
 const bnd=()=>({l:7,t:29,w:Math.max(0,stage.clientWidth-pet.offsetWidth-14),h:Math.max(0,stage.clientHeight-pet.offsetHeight-46)});
 let x=0,y=0,base=0,dir=1,climb=-1,falling=false,vy=0,hold=null,last=performance.now(),clock=0,
  taps=0,tapAt=0,mad=0,love=0,moodCode='',message='',wasBadge=false,lastGauge=0,lastLife=0,paused=false;
 function setGuide(s){if(s!==message){$('.m-guide').textContent=message=s}}
 function move(){pet.style.transform='translate3d('+Math.round(x)+'px,'+Math.round(y)+'px,0)'}
 function place(){
  let b=bnd(),power=power50(o);
  x=b.l+b.w*clamp(power?o.bx:o.wx);y=b.t+b.h*clamp(power?o.by:!o.mode?.68:o.route===2?1:o.wy);
  base=y;dir=x>b.l+b.w/2?-1:1;climb=-1;falling=false;move()
 }
 function makeCrew(time){
  const p=petRead(o.pet),power=power50(o),rest=night50(o)||p.asleep;
  const mood=time<mad?6:time<love?1:p.reply|| (rest?4:o.react&&power?(o.plug?3:o.level<=o.low?6:0):0);
  const key=[o.pet,mood,reduce(),o.gear,o.extra,o.friends,o.mode,power,o.ball,o.fx,mad>time,p.xp,rest].join('/');
  if(key!==moodCode){
   moodCode=key;
   const ids=[o.pet];if(!power&&o.mode)for(let i=0;i<4;i++)if(i!==o.pet&&(o.friends&(1<<i)))ids.push(i);
   const size=Math.min(!o.mode?65:power?Math.max(44,o.size*.8):o.size,Math.max(48,(stage.clientWidth-12)/(1+(ids.length-1)*.71)));
   pet.style.setProperty('--sz',size+'px');pet.style.setProperty('--n',ids.length);
   pet.classList.toggle('angry',mad>time);pet.classList.toggle('m-asleep',mood===4);
   crew.innerHTML=ids.map((id,i)=>{
    let q=petRead(id),state=i&&q.asleep?4:i&&mood===3?1:i&&mood===1?3:mood;
    let gear=o.gear?o.gear-1:q.xp>=180?2:q.xp>=60?1:0;
    let file=!reduce()&&state<5?'move/pal_'+id+'_'+state+'_'+gear:'pet/'+id+'-'+state+'-'+gear;
    return '<span class="m-part" style="--i:'+i+'"><img draggable="false" alt="" width="160" height="160" src="img/'+file+'.webp">'+
     (o.extra?'<i class="m-wear w'+o.extra+'"></i>':'')+(o.fx&&(state===1||state===4)?'<em>'+(state===1?'♥':'z')+'</em>':'')+
     (power&&o.skin===7?'<i class="m-hug"></i>':'')+'</span>'
   }).join('')+(ids.length>1&&o.ball&&mood!==4?'<i class="m-ball"></i>':'');
  }
  const msg50=mad>time?'Bé dỗi rồi · Vuốt qua lại để dỗ':mood===1?'Thích quá đi!':mood===2?'Ngon quá!':mood===4?'Bé đang ngủ':mood===6?'Bé cần nghỉ một chút':mood===3&&o.plug?'Đang sạc · Bé đang chơi':mood===3?'Chơi nữa đi!':o.mode===0?'Chạm vào bé để vuốt ve':'Kéo để đổi chỗ · Chạm để vuốt ve';
  setGuide(msg50);
  $('.m-life').textContent='Cấp '+(1+Math.floor(p.xp/60))+'   ·   No '+p.food+'%   ·   Vui '+p.joy+'%   ·   Năng lượng '+p.energy+'%';
  $('[data-care="3"]').textContent=p.asleep?'Gọi dậy':'Đi ngủ';
  paused=mood!==0;return mood
 }
 function gauge(time){
  if(power50(o))gauge50(meter,o.skin,o.level,o.plug,!o.plug&&o.level<=o.low?'#ff9a82':glow50(o),reduce()||!o.amp?0:time/1000,o.amp)
 }
 function draw(reset=true){
  const power=power50(o),accent=glow50(o);
  for(const b of all('[data-pick]')){
   const k=b.dataset.pick;b.setAttribute('aria-pressed',o[k]===+b.dataset.k&&(k!=='tint'||o.hue<0));
   if(k==='skin')gauge50(b.querySelector('canvas'),+b.dataset.k,68,false,accent,1.23)
  }
  for(const b of all('[data-friend]')){
   let i=+b.dataset.friend;b.disabled=i===o.pet;b.setAttribute('aria-pressed',i===o.pet||!!(o.friends&1<<i))
  }
  for(const b of all('[data-val]')){
   let k=b.dataset.val;
   if(b.type==='checkbox')b.checked=o[k];else if(b.tagName==='SELECT')b.value=o[k];else{
    b.value=o[k];$('#mv-'+k).value=k==='hue'&&o.hue<0?'Mẫu':o[k]+b.dataset.unit;
    b.style.setProperty('--p',100*(o[k]-b.min)/(b.max-b.min)+'%')
   }
  }
  for(const b of all('[data-page]'))b.setAttribute('aria-pressed',+b.dataset.page===screen);
  all('.m-page').forEach((n,i)=>n.hidden=screen!==i);
  $('.m-description').textContent=['Chỉ chạy trong widget 4 × 1. Không cần quyền nổi.','Kéo bé đến chỗ bạn thích trên màn hình.','Thẻ pin riêng có thể kéo, giữ nguyên pin hệ thống.','Hiện thẻ pin khi sạc hoặc khi còn tối đa '+o.low+'%. Lúc khác bé đi dạo.'][o.mode];
  $('#mbat').textContent=o.level+'%';$('#m-strip').hidden=!!o.mode;$('#m-size').hidden=!o.mode;
  $('.m-hours').hidden=!o.night;
  pet.classList.toggle('m-power',power);pet.classList.toggle('m-still',!!reduce());pet.style.opacity=o.mode?o.alpha/100:1;
  pet.style.setProperty('--accent',accent);pet.setAttribute('aria-label','Vuốt ve '+companions[o.pet]);
  num.textContent=o.level+'%';num.style.color=!o.plug&&o.level<=o.low?'#ff9a82':accent;
  crew.hidden=power&&!o.showPet;meter.hidden=!power;num.hidden=!power||!o.digits;
  let time=performance.now();makeCrew(time);gauge(time);if(reset||wasBadge!==power)place();wasBadge=power
 }
 function tick(time){
  if(!stage.isConnected){observer.disconnect();return}
  let dt=clamp((time-last)/1000,0,.055);last=time;
  if(time-lastLife>180){makeCrew(time);lastLife=time}
  if(!reduce()&&time-lastGauge>60){gauge(time);lastGauge=time}
  if(!power50(o)&&!hold&&!reduce()){
   const b=bnd(),tempo=[1,1.32,.68][o.kind],speed=o.mode?o.speed*tempo:52;
   if(falling){
    vy+=1090*dt;y+=vy*dt;
    if(y>=b.t+b.h){
     y=base=b.t+b.h;
     if(vy<85){falling=false;o.wy=1}else vy*=-.38;
    }
   }else if(!paused&&speed>0){
    clock+=dt*tempo;const beat=clock%8;
    const stretch=o.mode&&o.play&&beat>6&&beat<6.65;pet.classList.toggle('m-stretch',!!stretch);
    if(climb>=0){
     const d=Math.max(1,Math.min(86,base-b.t));climb+=dt*speed/(d*1.5);
     y=base-d*Math.sin(Math.PI*Math.min(1,climb));if(climb>=1){climb=-1;y=base}
    }else if(!stretch){
     x+=dir*speed*dt;
     if(x>b.w+b.l||x<b.l){dir*=-1;x=clamp(x,b.l,b.l+b.w);if(o.route===1&&o.mode)climb=0}
     const u=o.mode&&o.play?clamp((beat-2.5)/.75):0;y=base-4*u*(1-u)*[23,39,9][o.kind]
    }
   }
   y=clamp(y,b.t,b.t+b.h);move()
  }
  requestAnimationFrame(tick)
 }
 function touch(soothe=false){
  if(!o.touch)return;const n=performance.now();taps=soothe?0:n-tapAt<650?taps+1:1;tapAt=n;
  if(soothe)mad=0;
  if(taps>=4&&o.mad)mad=n+3600;
  if(n>=mad){let p=petRead(o.pet);petCare(p,p.asleep?3:0);love=n+1600}
  makeCrew(n);
 }
 pet.onpointerdown=e=>{if(!e.isPrimary)return;e.preventDefault();pet.setPointerCapture(e.pointerId);hold={x:e.clientX,y:e.clientY,left:x,top:y,last:e.clientX,dir:0,count:0}};
 pet.onpointermove=e=>{
  if(!hold||!o.mode)return;const dx=e.clientX-hold.x,dy=e.clientY-hold.y;
  if(!hold.drag&&Math.hypot(dx,dy)<6)return;hold.drag=true;
  if(Math.abs(e.clientX-hold.last)>12){
   let d=Math.sign(e.clientX-hold.last);if(hold.dir&&hold.dir!==d)hold.count++;hold.dir=d;hold.last=e.clientX
  }
  let b=bnd();x=clamp(hold.left+dx,b.l,b.l+b.w);y=clamp(hold.top+dy,b.t,b.t+b.h);move()
 };
 pet.onpointerup=()=>{
  if(!hold)return;
  if(!hold.drag)touch();
  else if(hold.count>=2&&o.touch){x=hold.left;y=hold.top;move();touch(true)}
  else{
   let b=bnd(),k=power50(o)?'b':'w';o[k+'x']=(x-b.l)/(b.w||1);o[k+'y']=(y-b.t)/(b.h||1);
   base=y;climb=-1;vy=0;falling=k==='w'&&o.fall&&!reduce();
   if(k==='w'&&o.route===2&&!falling){y=base=b.t+b.h;move()}
  }hold=null
 };
 pet.onpointercancel=()=>{hold=null;place()};pet.onclick=e=>{if(e.detail===0)touch()};
 pet.onkeydown=e=>{
  if(!o.mode||!e.key.startsWith('Arrow'))return;e.preventDefault();const k=(power50(o)?'b':'w')+(/Left|Right/.test(e.key)?'x':'y');
  o[k]=clamp(o[k]+(/Left|Up/.test(e.key)?-.05:.05));place()
 };
 function walk(){if(o.mode!==1)o.mode=1}
 function showGauge(){if(!power50(o))o.mode=2}
 for(const b of all('[data-pick]'))b.onclick=()=>{
  const k=b.dataset.pick;o[k]=+b.dataset.k;
  if(k==='mode'){screen=o.mode>=2?0:o.mode===1?2:1}
  if(k==='tint')o.hue=-1;
  if(k==='skin'||k==='tint')showGauge();
  if(k==='route'||k==='kind')walk();
  if(k==='pet'||k==='gear'||k==='extra')o.showPet=true;
  mad=love=0;moodCode='';draw()
 };
 for(const b of all('[data-val]'))b.oninput=()=>{
  const k=b.dataset.val;o[k]=b.type==='checkbox'?b.checked:+b.value;
  if(['speed','play','fall','ball'].includes(k))walk();
  if(['hue','amp','digits','showPet'].includes(k))showGauge();
  draw(!['level','low','amp','speed','alpha','hue'].includes(k))
 };
 for(const b of all('[data-page]'))b.onclick=()=>{screen=+b.dataset.page;draw(false)};
 for(const b of all('[data-friend]'))b.onclick=()=>{o.friends^=1<<+b.dataset.friend;walk();draw()};
 for(const b of all('[data-care]'))b.onclick=()=>{
  const p=petRead(o.pet),k=+b.dataset.care;if(p.asleep&&k!==3){msg('Đánh thức bé trước nhé');return}
  love=mad=0;petCare(p,k);o.showPet=true;draw(false)
 };
 $('#m-reset').onclick=()=>{o={...defs};screen=0;mad=love=0;clock=0;draw()};
 $('#m-save').onclick=()=>{data.activePet=o.pet;data.mew50={...o};keep('Đã lưu trên trình duyệt')};
 $('#m-view').onclick=()=>scrollTo({top:0,behavior:reduce()?'instant':'smooth'});
 $('#m-save-end').onclick=$('#m-save').onclick;
 const observer=new ResizeObserver(()=>{if(!stage.isConnected){observer.disconnect();return}place()});observer.observe(stage);
 draw();requestAnimationFrame(tick);scrollTo(0,0);
}
