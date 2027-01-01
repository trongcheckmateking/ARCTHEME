package vn.luuly.arcwidgets;

import android.graphics.*;
import android.util.LruCache;
import static vn.luuly.arcwidgets.PetState.*;

/** A transparent portrait shared by the launcher, editor and web preview. */
final class PetPortrait {
 private static final LruCache<Integer,Bitmap> portraits=new LruCache<>(8);
 private static final int BROWN=0xff41243a,MILK=0xfffff4e3,BLUSH=0xffff8b95,BLACK=0xff312942;
 private final Canvas c;
 private final Paint p=new Paint(3);
 private final int id,pose,gear,fur,shadow,mark;
 static Bitmap get(int id,int pose,int gear){
  int key=id*32+pose*3+gear;
  Bitmap b=portraits.get(key);if(b!=null)return b;
  b=Bitmap.createBitmap(288,288,Bitmap.Config.ARGB_8888);
  new PetPortrait(new Canvas(b),id,pose,gear).paint();
  portraits.put(key,b);return b;
 }
 float lift,breathe,wag,turn,step,action,nod;
 boolean blink;
 PetPortrait(Canvas canvas,int kind,int mood,int rank){
  c=canvas;id=kind;pose=mood;gear=rank;
  fur=new int[]{0xffffd08d,0xffffab60,0xfffff9ff,0xfff7fbff}[id];
  shadow=new int[]{0xffce682d,0xffa94321,0xffd492bb,0xffaca5ce}[id];
  mark=new int[]{0xffcd662b,0xffc35825,0xffff91b2,BLACK}[id];
 }
 private void color(int col){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(col);}
 private void oval(int col,float x,float y,float rx,float ry){color(col);c.drawOval(x-rx,y-ry,x+rx,y+ry,p);}
 private void grad(float x,float y,float rx,float ry,int a,int b){
  color(-1);p.setShader(new LinearGradient(x,y-ry,x+rx*.23f,y+ry*1.4f,a,b,Shader.TileMode.CLAMP));
  c.drawOval(x-rx,y-ry,x+rx,y+ry,p);
 }
 private void line(int col,float w,float x,float y,float u,float v,float a,float b){
  color(col);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);
  Path path=new Path();path.moveTo(x,y);path.quadTo(u,v,a,b);c.drawPath(path,p);
 }
 private void heart(float x,float y,float scale){
  c.save();c.translate(x,y);c.scale(scale,scale);
  Path q=new Path();q.moveTo(0,19);q.cubicTo(-45,-13,-10,-28,0,-10);
  q.cubicTo(10,-28,45,-13,0,19);color(0xffff4769);c.drawPath(q,p);
  oval(0xfffee6f1,-11,-8,4,3);c.restore();
 }
 private void ears(){
  if(id==2){
   c.save();c.rotate(15,197,85);
   grad(197,70,30,64,fur,shadow);oval(mark,197,63,16,44);oval(0xffffb9ce,197,59,12,33);c.restore();
  }else if(id==3){
   grad(210,86,40,41,0xff50455d,0xff150f29);oval(0xff795775,210,86,24,24);
  }else{
   Path q=new Path();q.moveTo(157,92);q.quadTo(219,11,232,54);q.quadTo(246,109,218,140);q.close();
   color(fur);c.drawPath(q,p);
   q.reset();q.moveTo(179,91);q.quadTo(221,39,222,70);q.lineTo(218,111);
   color(id==0?0xfff08070:0xffba562b);c.drawPath(q,p);
  }
 }
 private void spark(float x,float y,float d){
  line(0xffffdf6b,5,x,y-d,x,y,x,y+d);line(MILK,5,x-d,y,x,y,x+d,y);
 }
 private void eye(){
  if(id==3){c.save();c.rotate(25,190,146);oval(BLACK,190,146,27,34);c.restore();}
  if(blink||pose==LOVE||pose==FUN||pose==YUM||pose==SLEEP||pose==TIRED){
   float n=pose==SLEEP||pose==TIRED?22:-24;
   line(id==3?MILK:BROWN,8,171,144,188,144+n,204,144);
  }else{
   oval(0xff2b172d,187,144,16,21);
   oval(0xff76413e,187,156,10,6);oval(-1,182,136,6,7);oval(-1,194,146,3,3);
   if(pose==HUNGRY)line(BROWN,5,171,109,175,118,193,116);
  }
 }
 void paint(){
  oval(0x39050921,144,259,107-lift*.5f,15);
  c.save();c.translate(0,-lift);
  c.scale(1-.02f*breathe,1+.025f*breathe,144,250);
  if(id<2){
   c.save();c.rotate(wag,221,237);
   line(shadow,30,199,245,269,240,250,187);
   line(fur,23,197,241,264,238,250,185);
   line(id==0?mark:MILK,23,251,195,252,189,250,184);c.restore();
  }
  grad(144,208,86,58,fur,shadow);
  oval(MILK,144,216,61,46);
  c.save();
  c.translate(turn*5,Math.abs(step)*-5+action*(pose==YUM?17:0));
  c.rotate(nod,144,171);
  if(pose==FUN||pose==WAKE)c.translate(0,-8);
  c.rotate(pose==SLEEP?9:pose==LOVE?-9:pose==HUNGRY?7:-3,144,156);
  for(int s:new int[]{1,-1}){c.save();c.scale(s,1,144,140);c.rotate(-nod*.72f,202,100);ears();c.restore();}
  grad(144,140,107,85,fur,shadow);
  grad(144,132,104,76,fur,id<2?0xffffb85c:0xffffe7ef);
  if(id==0)for(int i=-1;i<2;i++)oval(mark,144+i*21,69,7,i==0?20:14);
  if(id==1)for(int x:new int[]{104,184})oval(MILK,x,107,12,8);
  oval(id==2?-1:MILK,144,176,id==1?86:54,36);
  for(int s:new int[]{1,-1}){
   c.save();c.scale(s,1,144,140);
   if(id==0){
    for(int i=-1;i<=1;i++)line(BROWN,3,224,168+i*9,235,168+i*11,255,168+i*15);
    oval(mark,236,127,11,6);oval(mark,229,112,12,5);
   }
   eye();oval(BLUSH,205,172,14,8);
   line(BROWN,5,144,169,154,185,165,170);c.restore();
  }
  if(pose==FUN||pose==YUM||pose==WAKE)oval(0xffed6b7b,144,181,10,10);
  oval(id==2?0xffd55079:BROWN,144,161,id==1?13:9,7);
  if(gear==2){
   Path q=new Path();q.moveTo(117,62);q.lineTo(104,25);q.lineTo(130,39);q.lineTo(144,14);
   q.lineTo(158,39);q.lineTo(184,25);q.lineTo(171,62);q.close();
   color(0xffffbd36);c.drawPath(q,p);oval(0xfff9587b,144,47,7,7);line(MILK,4,120,57,144,54,168,57);
  }
  c.restore();
  if(gear>0){
   line(0xff0c817b,19,83,207,141,239,207,207);line(0xff52f8cc,12,83,204,140,233,207,204);
   grad(144,228,13,14,0xffffea77,0xffff9021);
  }
  for(int s:new int[]{-1,1}){
   c.save();c.scale(s,1,144,144);
   grad(196+s*step*17,243-Math.max(0,s*step)*23,29,20,MILK,id==3?BLACK:shadow);
   boolean raised=s>0&&(pose==FUN||pose==WAKE||pose==LOVE);
   if(raised){c.rotate(-action*26,210,234);oval(id==3?BLACK:MILK,223,201,24,28);oval(BLUSH,223,205,12,10);
    for(int x:new int[]{212,224,236})oval(BLUSH,x,189,4,4);}
   c.restore();
  }
  c.restore();
  switch(pose){
   case LOVE:heart(45,68-32*action,.94f+.25f*action);heart(246,103-40*action,.73f+.24f*action);break;
   case SLEEP:case TIRED:
    for(int i=0;i<2;i++){color(-1);p.setTextSize(36+i*10);p.setTypeface(Typeface.DEFAULT_BOLD);c.drawText("z",217+24*i,83-36*i-action*22,p);}break;
   case FUN:
    c.save();c.translate(19*turn,-action*85);c.rotate(turn*44,70,222);
    grad(70,222,37,37,0xff98fffe,0xff2580ff);line(-1,8,47,195,88,220,81,256);c.restore();spark(39,82,12);break;
   case YUM:case HUNGRY:
    oval(0xffef6b42,144,247,53,27);
    if(pose==YUM)for(int i=0;i<5;i++)oval(i%2==0?0xffffcd63:0xffa25626,107+i*18,232-i%2*6,12,11);
    line(MILK,10,94,237,142,253,194,237);break;
   default:spark(36,89,9);spark(247,64,12);
  }
 }
}

