'use strict';
/* The meter artwork is drawn from a real 0–100 level in Android. This version uses the preview slider. */
const skins50=['Kính lỏng','Đuôi mèo','Hồ cá','Pixel','Pha lê','Nhịp tim','Ngân hà','Ôm pin','Dấu chân','Trà sữa','Hoa sen','Mặt trăng'];
const colors50=['#95ffe3','#ffbf96','#d8b5ff','#a1d2ff'];
const glow50=o=>o.hue<0?colors50[o.tint]:'hsl('+o.hue+' 94% 76%)';
const power50=o=>o.mode===2||o.mode===3&&(o.plug||o.level<=o.low);
const night50=(o,h=new Date().getHours())=>o.night&&o.from!==o.until&&(o.from<o.until?h>=o.from&&h<o.until:h>=o.from||h<o.until);
function gauge50(node,id,pct,charging,accent,sec=0,amp=55){
 const g=node.getContext('2d'),ink='#0a1930',milk='#f2ffff',v=Math.min(1,Math.max(0,pct/100)),a=amp/100;
 const t=sec*(.65+a*1.6)*(charging?1.5:1),{cos,sin,PI}=Math;
 const shape=(d,c,pen=0,alpha=1)=>{
  const p=typeof d==='string'?new Path2D(d):d;g.globalAlpha=alpha;
  if(pen){g.lineWidth=pen;g.strokeStyle=c;g.stroke(p)}
  else{g.fillStyle=c;g.fill(p)}
  g.globalAlpha=1;
 };
 const oval=(x,y,r,c,h=r,w=0,alpha=1)=>{let p=new Path2D();p.ellipse(x,y,r,h,0,0,2*PI);shape(p,c,w,alpha)};
 const arc=(x,y,r,s,d,c,w)=>{let p=new Path2D();p.arc(x,y,r,s,s+d);shape(p,c,w)};
 const box=(x,y,w,h,r,c,pen=0,alpha=1)=>{let p=new Path2D();p.roundRect(x,y,w,h,r);shape(p,c,pen,alpha)};
 g.save();g.setTransform(node.width/100,0,0,node.height/100,0,0);g.clearRect(0,0,100,100);g.lineJoin=g.lineCap='round';
 const fill=g.createLinearGradient(25,15,66,93);fill.addColorStop(0,milk);fill.addColorStop(.65,accent);fill.addColorStop(1,accent);
 function volume(path,scale=1,top=0,bottom=100,thick=4){
  const p=new Path2D(path);shape(p,accent,0,.17);g.save();g.clip(p);
  if(v){
   let w=new Path2D();w.moveTo(0,107);
   for(let x=0;x<=100;x+=3)w.lineTo(x,v===1?-1:bottom-(bottom-top)*v+5.5*a*scale*sin(x*.08+t*2.5));
   w.lineTo(104,105);w.closePath();shape(w,fill);shape(w,milk,2,.68)
  }
  g.restore();shape(p,accent,thick);
 }
 switch(id){
 case 0:case 2:{
  let drop='M50 6C39 22 14 44 14 62C14 108 86 108 86 62C86 44 61 22 50 6Z';
  if(id===2){
   const bowl=new Path2D();bowl.arc(50,50,42,0,2*PI);volume(bowl);
   g.save();g.translate(50+15*sin(t),52+7*cos(t*2));g.scale(cos(t)<0?-1:1,1);
   shape('M-9 0 -24 -11 -24 11Z','#ff805c');oval(0,0,16,'#ffae55',11);oval(9,-2,2.8,ink);
   shape('M-5 -7V7',milk,4);g.restore();arc(50,50,33,3.62,.68,milk,4)
  }else{volume(drop);shape('M28 55L37 41',milk,4)}
  for(let i=0;i<3;i++)oval(43+12*i+4*sin(t*2+i),84-(t*17+i*17)%48,i+2,'#ffffffa0');break;
 }
 case 1:{
  let s=1.62,d=5.76*v;
  arc(50,50,37,s,5.76,'#ffffff27',14);if(v)arc(50,50,37,s,d,accent,14);
  for(let i=1;i<10*v;i++)arc(50,50,37,s+i*.576,.045,'#ffffff9a',11);
  oval(50+37*cos(s+d),50+37*sin(s+d),6+1.7*sin(t*3)*a,milk);
  shape('M31 51L32 31 46 42H54L68 31 69 51Z',accent);oval(50,53,19,accent,14);oval(42,51,2.6,ink);oval(58,51,2.6,ink);break;
 }
 case 3:
  box(89,41,8,18,0,accent);box(6,28,81,44,1,accent,5);
  for(let j=0;j<5;j++){let x=12+15*j,u=Math.max(0,Math.min(1,5*v-j));box(x,35,11,30,1,accent,0,.22);if(u)box(x,65-30*u,11,30*u,1,accent)}
  if(charging)box(12+15*Math.floor(t*2%5),36,10,7,0,milk);
  else if(v>0)box(12,36,Math.min(v*70,11),4,0,milk,0,.45+.4*sin(t*2));break;
 case 4:
  g.save();g.translate(50,50);g.rotate(sin(t)*.11*a);g.translate(-50,-50);
  volume('M50 5L85 30 76 73 50 95 24 73 15 30Z',0);shape('M15 30 50 5 38 54Z','#ffffff88');shape('M85 30 38 54 50 95Z','#1939c96e');shape('M50 5 38 54 85 30Z','#ffffff60');oval(38,53,3+2*sin(t*3)*a,milk);g.restore();break;
 case 5:{
  const k=.92+.09*a*Math.pow(Math.max(0,cos(t*4)),4);
  g.save();g.translate(50,52);g.scale(k,k);g.translate(-50,-52);
  volume('M50 91C-42 31 35 -10 50 32C65 -10 142 31 50 91Z',.45);shape('M20 52H35L44 39 53 64 60 52H79',v>.48?ink:milk,4);g.restore();break;
 }
 case 6:
  oval(50,50,42,accent,42,5,.25);if(v)arc(50,50,42,-PI/2,2*PI*v,accent,5);
  oval(50,50,24,fill);g.save();g.translate(50,50);g.rotate(-.5);
  oval(0,0,40,'#e8dcff',11,4);oval(40*cos(t),11*sin(t),6,'#ffbc72');oval(13,-33,3,milk);g.restore();break;
 case 8:{
  const pad=new Path2D('M50 39C32 39 7 72 21 85C32 96 40 86 50 86C60 86 68 96 79 85C93 72 68 39 50 39Z');
  for(let i=0;i<4;i++){
   const x=16+22*i,y=(i===0||i===3?36:21)+3*sin(4*t-i)*a;
   pad.moveTo(x+8,y);pad.ellipse(x,y,8,12,0,0,2*PI);
  }
  volume(pad,.48,0,100,3);oval(38,63,3,ink);oval(62,63,3,ink);
  shape('M44 69Q50 76 56 69',ink,3);break;
 }
 case 9:{
  shape('M57 44L70 6',milk,6);volume('M18 24H82L72 92H28Z',1,24,92);
  for(let i=0;i<5;i++){
   const x=35+7.5*i,y=84-(i%2)*14-5*sin(t*3+i)*a;
   oval(x,y,5,ink);oval(x-1,y-1,1.6,milk);
  }
  shape('M14 23H86',milk,7);break;
 }
 case 10:{
  const open=(18+v*16+3*a*sin(t*2))*PI/180;
  for(let i=-2;i<=2;i++){
   g.save();g.translate(50,77);g.rotate(i*open);g.translate(-50,-77);
   const top=11+Math.abs(i)*8;
   volume('M50 83C20 63 44 28 50 '+top+'C56 28 80 63 50 83Z',.18,top,83,2.8);g.restore();
  }
  shape('M28 92H72',milk,3);oval(50,78,5,'#ffcb68');break;
 }
 case 11:{
  oval(50,50,43,accent,43,6,.19);if(v)arc(50,50,43,-PI/2,2*PI*v,accent,6);
  shape('M63 24C24 8 8 72 49 79C65 81 76 71 79 58C49 68 38 38 63 24Z',fill);
  const r=5+3*a*sin(t*3);oval(63,36,r,milk,r*.25);oval(63,36,r*.25,milk,r);oval(74,47,2+a*cos(t*3),milk);break;
 }
 default:
  box(40,9,20,13,4,accent);box(22,19,56,69,11,accent,5);if(v)box(28,82-v*57,44,v*57,5,fill);
  for(let i of [-1,1]){const y=60+3*sin(t*2)*a;oval(50+30*i,y,13,'#ffdda8');oval(50+30*i,y+2,5,'#ff9192')}
 }
 if(charging&&id!==3){oval(78,74,16,ink);shape('M81 60L68 76H77L74 88 88 70H80Z','#ffdc76')}
 g.restore();
}
