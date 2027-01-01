'use strict';
// The web preview only stores edits in this browser, even when opened from Android.
const cities=[
 ['Việt Nam','Asia/Ho_Chi_Minh'],['Tokyo','Asia/Tokyo'],['Seoul','Asia/Seoul'],['Bắc Kinh','Asia/Shanghai'],
 ['Singapore','Asia/Singapore'],['Bangkok','Asia/Bangkok'],['Đài Bắc','Asia/Taipei'],['Dubai','Asia/Dubai'],
 ['Paris','Europe/Paris'],['London','Europe/London'],['Berlin','Europe/Berlin'],['New York','America/New_York'],
 ['Los Angeles','America/Los_Angeles'],['Sydney','Australia/Sydney'],['Toronto','America/Toronto'],['New Delhi','Asia/Kolkata'],['UTC','UTC']
];
Object.assign(art,{
 world:'M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0M2 12h20M12 2C6 7 6 17 12 22C18 17 18 7 12 2',
 days:'M4 5h16v16H4z M4 10h16M8 3v4m8-4v4M8 14h2m4 0h2m-8 3h2',
 memory:'M3 14l3-10h12l3 10v5q0 1-2 1H5q-2 0-2-1zM3 14h18M7 17h.3m3 0h.3',
 wifi:'M2 9q10-9 20 0M5 13q7-6 14 0m-11 4q4-3 8 0M12 20h.1',
 bt:'M5 6l13 11-6 5V2l6 5L5 18',
 sound:'M4 9h4l5-4v14l-5-4H4z M16 9q3 3 0 6m3-9q6 6 0 12',
 screen:'M4 4h16v12H4zM12 16v4m-4 0h8'
});
const tools43=[['Wi-Fi','wifi'],['Bluetooth','bt'],['Âm thanh','sound'],['Màn hình','screen']];
const wOrder=[16,11,12,13,14,15,0,1,2,10,4,3,8,7,6,9,5];
const filters43=[['Tất cả',wOrder],['Mới',wOrder.slice(0,6)],['Thời gian',[12,13,1,2,4,8]],['Cá nhân',[16,11,12,7,6,9]],['Thiết bị',[14,15,3,5]],['Thư',[0,10]]];
let wFilter=0;
function machineDay(plus=0){
 const d=new Date();d.setDate(d.getDate()+plus);
 return [d.getFullYear(),String(d.getMonth()+1).padStart(2,'0'),String(d.getDate()).padStart(2,'0')].join('-');
}
function diffDays(end,start=machineDay()){
 const days=Math.round((Date.parse(end+'T00:00:00Z')-Date.parse(start+'T00:00:00Z'))/86400000);
 return !Number.isFinite(days)?'Chọn ngày':days===0?'Hôm nay':(days>0?'Còn ':'Đã qua ')+Math.abs(days)+' ngày';
}
data.plan??=[['Ôn từ vựng',true],['Đọc 15 trang sách',false],['Gọi về nhà',false]];
data.event43??={name:'Chuyến đi Đà Lạt',day:machineDay(12)};
data.clockCities??=[0,1];
data.widgetThemes??={};
const wFormat=new Map();
function wTime(i,day=false){
 const key=i+'-'+day;
 if(!wFormat.has(key))wFormat.set(key,new Intl.DateTimeFormat('vi-VN',{timeZone:cities[i][1],...(day?{day:'2-digit',month:'2-digit'}:{hour:'2-digit',minute:'2-digit',hourCycle:'h23'})}));
 return wFormat.get(key).format(new Date());
}
function zonePair(){
 return '<span class="zonePair">'+data.clockCities.map(i=>'<span><b>'+cities[i][0]+'</b><strong data-city="'+i+'">'+wTime(i)+'</strong><span data-date="'+i+'">'+wTime(i,true)+'</span></span>').join('')+'</span>';
}
function jobRows(){
 return data.plan.map(([text,done],i)=>'<button class="job" type="button" data-a="'+(text?'job:'+i:'widget:11')+'" '+(text?'aria-pressed="'+done+'"':'')+'><i>'+(done?ic('check'):'')+'</i><span>'+esc(text||'Thêm việc')+'</span></button>').join('');
}
function widgetData(){
 const time='<strong data-clock>'+now()+'</strong><span data-day>'+dateVN()+'</span>';
 const tasks=data.plan.filter(([text])=>text);
 return [
 ['Hộp thư','mail','<b>Arc Studio</b><span>'+fresh51.length+' chủ đề mới đã sẵn sàng.</span><b>Nhóm thiết kế</b><span>Bảng phối màu tháng này</span>','Thư đã chọn trong thông báo'],
 ['Hôm nay','widget',time+'<span>'+batteryLevel()+'% · 2 thư mới</span>','Đồng hồ, Lịch, Pin hoặc Mail'],
 ['Lịch tháng','days',calendar(),'Lịch'],
 ['Pin','charge',batterySample(),'Cài đặt pin'],
 ['Đồng hồ','clock',time,'Đồng hồ hoặc Lịch'],
 ['Âm thanh','audio','<strong>Tai nghe</strong><span>Đã kết nối Bluetooth</span>','Bluetooth hoặc ứng dụng tai nghe'],
 ['Ghi chú','note','<b>'+esc(data.note||'Thêm ghi chú')+'</b>','Ghi chú'],
 ['Mở nhanh','grid','<span class="minis">'+mainSet.slice(0,4).map(k=>icon(styleFor(k),k)).join('')+'</span>','Ứng dụng'],
 ['Lịch','days','<strong data-day>'+dateVN()+'</strong>','Lịch'],
 ['Ảnh & Locket','heart','<span class="lock">'+ic('heart')+'</span><span>Khoảnh khắc của bạn</span>','Ảnh đã chọn hoặc Locket'],
 ['Mail','mail','<strong>02</strong><span>Thông báo Gmail</span>','Gmail'],
 ['Việc cần làm','ok',jobRows(),'Sửa việc',tasks.filter(x=>x[1]).length+'/'+tasks.length],
 ['Đếm ngược','days','<b class="eventName">'+esc(data.event43.name)+'</b><strong data-remaining>'+diffDays(data.event43.day)+'</strong><span>'+esc(data.event43.day.split('-').reverse().join('/'))+'</span>','Đặt ngày'],
 ['Giờ thế giới','world',zonePair(),'Chọn thành phố'],
 ['Bộ nhớ máy','memory','<strong>82 GB trống</strong><meter max="100" value="68"></meter><span>Đã dùng 68% · 256 GB</span>','Dung lượng lưu trữ'],
 ['Cài đặt nhanh','tune','<span class="quick43">'+tools43.map(([name,key],i)=>btn('link43:'+i,name,key,'','Mở '+name)).join('')+'</span>','Cài đặt'],
 ['Thú cưng','heart','','Chọn bé']
 ];
}
function skinOf(i,fallback=t){return data.widgetThemes[i]||(widgetSkin?fallback:{id:9})}
function wPaint(o){
 const mode=R[o.id],a=o.tint||mode.top,b=o.tint2||o.tint||mode.bottom;
 return surface(o)+';--texture:url(img/set/'+o.id+'.webp);--first:'+a+';--last:'+b;
}
function wBox(k,i,fallback=t){
 if(i===16)return petBox(skinOf(i,fallback));
 const o=skinOf(i,fallback),extra=i===11||i===15;
 const headline='<span class="wTitle">'+ic(k[1])+k[0]+(i===11?'<span>'+k[4]+'</span>'+btn('widget:11','Sửa','','wEdit','Sửa việc'):'')+'</span>';
 const start=extra?'<div':'<button type="button" data-a="widget:'+i+'" aria-label="'+k[0]+'"';
 const pale=R[o.id].bright;
 return start+' style="'+wPaint(o)+'" class="widget w'+i+(pale?' pale':'')+'">'+headline+k[2]+(extra?'</div>':'</button>');
}
function widgetCard(k,i){
 const own=data.widgetThemes[i],o=skinOf(i);
 return '<article class="wCard" id="wCard'+i+'">'+withMini(wBox(k,i),i,k[0])+'<div class="wFoot">'+(i===16?btn('petRoom','Chọn bé','','mini43'):'<span>'+esc(F[family(o)].name)+' · '+esc(title(o))+'</span>')+btn('wSkin:'+i,own?'Nền riêng':'Chọn nền','','mini43','Chọn nền '+k[0])+'</div></article>';
}
function widgets(){
 const list=widgetData(),ids=filters43[wFilter][1];
 $('#surface').innerHTML='<section class="wPanel"><div class="row flex"><div class="headCount"><h2>Widget</h2><small>'+ids.length+' mẫu</small></div>'+btn('skin',widgetSkin?'Dùng nền tối':'Dùng nền '+F[f].name,'stack','btn')+'</div><div class="pills wPills">'+filters43.map(([label],i)=>btn('filter43:'+i,label,'',i===wFilter?'active':'')).join('')+'</div><p class="muted">Chạm để thử. Thư, pin và dung lượng là dữ liệu mẫu. Bản web chỉ lưu trên trình duyệt này.</p><div class="widgets">'+ids.map(i=>widgetCard(list[i],i)).join('')+'</div></section>';
}
function field43(title,key,value,type='text',limit=36){
 return '<label class="wField">'+title+'<input type="'+type+'" id="'+key+'" value="'+esc(value)+'" maxlength="'+limit+'" '+(type==='date'?'required min="0001-01-01" max="9999-12-31"':'')+'></label>';
}
function showWidget(i){
 const w=widgetData()[i];
 let content='';
 switch(i){
 case 6:content='<textarea maxlength="120" aria-label="Ghi chú" placeholder="Nhập ghi chú">'+esc(data.note)+'</textarea>';break;
 case 7:dialog(w[0],'<div class="stageGrid">'+mainSet.map(k=>tile(t,k,'one:'+k)).join('')+'</div>');return;
 case 11:content=data.plan.map(([text],j)=>field43('Việc '+(j+1),'task'+j,text)).join('');break;
 case 12:content=field43('Sự kiện','eventTitle',data.event43.name)+field43('Ngày diễn ra','targetDay',data.event43.day,'date')+'<p class="hint43" id="eventLeft">'+diffDays(data.event43.day)+'</p>';break;
 case 13:content=data.clockCities.map((id,j)=>'<label class="wField">Địa điểm '+(j+1)+'<select id="town'+j+'">'+cities.map(([n],m)=>'<option value="'+m+'" '+(m===id?'selected':'')+'>'+n+'</option>').join('')+'</select></label>').join('');break;
 default:dialog(w[0],'<div class="wExpanded" style="'+surface(skinOf(i,$('#petEditor')?data.common:t))+'">'+w[2]+'</div>'+(i===0||i===10?'<p>Đây là thư minh họa. Trên Android, Arc chỉ hiện nội dung thông báo mà bạn cho phép.</p>':'')+'<p class="muted">Khi chạm trên Android · '+w[3]+'</p>');return;
 }
 dialog(w[0],content+btn('saveW:'+i,'Lưu','','btn stretch primary'));
 if(i===12)$('#targetDay').oninput=e=>$('#eventLeft').textContent=diffDays(e.target.value);
}
function widgetCommand(a,i,el){
 switch(a){
 case 'petRoom':history.pushState(null,'','#pet');petRoom();return;
 case 'petAct':petAct(i);return;
 case 'petMotion':data.petMove48=!data.petMove48;petUpdate(a);return;
 case 'petShow':data.petWidgets48^=1<<i;petUpdate(a+':'+i);return;
 case 'petMini':petAct(petRead().asleep?3:0,i);return;
 case 'petPower':powerMode=i;petUpdate(a+':'+i);return;
 case 'petPick':petPick(i);return;
 case 'petEdit':petEdit();return;
 case 'petName':petName();return;
 case 'petTheme':data.widgetThemes[16]=pack(i);keep();paintPet();return;
 case 'petNew':history.pushState(null,'','#moi');route();return;
 case 'filter43':wFilter=i;widgets();$('.wPills .active').scrollIntoView({inline:'nearest',block:'nearest'});return;
 case 'skin':data.widgetSkin=widgetSkin=!widgetSkin;keep('Đã đổi nền chung. Nền riêng được giữ nguyên.');widgets();return;
 case 'widget':showWidget(i);return;
 case 'link43':dialog(tools43[i][0],'<p>Widget trên Android mở phần '+tools43[i][0]+' trong Cài đặt. Bản web không điều khiển thiết bị.</p>');return;
 case 'job':{
  data.plan[i][1]=!data.plan[i][1];keep();
  const card=$('#wCard11');card.outerHTML=widgetCard(widgetData()[11],11);
  $('#wCard11 [data-a="job:'+i+'"]')?.focus({preventScroll:true});return;
 }
 case 'wSkin':{
  const w=widgetData()[i],o=skinOf(i);
  dialog(w[0],'<p class="muted">Đang dùng '+esc(F[family(o)].name)+' · '+esc(title(o))+'</p>'+btn('setSkin:'+i,'Dùng '+esc(F[f].name)+' · '+esc(title(t)),'','btn stretch primary')+btn('resetSkin:'+i,'Theo nền chung','','btn stretch'));return;
 }
 case 'setSkin':data.widgetThemes[i]={...t};break;
 case 'resetSkin':delete data.widgetThemes[i];break;
 case 'saveW':{
  if(i===11)data.plan=data.plan.map(([item,done],j)=>{let next=$('#task'+j).value.trim();return [next,Boolean(next&&next===item&&done)]});
  if(i===12){
   if(!$('#targetDay').reportValidity())return;
   data.event43={name:$('#eventTitle').value.trim()||'Sự kiện',day:$('#targetDay').value};
  }
  if(i===13)data.clockCities=[+$('#town0').value,+$('#town1').value];
  if(i===6)data.note=pop.querySelector('textarea').value;
  break;
 }
 default:return;
 }
 keep('Đã lưu trên trình duyệt');pop.close();if($('#petEditor'))paintPet();else widgets();
}
function updateTimes(){
 if(document.hidden)return;
 if(document.querySelector('.w16,.miniPet'))paintPet();
 document.querySelectorAll('[data-clock]').forEach(el=>el.textContent=now());
 document.querySelectorAll('[data-city]').forEach(el=>el.textContent=wTime(+el.dataset.city));
 document.querySelectorAll('[data-date]').forEach(el=>el.textContent=wTime(+el.dataset.date,true));
 document.querySelectorAll('[data-day]').forEach(el=>el.textContent=dateVN());
 document.querySelectorAll('[data-remaining]').forEach(el=>el.textContent=diffDays(data.event43.day));
}
document.addEventListener('visibilitychange',updateTimes);
function nextMinute(){setTimeout(()=>{updateTimes();nextMinute()},60050-(Date.now()%60000))}
nextMinute();
