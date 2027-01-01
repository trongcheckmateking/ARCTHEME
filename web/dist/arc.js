'use strict';
const $=s=>document.querySelector(s),main=$('main'),pop=$('dialog'),{families:F,recipes:R,colors:colors,categories:cats}=catalog;
const art={
 stack:'M2 8l10-5 10 5-10 5z M2 12l10 5 10-5 M2 16l10 5 10-5',
 heart:'M12 21L3 12C-2 6 6 0 12 6C18 0 26 6 21 12Z',
 save:'M5 21V5Q5 3 7 3H17Q19 3 19 5V21L12 16Z',
 search:'M16 16l5 5 M18 10.5a7.5 7.5 0 1 0-15 0a7.5 7.5 0 1 0 15 0',
 down:'M4 15v4a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1v-4M12 3v12m-5-5 5 5 5-5',
 tune:'M2 7h4m6 0h10M2 17h10m6 0h4M12 7a3 3 0 1 1-6 0 3 3 0 0 1 6 0M18 17a3 3 0 1 1-6 0 3 3 0 0 1 6 0',
 v:'M6 9l6 6 6-6',back:'M15 5l-7 7 7 7',close:'M5 5l14 14M5 19L19 5',
 grid:'M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z',
 book:'M4 3h15v18H4z M8 3v18M11 8h5m-5 4h5',widget:'M3 4h18v16H3zM3 10h18m-7 0v10',
 check:'M5 12l4 4 10-10',ok:'M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0M8 12l3 3 5-6',
 drop:'M12 2C8 8 5 10 5 14a7 7 0 0 0 14 0c0-4-3-6-7-12ZM9 14a3 3 0 0 0 3 3',
 color:'M12 2a10 10 0 1 0 0 20q3 0 2-3t3-4q5 0 5-4 0-7-10-9M7 10h.4m3-3h.4m4 0h.4m2 3h.4',
 phone:'M7 2h10q2 0 2 2v16q0 2-2 2H7q-2 0-2-2V4q0-2 2-2M11 19h2',
 mail:'M3 5h18v14H3zM3 6l9 7 9-7',clock:'M21 12a9 9 0 1 1-18 0 9 9 0 1 1 18 0M12 6v6l4 3',
 charge:'M2 6h18v12H2zM22 10v4M5 9v6m3-6v6m3-6v6m3-6v6',
 note:'M3 3h18v12l-6 6H3zM15 21v-6h6M7 8h9m-9 4h5',
 audio:'M3 17v-5a9 9 0 0 1 18 0v5M3 13h4v8H5q-2 0-2-2ZM21 13h-4v8h2q2 0 2-2Z',
 music:'M9 17V5l11-2v12M9 17a3 3 0 1 1-6 0 3 3 0 0 1 6 0M20 15a3 3 0 1 1-6 0 3 3 0 0 1 6 0'
};
const ic=k=>k?'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="'+art[k]+'"/></svg>':'';
const esc=s=>String(s).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const norm=s=>s.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g,'').replaceAll('đ','d').trim();
const btn=(action,label='',k='',cl='',aria='')=>'<button type="button" data-a="'+action+'" class="'+cl+'" '+(aria?'aria-label="'+esc(aria)+'"':'')+'>'+ic(k)+label+'</button>';
const dl=()=>'<a class="btn download" href="https://github.com/trongcheckmateking/ARCTHEME/releases/download/v5.1/Arc-Studio-5.1.apk" rel="noreferrer" aria-label="Tải APK Arc Studio 5.1">'+ic('down')+'<span>Tải APK</span></a>';
const closeBtn=()=>btn('close','','close','circle','Đóng');
const get=()=>{try{return JSON.parse(localStorage.getItem('arc42.demo'))||{}}catch{return {}}};
let data={stars:[],saved:[],common:{id:9},tweaks:{},apps:{},groups:[],note:'Đón một ngày mới.',...get()};
let toastTimer;function msg(t){const s=$('#toast');s.textContent=t;s.classList.add('show');clearTimeout(toastTimer);toastTimer=setTimeout(()=>s.classList.remove('show'),2200)}
function keep(t){try{localStorage.setItem('arc42.demo',JSON.stringify(data));if(t)msg(t)}catch{msg('Trình duyệt chưa cho phép lưu trên máy.')}}
// Previewing a different logo never edits the saved app style.
const defaultTrio=[0,301,13];
function normalizeSamples(arr){
 const ids=Array.isArray(arr)?arr.filter(i=>Number.isInteger(i)&&i>=0&&i<marks.length):[];
 return [...new Set([...ids.slice(0,3),...defaultTrio,3,232,6,23,11])].slice(0,8);
}
let mainSet=normalizeSamples(data.samples);
const testApps=[...new Set([...normalizeSamples(),...Array.from({length:39},(_,i)=>i)])].slice(0,36);
let draftTrio=[],activeSample=0,limitSamples=32;
const sampleLabels=marks.map(m=>norm(m[0]));
function sampleSlots(){
 $('#sampleSlots').innerHTML=draftTrio.map((k,i)=>btn('slot:'+i,icon(data.common,k)+'<span>'+esc(marks[k][0])+'</span>','','slot '+(i===activeSample?'editing':''),'Vị trí '+(i+1)+' · '+marks[k][0])).join('');
}
function findSample(reset=true){
 const input=norm($('#sampleQ').value);
 const hits=sampleLabels.map((_,k)=>k).filter(k=>sampleLabels[k].includes(input));
 const score=k=>sampleLabels[k]===input?0:sampleLabels[k].startsWith(input)?1:2;
 if(input)hits.sort((a,b)=>score(a)-score(b));
 if(reset)limitSamples=32;
 const panel=$('#sampleResults');
 panel.innerHTML=hits.slice(0,limitSamples).map(k=>{
  const index=draftTrio.indexOf(k);
  return btn('samplePick:'+k,icon(data.common,k)+'<span>'+esc(marks[k][0])+'</span><b>'+(index<0?'+':index+1)+'</b>','','suggestion','Chọn '+marks[k][0]);
 }).join('')+(hits.length>limitSamples?btn('sampleMore','Xem thêm','','btn stretch'):'')||'<p class="muted">Chưa tìm thấy logo phù hợp.</p>';
 if(reset)panel.scrollTop=0;
}
function showSampler(){
 draftTrio=mainSet.slice(0,3);activeSample=0;
 dialog('Thử logo','<div id="sampleSlots"></div><div class="sampleHint"><small>Chỉ đổi ảnh xem thử</small>'+btn('sampleReset','Mặc định','','link')+'</div>'+field('sampleQ','Tìm trong 1.431 logo')+'<div id="sampleResults"></div><div class="sampleActions">'+btn('close','Hủy','','btn')+btn('sampleApply','Xong','','btn primary')+'</div>');
 pop.classList.add('sampler');sampleSlots();findSample();
}
function sampleChange(next){
 activeSample=next;$('#sampleQ').value='';sampleSlots();findSample();
}
function swapSample(draft,pos,k){
 const used=draft.indexOf(k);
 if(used>=0)draft[used]=draft[pos];
 draft[pos]=k;
}
function storeSamples(){
 mainSet=normalizeSamples(draftTrio);
 data.samples=mainSet.slice(0,3);keep();pop.close();grid();
}
let home=0,f=-1,t={id:9},section=0,tone='all',cat=-1,q='',backY=0,light=false,edit=null,editTab=0,selected=new Set(),focus=0,appQ='',localQ='',take=48,widgetSkin=data.widgetSkin!==false,groupScope=false,original=false;
const family=o=>R[o.id].family;
const pack=i=>data.tweaks[i]||(family(data.common)===i?data.common:{id:F[i].ids[0]});
const recipe=o=>R[o.id];
const title=o=>o.tint||o.ink||o.scale||o.x||o.y||o.round||o.light||o.shadow?'Phối riêng':recipe(o).name;
const back=(o,b=false)=>'url(img/back/'+(o.id<12?'g'+o.id:'f'+family(o))+(b?'b':'')+'.webp)';
const surface=(o,b=false)=>'--cover:'+back(o,b)+';--accent:'+F[family(o)].accent;
const sprite=(id,n)=>'<i class="sprite" style="background-image:url(img/set/'+id+'.webp);background-position:'+n%3*50+'% '+Math.floor(n/3)*50+'%"></i>';
function icon(o,k=0){
 const r=R[o.id],real=o.logo??k,n=marks[real][2],multi=n<0||o.ink||o.scale||o.x||o.y||o.tint, bright=r.bright;
 const mask='url(img/marks/'+Math.floor(real/100)+'.webp) '+(real%10)/9*100+'% '+(Math.floor(real/10)%10)/9*100+'%/1000% 1000% no-repeat';
 let inside=sprite(o.id,multi?8:n);
 if(o.tint)inside+='<i class="tint" style="background:linear-gradient(130deg,'+o.tint+','+(o.tint2||o.tint)+');opacity:'+((o.opacity??55)/100)+';mask:url(img/set/'+o.id+'.webp) 100% 100%/300% 300% no-repeat"></i>';
 if(multi)inside+='<i class="mark" style="mask:'+mask+';background:'+(o.ink||r.ink||(bright?'#0b172e':'#f5faff'))+';transform:translate('+(o.x||0)+'%,'+((o.y||0)+(r.lift||0)/2.4)+'%) scale('+((o.scale||r.size||100)/100)+')"></i>';
 return '<span class="tileIcon" style="filter:brightness('+(o.light||100)+'%) drop-shadow(0 3px '+(o.shadow??4)+'px #01041855)"><i class="cut" style="border-radius:'+(o.round||0)+'%">'+inside+'</i></span>'
}
const like=i=>btn('heart:'+i,'','heart','circle like '+(data.stars.includes(i)?'yes':''),(data.stars.includes(i)?'Bỏ yêu thích ':'Yêu thích ')+F[i].name);
const field=(id,p,v='')=>'<label class="search">'+ic('search')+'<input type="search" autocomplete="off" id="'+id+'" placeholder="'+p+'" aria-label="'+p+'" value="'+esc(v)+'">'+(id==='query'?'<kbd>/</kbd>':'')+'</label>';
function header(){
 $('header').innerHTML='<div class="wrap top">'+btn('home:0','<img src="icon.svg" alt="">Arc Studio <small>5.1</small>','','brand')+'<nav>'+arcTabs50()+'</nav><div class="tools">'+(f<0?field('query','Tìm chủ đề',q)+btn('search','','search','circle mobile','Tìm chủ đề'):'')+dl()+'</div></div>'
}
function hero(o){
 let i=family(o);return '<section class="hero '+(i===0?'glass':'')+'" style="'+surface(o)+'"><div class="kicker">'+ic('stack')+'Kiểu chung</div><h1>'+F[i].name+'</h1><p>'+title(o)+' &nbsp;·&nbsp; '+F[i].ids.length+' kiểu</p>'+btn('open:'+o.id,'Mở chủ đề','','btn primary')+like(i)+btn('open:'+o.id,mainSet.slice(0,4).map(k=>icon(o,k)).join(''),'','heroArt','Xem bộ '+F[i].name)+'</section>';
}
// Interleave collections without changing saved family or recipe IDs.
const newGroups=[27,28,29,21,22,23,24,25,26].map(k=>F.map((_,i)=>i).filter(i=>F[i].tags.includes(k)));
const weave=sets=>Array.from({length:Math.max(...sets.map(g=>g.length))},(_,i)=>sets.map(g=>g[i])).flat().filter(Number.isInteger);
const fresh51=weave(newGroups.slice(0,3)).filter(i=>F[i].tags.includes(0));
const group51=i=>cats[F[i].tags.find(tag=>tag>=27&&tag<=29)]||F[i].name;
const firstRow=[...fresh51,...weave(newGroups.slice(3))];
const travel=F.map((_,i)=>i).filter(i=>F[i].tags.includes(12)).flatMap((id,i)=>[id,id+16]);
const lastRow=[...Array.from({length:4},(_,i)=>[124+i,128+i,132+i,136+i]),
 ...Array.from({length:8},(_,i)=>[100+i,108+i,116+i])].flat();
const order=[0,...firstRow,...lastRow,...travel,...F.map((_,i)=>(i+8)%F.length).filter(i=>i&&!firstRow.includes(i)&&!lastRow.includes(i)&&!travel.includes(i))];
const collectionHashes={0:'#moi',27:'#sac-viet',28:'#bong-mem',29:'#kinh-mau',21:'#vu-tru',22:'#am-nhac',23:'#cam-trai',24:'#vuon-nho',25:'#nhat-ban',26:'#le-hoi',17:'#pixel',18:'#dai-duong',19:'#robot',20:'#bon-mua',14:'#thu-cung',15:'#tiem-banh',16:'#huyen-ao',12:'#trung-hoa',13:'#the-gioi',11:'#viet-nam'};
function grid(){
 const list=[];const isMain=home===0&&!q&&cat<0&&tone==='all';

 for(const i of order){
 const group=F[i];if((home===1&&!data.stars.includes(i))||(home===2&&!data.saved.includes(i))||(cat>=0&&!group.tags.includes(cat)))continue;
 const base=pack(i),nameOK=norm([group.name,group.detail,group.keywords].join(' ')).includes(norm(q));
 const ids=[base.id,...group.ids.filter(id=>id!==base.id)];
 const id=ids.find(key=>(tone==='all'||R[key].bright===(tone==='light'))&&(nameOK||norm(R[key].name).includes(norm(q))));if(id===undefined)continue;
 list.push({i,group,o:base.id===id?base:{id}})}
 const total=list.reduce((a,x)=>a+x.group.ids.length,0);
 $('#count').textContent=list.length+' bộ  ·  '+total+' kiểu';
 $('#cards').innerHTML=list.filter(({i})=>!isMain||i!==family(data.common)).map(({i,group,o})=>'<article><button class="card" data-a="open:'+o.id+'" aria-label="Mở '+group.name+'"><span class="poster" style="'+surface(o)+'">'+mainSet.slice(0,3).map(k=>icon(o,k)).join('')+'</span><span class="caption"><b>'+group.name+'</b><small>'+(home===2?title(o):group.ids.length+' kiểu')+'</small></span></button>'+like(i)+'</article>').join('')||'<div class="empty">'+(cat>=0||q||tone!=='all'?'Không tìm thấy bộ phù hợp.':home===1?'Nhấn trái tim để giữ lại bộ bạn thích.':'Chọn “Lưu kiểu” trong một chủ đề để xem lại ở đây.')+btn('home:0','Xem tất cả','','btn')+'</div>';
 $('#featured').innerHTML=isMain?hero(data.common)+petInvite()+mewInvite():'';
}
function library(){
 document.title='Arc Studio · Chủ đề';document.body.classList.remove('inside');header();main.className='wrap';
 main.innerHTML='<div id="featured"></div><div class="catalogTop"><div class="headCount"><h2>'+['Kho chủ đề','Yêu thích','Đã lưu'][home]+'</h2><small id="count"></small></div>'+btn('sampler','Thử logo','grid','btn sampleButton')+'<label class="filter">'+ic('tune')+'<span id="toneName">'+(tone==='all'?'Tông màu':tone==='dark'?'Tông tối':'Tông sáng')+'</span>'+ic('v')+'<select aria-label="Lọc tông màu" id="tone">'+[['all','Mọi tông màu'],['dark','Tông tối'],['light','Tông sáng']].map(([k,l])=>'<option value="'+k+'" '+(tone===k?'selected':'')+'>'+l+'</option>').join('')+'</select></label></div><div class="pills">'+[-1,0,27,28,29,21,22,23,24,25,26,17,18,19,20,14,15,16,12,13,11,1,2,3,4,5,6,7,8,9,10].map(i=>btn('cat:'+i,i===-1?'Tất cả':cats[i],'',cat===i?'active':'')).join('')+'</div><div id="cards" class="cards"></div><footer>Arc Studio 5.1 · Xem thử trên web '+btn('about','Thông tin bản xem thử','','link')+'</footer>';grid()
}
function enter(o,remember=true,tab=0){
 if(f<0)backY=scrollY;f=family(o);t={...o};section=tab;focus=0;edit=null;light=original=false;individual=true;preserve=true;take=48;selected.clear();localQ=appQ='';
 if(remember)history.pushState({theme:f},'','#chu-de/'+f+suffix(tab));
 header();workspace();scrollTo(0,0)
}
function exit(reset=false){f=-1;edit=null;if(reset){home=0;cat=-1;tone='all';q='';backY=0}library();scrollTo(0,backY)}
const linkTo=(i)=>{if(location.hash)history.replaceState(null,'',location.pathname+location.search);exit(true);if(i!==0){home=i;library()}};
function workspace(){
 document.body.classList.add('inside');document.title=F[f].name+' · Arc Studio';
 main.innerHTML='<div class="innerTop">'+btn('back','','back','circle','Quay lại')+'<div><h1>'+F[f].name+'</h1><small>'+title(t)+(data.common.id===t.id?'  ·  Kiểu chung':'')+'</small></div><nav>'+['Kiểu','Ứng dụng','Kho icon','Widget','Áp dụng'].map((label,i)=>btn('section:'+i,label,['drop','grid','book','widget','ok'][i],section===i?'on':'')).join('')+'</nav>'+like(f)+'</div><div id="surface"></div>';
 if(edit) editor();else [styles,apps,logos,widgets,apply][section]()
}
function styleFor(k){return data.apps[k]||t}
function tile(o,k,action,yes=false){return btn(action,icon(o,k)+'<span>'+esc(marks[k][0])+'</span>'+(yes?'<em>'+ic('check')+'</em>':''),'','tile '+(yes?'chosen':''),marks[k][0])}
function stage(o,label){
 return '<div class="stageGrid">'+mainSet.map(k=>tile(o,k,'one:'+k)).join('')+'</div>'+(label?'<div class="sub">'+esc(label)+'</div>':'')
}
function styles(){
 $('#surface').innerHTML='<div class="studio"><div><div class="stage '+(f===0&&!light?'glass':'')+(light?' bright':'')+'" style="'+surface(t,light)+'"><div class="row stageTop">'+btn('section:1','App mẫu','grid')+btn('compare','So sánh')+btn('light',light?'Nền tối':'Nền sáng')+'</div>'+stage(t,'')+'</div><div class="actions">'+btn('edit:1','Tùy chỉnh','tune','btn')+btn('edit:0','Pha màu','color','btn')+btn('section:1','Chỉnh nhóm','grid','btn')+'</div>'+btn('section:4','Tạo APK riêng','stack','btn stretch primary')+btn('screen','Xem trên màn hình chính','phone','btn stretch')+'</div><section class="panel"><div class="row"><h2>Chọn kiểu</h2>'+btn('save','Lưu kiểu','save','link')+'</div><div class="options">'+F[f].ids.map(id=>btn('style:'+id,icon({id},mainSet[0])+'<b>'+R[id].name+'</b>','','variant '+(t.id===id?'selected':''))).join('')+'</div><p class="muted">'+F[f].detail+'.</p></section></div>'
}

let startEdit,keys=[],pool=[],returnPick=false;
function start(o,tab=0,apps=[]){
 edit={...o};startEdit={...o};editTab=tab;keys=[...apps];focus=keys[0]??0;groupScope=false;workspace();scrollTo(0,0)
}
const slide=(name,label,value,min,max,unit='%')=>'<label class="slider"><span>'+label+'<output>'+value+unit+'</output></span><input type="range" data-prop="'+name+'" min="'+min+'" max="'+max+'" value="'+value+'" data-unit="'+unit+'"></label>';
const colorTool=(name,label,c)=>'<label class="color">'+label+'<small>'+c.toUpperCase()+'</small><input aria-label="'+label+'" type="color" data-prop="'+name+'" value="'+c+'"></label>';
function drawEdit(){
 $('#big').innerHTML=icon(edit,focus);
 $('#sample').innerHTML=(keys.length>1?keys.slice(0,4):mainSet.slice(0,4)).map(k=>btn('focus:'+k,icon(merged(k),k),'','',marks[k][0])).join('');
 $('#focusLabel').textContent=marks[focus][0]
}
function merged(k){
 if(keys.length<=1||groupScope)return edit;
 const prev=styleFor(k),a={...edit};
 for(const prop of ['scale','logo','x','y']){if(prev[prop]!=null)a[prop]=prev[prop];else delete a[prop]}return a
}
function editor(){
 let r=recipe(edit);
 const colorPane='<div class="swatches">'+colors.map(([n,a,b],i)=>btn('color:'+i,'<i style="background:linear-gradient(135deg,'+a+','+b+')"></i>','','swatch',n)).join('')+'</div>'+colorTool('tint','Nhuộm nền',edit.tint||r.top)+colorTool('tint2','Màu chuyển',edit.tint2||r.bottom)+slide('opacity','Độ nhuộm',edit.opacity??55,0,100)+colorTool('ink','Màu logo',edit.ink||r.ink||(r.bright?'#152444':'#f5faff'));
 const feel=slide('light','Độ sáng',edit.light||100,40,160)+slide('shadow','Bóng đổ',edit.shadow??4,0,24,' px')+slide('round','Bo góc',edit.round??0,0,50)+btn('light',light?'Xem trên nền tối':'Xem trên nền sáng','','btn stretch');
 const shape=slide('scale','Cỡ logo',edit.scale??r.size,50,125)+slide('x','Vị trí ngang',edit.x||0,-25,25)+slide('y','Vị trí dọc',edit.y||0,-25,25)+btn('pick','Đổi logo từ thư viện','book','btn stretch')+(edit.logo!=null?btn('clearLogo','Khôi phục logo','','link'):'');
 $('#surface').innerHTML='<div class="studio edit"><div class="stage editStage '+(f===0&&!light?'glass':'')+(light?' bright':'')+'" style="'+surface(edit,light)+'"><div class="row stageTop"><span id="focusLabel"></span>'+btn('compare','So sánh')+btn('light',light?'Nền tối':'Nền sáng')+'</div><div id="big"></div><div id="sample"></div></div><section class="panel"><div class="row"><h2>'+(keys.length>1?'Chỉnh '+keys.length+' ứng dụng':keys.length===1?esc(marks[keys[0]][0]):'Tùy chỉnh '+F[f].name)+'</h2>'+btn('reset','Đặt lại','','link')+'</div><div class="segments">'+['Màu',f===0?'Kính':'Bề mặt','Logo'].map((s,i)=>btn('etab:'+i,s,'',i===editTab?'active':'')).join('')+'</div>'+(keys.length>1?'<label class="sync"><input type="checkbox" id="sync" '+(groupScope?'checked':'')+'> Đồng bộ cả logo, cỡ và vị trí</label>':'')+[colorPane,feel,shape][editTab]+'<div class="actions">'+btn('cancel','Hủy','','btn')+btn('commit',keys.length>1?'Lưu nhóm':keys.length===1?'Lưu cho app':'Lưu vào chủ đề','','btn primary')+'</div></section></div>';drawEdit()
}
function save(o){data.tweaks[f]={...o};if(!data.saved.includes(f))data.saved.unshift(f);keep('Đã lưu vào trình duyệt')}
function apps(){
 $('#surface').innerHTML='<div class="panel"><div class="row flex"><h2>Ứng dụng mẫu</h2>'+field('appQ','Tìm ứng dụng',appQ)+'</div><div id="groups" class="pills">'+data.groups.map((g,i)=>btn('group:'+i,esc(g.name))).join('')+'</div><div id="appList" class="appGrid"></div><div id="selection"></div></div>';appList()
}
function appList(){
 pool=testApps.filter(k=>norm(marks[k][0]).includes(norm(appQ)));
 $('#appList').innerHTML=pool.map(k=>tile(styleFor(k),k,'choose:'+k,selected.has(k))).join('')||'<p>Không có app phù hợp.</p>';
 $('#selection').innerHTML='<div class="row flex"><div class="row">'+btn('all',selected.size?'Bỏ chọn ('+selected.size+')':'Chọn tất cả','','link')+(selected.size>1?btn('newGroup','Lưu nhóm','save','link'):'')+'</div>'+btn('batch',selected.size>1?'Chỉnh nhóm':'Tùy chỉnh','tune','btn primary')+'</div>'
}
function logoList(inPopup=false){
 let target=inPopup?'#popIcons':'#library';
 let found=marks.map((_,i)=>i).filter(k=>norm(marks[k][0]).includes(norm(localQ)));
 $(target).innerHTML='<div class="appGrid">'+found.slice(0,take).map(k=>tile(t,k,(inPopup?'pickLogo:':'inspect:')+k)).join('')+'</div>'+(found.length>take?btn('more','Xem thêm · '+(found.length-take)+' logo','','btn stretch'):found.length?'':'<p class="muted">Không tìm thấy logo này.</p>')
}
function logos(){$('#surface').innerHTML='<section class="panel"><div class="row flex"><h2>Kho icon <small>1.431 logo</small></h2>'+field('logoQ','Tìm logo',localQ)+'</div><div id="library"></div></section>';logoList()}
const now=()=>new Date().toLocaleTimeString('vi-VN',{hour:'2-digit',minute:'2-digit',hour12:false});
const dateVN=()=>new Date().toLocaleDateString('vi-VN',{weekday:'long',day:'numeric',month:'long'});
function calendar(){let d=new Date(),month=d.getMonth(),year=d.getFullYear(),first=(new Date(year,month,1).getDay()+6)%7,n=new Date(year,month+1,0).getDate();return '<b>Tháng '+(month+1)+' / '+year+'</b><span class="cal">'+['T2','T3','T4','T5','T6','T7','CN',...Array(first).fill(''),...Array.from({length:n},(_,i)=>i+1)].map(j=>'<span class="'+(j===d.getDate()?'today':'')+'">'+j+'</span>').join('')+'</span>'}
function homePreview(){
 const o=original?data.common:t;
 $('#surface').innerHTML='<div class="studio phonePage"><div class="phone '+(family(o)===0?'glass':'')+'" style="'+surface(o)+'"><div class="row"><b data-clock>'+now()+'</b><span>5G '+ic('charge')+'</span></div>'+wBox(widgetData()[1],1,o)+'<div class="stageGrid">'+mainSet.concat([1,2,7,8]).map(k=>tile(original?o:styleFor(k),k,'one:'+k)).join('')+'</div></div><div class="panel"><h2>Màn hình chính</h2>'+methodPicker()+'<p>'+F[f].name+' · '+title(t)+'</p><div class="segments">'+btn('old','Kiểu chung','',original?'active':'')+btn('try','Đang thử','',!original?'active':'')+'</div>'+btn('apply','Dùng làm kiểu chung','ok','btn stretch primary')+(data.previous?btn('undo','Hoàn tác kiểu chung','','btn stretch'):'')+'<p class="muted">Bản web chỉ lưu trên trình duyệt này. Cài APK để dùng Art+ và Live Icon trên Android. Bản phối trên web chưa đồng bộ với APK.</p>'+dl()+'</div></div>'
}
function dialog(title,content,wide=false){pop.className=wide?'wide':'';pop.innerHTML='<div class="row"><h2>'+esc(title)+'</h2>'+closeBtn()+'</div>'+content;pop.showModal()}
function searchDialog(){dialog('Tìm chủ đề',field('popQ','Tên chủ đề hoặc chất liệu',q)+'<div id="suggest"></div>');$('#popQ').focus();suggest(q)}
function suggest(v){$('#suggest').innerHTML=F.map((g,i)=>[g,i]).filter(([g])=>norm(g.name+' '+g.keywords+' '+g.detail).includes(norm(v))).slice(0,10).map(([g,i])=>btn('open:'+pack(i).id,icon(pack(i),mainSet[0])+g.name,'','suggestion')).join('')||'<p>Không có kết quả.</p>'}

function leave(){
 if(pop.open){pop.close();return}
 if(edit){edit=null;workspace();return}
 if(section){history.replaceState({theme:f},'','#chu-de/'+f);section=0;workspace();return}
 if(history.state?.theme!=null)history.back();else linkTo(0)
}
document.addEventListener('click',e=>{
 const el=e.target.closest('[data-a]');if(!el)return;
 const [a,n]=el.dataset.a.split(':'),i=+n;
 switch(a){
 case 'home':linkTo(i);break;
 case 'goMew':if(location.hash!=='#mew')location.hash='mew';else scrollTo(0,0);break;
 case 'goMe':if(location.hash!=='#ca-nhan')location.hash='ca-nhan';else scrollTo(0,0);break;
 case 'goStudio':enter(data.common,true,0);break;
 case 'sampler':showSampler();break;
 case 'slot':sampleChange(i);break;
 case 'samplePick':swapSample(draftTrio,activeSample,i);sampleChange((activeSample+1)%3);break;
 case 'sampleMore':limitSamples+=40;findSample(false);break;
 case 'sampleReset':draftTrio=[...defaultTrio];sampleChange(0);break;
 case 'sampleApply':storeSamples();break;
 case 'cat':cat=i;
 if(home===0)history.replaceState(null,'',location.pathname+location.search+(collectionHashes[cat]||''));
 document.querySelectorAll('.pills button').forEach(b=>b.classList.toggle('active',b===el));el.scrollIntoView({block:'nearest',inline:'nearest'});grid();break;
 case 'search':searchDialog();break;
 case 'about':dialog('Arc Studio 5.1','<p>176 chủ đề, 1.048 kiểu, 17 widget, Mew 2.0 và 12 kiểu pin động, 1.431 logo. Tám icon mẫu của mỗi kiểu được dựng từ bản Android. Các thay đổi màu, logo và hiệu ứng trên web là mô phỏng.</p><p class="muted">Lựa chọn chỉ lưu trên trình duyệt. Trang không đọc thư, không đổi launcher và không lưu icon vào thư viện ảnh.</p>'+dl());break;
 case 'close':pop.close();break;
 case 'open':pop.close();enter(pack(R[i].family).id===i?pack(R[i].family):{id:i});break;
 case 'heart':data.stars=data.stars.includes(i)?data.stars.filter(n=>n!==i):[...data.stars,i];keep();if(f<0)grid();else el.outerHTML=like(i);break;
 case 'back':leave();break;
 case 'quickWidgets':enter(data.common,true,3);break;
 case 'packScope':appOnly=!appOnly;apply();$('#packScope').focus({preventScroll:true});break;
 case 'packKeep':preserve=!preserve;apply();$('#packKeep').focus({preventScroll:true});break;
 case 'packMode':individual=i===0;original=false;apply();break;
 case 'packHelp':packHelp(i===1);break;
 case 'screen':case 'section':{
 const page=a==='screen'?4:i;
 individual=a!=='screen';original=false;
 history.replaceState({theme:f},'','#chu-de/'+f+suffix(page));section=page;edit=null;localQ='';take=48;workspace();scrollTo(0,0);break;}
 case 'style':t={id:i};workspace();break;
 case 'light':light=!light;workspace();break;
 case 'compare':compareIcons();break;
 case 'save':save(t);break;
 case 'edit':start(t,i);break;
 case 'reset':edit={id:startEdit.id};editor();break;
 case 'cancel':edit=null;workspace();break;
 case 'etab':editTab=i;editor();break;
 case 'focus':focus=i;drawEdit();break;
 case 'color':edit.tint=colors[i][1];edit.tint2=colors[i][2];edit.opacity=86;editor();break;
 case 'commit':if(keys.length){
 keys.forEach(k=>data.apps[k]={...merged(k)});keep('Đã lưu cho '+keys.length+' ứng dụng trong bản web');selected.clear();
 }else{t={...edit};save(t)}edit=null;workspace();break;
 case 'pick':localQ='';take=48;dialog('Chọn logo',field('pickQ','Tìm logo')+'<div id="popIcons"></div>',true);logoList(true);break;
 case 'pickLogo':edit.logo=i;if(keys.length>1)groupScope=true;pop.close();editor();break;
 case 'clearLogo':delete edit.logo;editor();break;
 case 'one':pop.close();start(styleFor(i),0,[i]);break;
 case 'inspect':dialog(marks[i][0],'<div class="inspect" style="'+surface(t)+'">'+icon(t,i)+'</div>'+btn('one:'+i,'Tùy chỉnh','tune','btn primary stretch'));break;
 case 'choose':if(selected.has(i))selected.delete(i);else selected.add(i);appList();break;
 case 'all':if(selected.size)selected.clear();else selected=new Set(pool);appList();break;
 case 'batch':if(!selected.size){msg('Chọn ứng dụng trước khi chỉnh');break}start(selected.size===1?styleFor([...selected][0]):t,0,[...selected]);break;
 case 'newGroup':dialog('Lưu nhóm',field('groupName','Tên nhóm')+btn('storeGroup','Lưu','','btn primary stretch'));$('#groupName').focus();break;
 case 'storeGroup':{let name=$('#groupName').value.trim().slice(0,40);if(!name)return msg('Hãy đặt tên nhóm');data.groups=[{name,ids:[...selected]},...data.groups.filter(g=>g.name!==name)];keep('Đã lưu nhóm');pop.close();apps();break}
 case 'group':selected=new Set(data.groups[i].ids);appQ='';apps();break;
 case 'more':take+=48;logoList(pop.open);break;
 case 'old':original=true;apply();break;
 case 'try':original=false;apply();break;
 case 'apply':data.previous=data.common;data.common={...t};save(t);keep('Đã đổi kiểu chung trong bản web');original=false;workspace();break;
 default:widgetCommand(a,i,el);break;
 case 'undo':{const prev=data.previous;data.previous=null;data.common=prev;keep('Đã khôi phục kiểu chung');original=true;workspace();break}
 }
});
document.addEventListener('input',e=>{
 const a=e.target,v=a.value,key=a.dataset.prop;
 if(a.id==='query'){q=v;if(!$('#cards'))library();else grid()}
 if(a.id==='sampleQ')findSample();
 if(a.id==='popQ')suggest(v);
 if(a.id==='tone'){tone=v;$('#toneName').textContent=tone==='all'?'Tông màu':tone==='dark'?'Tông tối':'Tông sáng';grid()}
 if(a.id==='appQ'){appQ=v;appList()}
 if(a.id==='logoQ'||a.id==='pickQ'){localQ=v;take=48;logoList(pop.open)}
 if(a.id==='sync'){groupScope=a.checked;drawEdit()}
 if(key&&edit){
 if(a.type==='color'){edit[key]=v;a.parentElement.querySelector('small').textContent=v.toUpperCase()}
 else{edit[key]=+v;a.parentElement.querySelector('output').textContent=v+a.dataset.unit}
 if((key==='opacity'||key==='tint2')&&!edit.tint)edit.tint=recipe(edit).top;
 if(keys.length>1&&['x','y','scale'].includes(key)&&!groupScope){groupScope=true;$('#sync').checked=true}
 drawEdit()}
});
document.addEventListener('keydown',e=>{
 if(pop.open||['INPUT','TEXTAREA','SELECT'].includes(e.target.tagName))return;
 if(e.key==='Escape'&&['#pet','#mew','#ca-nhan'].includes(location.hash))linkTo(0);else if(e.key==='Escape'&&f>=0)leave();
 if(e.key==='/'&&f<0&&!['#pet','#mew','#ca-nhan'].includes(location.hash)){e.preventDefault();if($('#query').offsetWidth)$('#query').focus();else searchDialog()}
});
pop.addEventListener('click',e=>{if(e.target===pop){const rect=pop.getBoundingClientRect();if(e.clientX<rect.left||e.clientX>rect.right||e.clientY<rect.top||e.clientY>rect.bottom)pop.close()}});
function route(){
 pop.close();
 if(location.hash==='#ca-nhan'){profile50();return}
 if(location.hash==='#mew'){mewStudio();return}
 if(location.hash==='#pet'){petRoom();return}
 const target=Object.keys(collectionHashes).find(k=>collectionHashes[k]===location.hash);
 if(target!==undefined){
  if(home!==0||cat!==Number(target)){home=0;cat=Number(target);q='';tone='all';backY=0}
  exit();return;
 }
 const match=location.hash.match(/^#chu-de\/(\d+)(\/widget|\/apk)?$/);if(match&&F[+match[1]])enter(pack(+match[1]),false,match[2]==="/apk"?4:match[2]?3:0);else exit()}
document.addEventListener('keydown',e=>{
 if(e.target.id==='sampleQ'&&e.key==='Enter'&&!e.isComposing){
  e.preventDefault();$('#sampleResults .suggestion')?.click();
 }
});
window.addEventListener('popstate',route);window.addEventListener('DOMContentLoaded',route,{once:true});

/* Standalone pack preview. Browser choices remain local. */
let individual=true,appOnly=true,preserve=true;
const suffix=tab=>tab===3?'/widget':tab===4?'/apk':'';
const packName=(o=t)=>'Arc · '+F[family(o)].name;
const filePart=s=>norm(s).replace(/[^a-z0-9]/g,'');
function packFile(o=t){
 const slot=String(family(o)+1).padStart(2,'0');
 return 'Arc-'+slot+'-'+filePart(F[family(o)].name)+'-'+filePart(title(o))+'.apk';
}
function packLook(k){
 const local=data.apps[k];if(!local)return t;
 if(preserve)return local;
 const result={...t};
 for(const field of ['logo','scale','x','y'])if(local[field]!=null)result[field]=local[field];
 return result;
}
function methodPicker(){
 return '<div class="segments methodPicker">'+btn('packMode:0','Bộ riêng','',individual?'active':'')+btn('packMode:1','Cá nhân · Live','',!individual?'active':'')+'</div>';
}
function packSwitch(key,name,caption,checked){
 return '<button id="'+key+'" type="button" role="switch" aria-checked="'+checked+'" aria-label="'+name+'" data-a="'+key+'" class="packSwitch"><span><b>'+name+'</b><small>'+caption+'</small></span><i></i></button>';
}
function packHelp(install){
 dialog(install?'Cài '+packName():'Lưu APK trên điện thoại',
  '<div class="packMini" style="'+surface(t)+'">'+mainSet.slice(0,4).map(k=>icon(packLook(k),k)).join('')+'</div>'+
  '<p><b>Trong Arc Studio 5.1</b></p><p>'+F[f].name+' → '+title(t)+' → Tạo APK riêng → '+(install?'Cài bộ này. Xác nhận khi Android hỏi.':'Lưu APK. Chọn thư mục rồi mở file đã lưu để cài.')+'</p>'+
  '<p>Nhấn giữ màn hình chính → Biểu tượng → Art+ → '+packName()+'.</p>'+
  '<p class="muted">Đây là bản xem thử. Tệp tải dưới đây là ứng dụng Arc Studio. Hãy chọn lại kiểu trên điện thoại.</p>'+dl());
}
function apply(){
 if(!individual){homePreview();return}
 const changed=Object.keys(data.apps).map(Number).filter(k=>marks[k]);
 const keys=[...new Set([...changed.slice(0,3),...mainSet])].slice(0,4);
 const show=appOnly?testApps.length+' ứng dụng mẫu · Tạo nhanh hơn':'1.431 logo và ứng dụng trên máy';
 const keepText=preserve?'Các app đã chỉnh giữ nguyên kiểu.':'Đổi chất liệu và màu. Giữ logo, cỡ và vị trí.';
 const customized=changed.length?packSwitch('packKeep','Giữ kiểu riêng ('+changed.length+')',keepText,preserve):'';
 const looks=F[f].ids.map(id=>btn('style:'+id,icon({id})+'<span>'+R[id].name+'</span>','','packSwatch '+(t.id===id?'picked':''),'Thử '+R[id].name).replace('<button ','<button aria-pressed="'+(t.id===id)+'" ')).join('');
 $('#surface').innerHTML='<div class="studio packSheet"><section><div class="stage packStage '+(light?'bright':'')+'" style="'+surface(t,light)+'">'+
  '<div class="stageTop">'+btn('section:0','Chỉnh kiểu','tune')+btn('light',light?'Nền tối':'Nền sáng','drop')+'</div>'+
  '<div class="stageGrid">'+keys.map(k=>tile(packLook(k),k,'one:'+k)).join('')+'</div></div>'+
  '<div class="packChoices">'+looks+'</div></section>'+
  '<section class="panel packPanel"><div class="row"><h2>'+packName()+'</h2><span class="previewTag">Xem thử</span></div><small>'+title(t)+'</small>'+
  methodPicker()+packSwitch('packScope','Chỉ app đã cài',show,appOnly)+customized+
  '<div class="packActions">'+btn('packHelp:1','Cài bộ này','phone','btn primary')+btn('packHelp:0','Lưu APK','down','btn')+'</div>'+
  '<small class="previewFile">'+packFile()+'</small>'+
  '<div class="packTip"><b>Sau khi cài</b><p>Nhấn giữ màn hình chính → Biểu tượng → Art+ → '+packName()+'.</p>'+
  '<p>Đổi màu sẽ cập nhật cùng bộ. Chủ đề khác và gói Cá nhân vẫn được giữ.</p></div>'+
  '<p class="muted">Web chỉ mô phỏng. Mở Arc trên Android để tạo và cài APK.</p></section></div>';
}

// Keep the editor and stored app overrides intact. Only the clipping boundary moves.
function comparison51(k){
 const original=data.apps[k]||data.common;
 return [original,edit?merged(k):t];
}
function compareIcons(){
 const apps=edit&&keys.length?keys.slice():Array.from(new Set([...(edit?[focus]:[]),...mainSet]));
 let index=Math.max(0,apps.indexOf(focus)),bright=light;
 dialog('So sánh','<div class="compare51">'+
  '<div class="bar51"><strong id="cmpName" aria-live="polite"></strong><button id="cmpLight" class="btn"></button></div>'+
  '<div id="cmpArt" aria-hidden="true"></div>'+
  '<div class="bar51"><button id="cmpOld">Đang dùng</button><button id="cmpNew">Bản chỉnh</button></div>'+
  '<input type="range" id="cmpSlide" min="0" max="100" value="50" aria-label="So sánh hai kiểu icon">'+
  '<div class="steps51">'+(apps.length>1?'<button class="btn" id="cmpPrev" aria-label="Icon trước">Trước</button><button class="btn" id="cmpNext" aria-label="Icon tiếp theo">Tiếp</button>':'')+
  btn('close','Xong','','btn primary')+'</div></div>');
 const frame=$('#cmpArt'),slider=$('#cmpSlide'),tone=$('#cmpLight');
 function cut(value){
  slider.value=value;frame.style.setProperty('--cut51',slider.value+'%');
  slider.setAttribute('aria-valuetext',slider.value+'% đang dùng, '+(100-slider.value)+'% bản chỉnh');
 }
 function render(){
  const key=apps[index],[old,next]=comparison51(key);
  $('#cmpName').textContent=(apps.length>1?(index+1)+'/'+apps.length+' · ':'')+marks[key][0];
  frame.innerHTML='<div>'+icon(old,key)+'</div><div>'+icon(next,key)+'</div><i></i>';
 }
 function shade(){
  tone.textContent=bright?'Nền tối':'Nền sáng';frame.classList.toggle('day51',bright);
 }
 if(apps.length>1){
  $('#cmpPrev').onclick=()=>{index=(index+apps.length-1)%apps.length;render()};
  $('#cmpNext').onclick=()=>{index=(index+1)%apps.length;render()};
 }
 tone.onclick=()=>{bright=!bright;shade()};
 $('#cmpOld').onclick=()=>cut(100);$('#cmpNew').onclick=()=>cut(0);
 slider.oninput=()=>cut(slider.value);
 const scrub=e=>{
  const box=frame.getBoundingClientRect();
  cut(Math.round(100*(e.clientX-box.left)/Math.max(box.width,1)));
 };
 frame.onpointerdown=e=>{if(!e.isPrimary||e.button!==0)return;frame.setPointerCapture(e.pointerId);scrub(e)};
 frame.onpointermove=e=>{if(frame.hasPointerCapture(e.pointerId))scrub(e)};
 frame.onpointerup=e=>{if(frame.hasPointerCapture(e.pointerId))scrub(e)};
 render();shade();cut(50);
}
