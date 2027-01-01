package vn.luuly.arcplus;

import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Arc 5.1. Paint the peripheral details around the logo's safe area. */
final class StudioArt extends Atelier {
 private static final int CARAMEL=0xff985026, PINK=0xffff96aa, MINT=0xff89f6dd;
 StudioArt(GlassStyle g,Canvas canvas){super(g,canvas);}

 @Override void under(){
  switch(f){
   case PAW:
    for(int i=0;i<4;i++){
     int st=save();float x=44+i*50,y=i==0||i==3?61:37;
     c.rotate(11*(i-1.5f),x,y);
     oval(shade,x,y+3,24,29);oval(hi,x,y,24,29);oval(mix(lo,PINK,.67f),x,y,18,22);
     oval(0x87ffffff,x-4,y-10,8,5);restore(st);
    }break;
   case PLUSH:
    for(int x:new int[]{51,189}){
     ball(mix(hi,lo,.48f),x,48,41);round(x,48,27,mix(PINK,hi,.45f),shade);
     arc(CREAM,3,x,48,30,30,182,142);
    }break;
   case WOOLLY:
    int n=15+(int)(9*fine);
    for(int i=0;i<n;i++){
     float a=TAU*i/n,x=120+88*cos(a),y=121+84*sin(a);
     round(x,y,27+rand(5),mix(W,hi,.32f),mix(lo,shade,.3f));
     arc(alpha(edge,.5f),3,x,y,14,15,37,248);
    }break;
   case MOTH:
    for(int s:new int[]{-1,1}){
     int st=save();c.scale(s,1,120,120);
     oval(shade,52,167,47,54);oval(lo,52,165,45,51);
     oval(shade,52,78,50,62);oval(hi,52,76,49,60);
     arc(cream(),3,52,76,42,52,100,178);arc(cream(),3,52,165,37,43,80,145);
     for(int k=0;k<3+4*fine;k++)dot(mix(lo,PINK,.58f),16+k*3,52+k*10,4);
     dot(cream(),21,166,7);dot(cream(),28,188,5);restore(st);
    }break;
  }
 }
 private int cream(){return mix(CREAM,edge,.29f);}
 @Override void decorate(){
  switch(f){
   case NONLA:
    grain(1400,1.9f,.48f);stitch(.905f,shade,cream(),2.4f,8);
    curve(0xffed4560,7,30,78,7,220,214,277,215,62);quiet(90,.58f);break;
   case HOIAN: town();break;
   case TERRACE: fields();break;
   case PHIN:
    box(0xccfff0c8,8,181,232,245,12);
    for(int i=0;i<5+fine*10;i++)oval(alpha(CARAMEL,.7f),42+rand(152),174+rand(14),rand(5)+4,3);
    for(int y=0;y<2;y++)line(alpha(W,.5f),5,31,42+y*160,212,42+y*160);
    box(0x66ffffff,37,45,46,192,8);box(0x38ffffff,193,52,202,180,6);
    quiet(90,.54f);break;
   case PAW:case PLUSH:case WOOLLY:case MOTH:
    textile();break;
   default:
    glass();
  }
 }
 @Override void over(){
  if(f==NONLA){
   Path hat=new Path();hat.moveTo(11,76);hat.lineTo(116,9);hat.quadTo(120,6,124,9);
   hat.lineTo(229,76);hat.quadTo(120,99,11,76);
   fill(hat,0xfff7d28a);int st=save();c.clipPath(hat);
   int count=9+(int)(fine*18);
   for(int i=0;i<count;i++){
    float x=237f*i/count;poly((i&1)==0?0x509e520a:0x7ffff7cf,120,5,x,91,x+236f/count,91);
   }
   for(int h=1;h<=5;h++)curve(0x77914b10,1.5f,10,12+12*h,75,16+12*h,174,17+12*h,230,12+12*h);
   restore(st);stroke(hat,0xff9d5327,3);curve(0xffffedbc,4,17,75,80,87,168,87,223,75);
   line(RED,4,113,12,127,12);
  }else if(f==PHIN){
   box(shade,47,9,193,47,12);box(0xff7d8590,49,10,191,43,11);
   for(int i=0;i<11;i++)box(mix(0xff6d7078,0xfffff6de,.9f-.13f*Math.abs(i-3)),48+13*i,13,62+13*i,40,2);
   box(shade,13,37,227,55,8);box(0xffb8afaa,13,36,227,51,8);box(0xfff5fafc,25,38,208,42,3);
   ball(CARAMEL,120,64,6);
  }else if(f==PLUSH||f==WOOLLY){
   for(int x:new int[]{84,156}){
    dot(shade,x,70,6);dot(W,x-1,68,2);oval(0x99ff7d8f,x<120?x-13:x+13,82,11,5);
   }
   oval(cream(),120,75,21,13);oval(0xff57353c,120,72,7,5);
   for(int s:new int[]{1,-1})curve(shade,2.6f,120,75,120,82,120+7*s,83,120+10*s,78);
  }else if(f==MOTH){
   for(int s:new int[]{-1,1}){
    curve(shade,4,120,35,120+9*s,20,120+17*s,12,120+27*s,11);
    dot(cream(),120+27*s,11,6);
   }
  }
 }
 private void town(){
  glow(0x88ffb153,70,35,90);
  for(int side=0;side<2;side++){
   int st=save();if(side==1)c.scale(-1,1,120,120);
   for(int k=0;k<3;k++){
    float x=45-k*24,y=174+k*8-side*14;
    box(k==0?0xffd6893f:0xfffcc46b,x-14,y-27,x+16,200,1);
    poly(0xff593236,x-18,y-23,x-1,y-39,x+18,y-23);
    line(0xff301f34,3,x-18,y-23,x+18,y-23);
    box(0xff76492d,x-9,y-17,x+9,y-3,2);line(BRASS,2,x,y-16,x,y-4);
   }
   restore(st);
  }
  box(mix(0xff238698,lo,.6f),0,189,240,240,1);
  for(int j=0;j<37;j++){float x=rand(230),y=193+rand(44);line(j%3==0?BRASS:0x8ea3feff,2+rand(2),x,y,x+5+rand(22),y);}
  curve(shade,3,-7,14,70,35,165,53,245,5);
  int lamps=4+Math.round(4*fine);
  for(int i=0;i<lamps;i++){
   float u=(i+.5f)/lamps,x=240*u,y=16+76*u*(1-u)-6*u;
   line(shade,2,x,y-1,x,y+13);line(RED,2,x,y+22,x,y+39);
   round(x,y+18,11,0xfffff27a,(i&1)==1?0xfff55132:0xffec2b57);
   oval(0x88fff669,x,y+18,4,10);
  }
  quiet(88,.68f);
 }
 private void fields(){
  dot(0xffffda85,174,47,23);line(0x9cfffde4,4,119,50,164,50);
  for(int k=0;k<3;k++){
   float y=65+k*15;poly(mix(hi,shade,.30f+k*.15f),-8,y,44,y-44+16*k,112,y-5,167,y-14,228,y-37,249,y-26,249,202,-8,202);
  }
  int n=5+(int)(6*fine);
  for(int k=0;k<n;k++){
   float t=k/(float)n,y=119+t*132;
   Path q=new Path();q.moveTo(-9,y-3);q.cubicTo(40,y-34,86,y+36,151,y);q.quadTo(193,y-26,251,y-30);
   q.lineTo(251,250);q.lineTo(-9,250);q.close();
   fill(q,mix(0xffd9d960,mix(0xff257761,lo,.28f),t));stroke(q,mix(0xffffee8d,lo,t*.72f),3);
  }
  quiet(109,.94f);
 }
 private void textile(){
  padded(.85f);
  if(f==PLUSH){
   for(int y=8;y<240;y+=11)for(int x=10;x<236;x+=13){
    line(0x42ffffff,3,x,y,x+5,y+6);line(alpha(shade,.33f),3,x+5,y+6,x+10,y);
   }
  }
  grain(2400,2.3f,.51f);stitch(.89f,alpha(shade,.56f),alpha(cream(),.95f),2.5f,6);
  quiet(86,.78f);
 }
 private void drop(float x,float y,float r){
  round(x,y,r,alpha(W,.66f),alpha(shade,.55f));
  arc(0xbfffffff,1+r*.13f,x,y,r*.77f,r*.75f,205,64);
  arc(alpha(MINT,.85f),1+r*.12f,x,y,r*.78f,r*.79f,32,73);
  dot(W,x-r*.2f,y-r*.5f,Math.max(1,r*.13f));
 }
 private void glass(){
  // A thinner translucent core and a denser curved rim keep the logo legible.
  color(alpha(K,lightMark?.31f:.19f));
  p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));c.drawPath(path,p);p.setXfermode(null);
  glow(alpha(W,.32f*shine),53,20,110);
  glow(alpha(MINT,.26f*shine),188,222,84);
  switch(f){
   case OPTIC:
    for(int i=0;i<4;i++){
     int st=save();c.rotate(45+i*90+v*9,120,120);
     float R=91+fine*12;
     arc(i%2==0?0xaffeebae:0x996dffff,6,120,120,R,R,5,66);
     arc(alpha(W,.8f*shine),2.8f,120,120,R+5,R+5,11,51);
     ball(MINT,120+R,120,6+fine*3);restore(st);
    }
    border(0x46ffffff,7,.77f);break;
   case PEARL51:
    for(int k=0;k<8+fine*9;k++){
     float a=TAU*k/(8+fine*9),r=95+rand(7);
     drop(120+cos(a)*r,120+sin(a)*r,k%3==0?16:6+rand(5));
    }break;
   case RAIN51:
    for(int k=0;k<19+fine*47;k++){
     float x=11+rand(218),y=10+rand(213);
     if(Math.hypot(x-120,y-120)<79)continue;
     line(0x66b6f5ff,1.9f,x,y,x+8,y-22);drop(x,y,2+rand(7));
    }break;
   case RAY51:
    for(int j=0;j<2;j++){
     int st=save();c.rotate(180*j,120,120);
     for(int k=0;k<3+6*fine;k++){
      int tone=Color.HSVToColor(140,new float[]{(169+k*19+v*32+j*66)%360,.62f,1});
      curve(tone,7,-8,163-5*k,59,174-6*k,-8,63-6*k,221,26-7*k);
     }
     curve(0xbcffffff,3,-8,168,59,180,-8,68,221,30);restore(st);
    }break;
  }
  border(alpha(K,.5f*deep),3,.925f);border(alpha(W,.54f*shine),3,.948f);
  star(53,39,10,.27f,0xe0ffffff);star(185,198,6,.3f,0xd2ffffff);
 }
}
