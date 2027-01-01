package vn.luuly.arcwidgets;

import android.graphics.*;
import android.content.Context;
import android.view.View;
import android.os.SystemClock;
import static vn.luuly.arcwidgets.MewOptions.*;

/** A small independent drawing surface, shared by the live view, chooser and RemoteViews snapshots. */
final class ArcGauge extends View {
 private final Art art=new Art();
 private int level,style,accent,intensity;
 private boolean charging,motion,active;
 ArcGauge(Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 void configure(MewOptions opt,int pct,boolean plug,boolean animate){
  style=opt.get(SKIN);accent=opt.low(pct)&&!plug?0xffff977d:opt.color();
  level=pct;charging=plug;motion=animate;intensity=opt.get(WAVE);invalidate();
 }
 void active(boolean b){active=b;if(b)invalidate();}
 @Override protected void onDraw(Canvas c){
  boolean run=active&&motion&&intensity>0&&isShown();
  art.draw(c,getWidth(),getHeight(),style,level,charging,accent,run?SystemClock.uptimeMillis()*.001:0,intensity);
  if(run)postInvalidateDelayed(charging?50:76);
 }
 static Bitmap picture(int skin,int pct,boolean plug,int tint,int px){
  Bitmap b=Bitmap.createBitmap(px,px,Bitmap.Config.ARGB_8888);
  new Art().draw(new Canvas(b),px,px,skin,pct,plug,tint,1.17,54);
  return b;
 }
 static final class Art{
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  final Path path=new Path(),q=new Path();
  final RectF box=new RectF();
  private int lastColor;
  private LinearGradient gloss;
  private static final int INK=0xff101c30,MILK=0xfff2ffff;
  private static float sin(double n){return (float)Math.sin(n);}
  private static float cos(double n){return (float)Math.cos(n);}
  private void fill(int col){p.setShader(null);p.setStyle(Paint.Style.FILL);p.setColor(col);}
  private void line(int col,float w){fill(col);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(w);}
  private void shine(){fill(-1);p.setShader(gloss);}
  private void spot(Canvas c,float x,float y,float r,int col){fill(col);c.drawCircle(x,y,r,p);}
  private void gem(Canvas c,float ax,float ay,float bx,float by,float cx,float cy,int color){
   q.reset();q.moveTo(ax,ay);q.lineTo(bx,by);q.lineTo(cx,cy);q.close();fill(color);c.drawPath(q,p);
  }
  private void fillTo(Canvas c,float v,float wave,double time){
   if(v<=0)return;
   float y=100*(1-v);
   q.reset();q.moveTo(0,105);
   for(int x=0;x<=100;x+=4)q.lineTo(x,v==1?-1:y+6*wave*sin(x*.075+time));
   q.lineTo(100,105);q.close();shine();c.drawPath(q,p);
   if(v<1){line(0xaaffffff,2);c.drawPath(q,p);}
  }
  void draw(Canvas c,int w,int h,int skin,int pct,boolean plug,int color,double sec,int power){
   if(lastColor!=color||gloss==null){
    lastColor=color;gloss=new LinearGradient(15,12,76,97,MILK,color,Shader.TileMode.CLAMP);
   }
   float v=Math.min(100,Math.max(0,pct))*.01f,a=power*.01f;
   double t=sec*(.65+a*1.6)*(plug?1.5:1);
   int ghost=0x44000000|(color&0xffffff);
   c.save();c.translate(Math.max(0,w-h)/2f,Math.max(0,h-w)/2f);float z=Math.min(w,h)*.01f;c.scale(z,z);
   path.reset();
   switch(skin){
    case 0:case 2:
     boolean tank=skin==2;
     if(!tank){path.moveTo(50,6);path.cubicTo(39,22,14,44,14,62);path.cubicTo(14,109,86,109,86,62);path.cubicTo(86,44,61,22,50,6);}
     else path.addCircle(50,50,42,Path.Direction.CW);
     fill(ghost);c.drawPath(path,p);c.save();c.clipPath(path);
     fillTo(c,v,a,t*2.45);
     if(tank){
      c.save();c.translate(50+16*sin(t),52+8*cos(t*2));c.scale(cos(t)<0?-1:1,1);
      gem(c,-9,0,-24,-11,-24,11,0xffff9162);
      fill(0xffffaa58);c.drawOval(-15,-10,16,10,p);spot(c,9,-2,2.8f,INK);
      line(MILK,4);c.drawLine(-5,-7,-5,7,p);c.restore();
     }
     for(int j=0;j<3;j++)spot(c,42+14*j+5*sin(2*t+j),90-(float)((t*18+j*17)%53),2+j,0x97ffffff);
     c.restore();line(color,4);c.drawPath(path,p);line(0xdeffffff,4);
     if(tank)c.drawArc(17,17,83,83,207,38,false,p);else c.drawLine(28,55,37,41,p);
     break;
    case 1:
     box.set(13,13,87,87);line(ghost,14);c.drawArc(box,93,330,false,p);
     if(v>0){line(color,14);c.drawArc(box,93,330*v,false,p);}
     for(int i=1;i<=9&&i<10*v;i++){line(0x80ffffff,11);c.drawArc(box,93+i*33,2,false,p);}
     float deg=(float)Math.toRadians(93+330*v);
     spot(c,50+37*cos(deg),50+37*sin(deg),6+sin(t*3)*1.4f*a,MILK);
     gem(c,31,50,32,31,46,41,color);gem(c,69,50,68,31,54,41,color);
     fill(color);c.drawOval(31,39,69,67,p);spot(c,42,51,2.6f,INK);spot(c,58,51,2.6f,INK);
     break;
    case 3:
     fill(color);c.drawRect(89,41,97,59,p);line(color,5);c.drawRect(6,28,87,72,p);
     for(int j=0;j<5;j++){
      float x=12+15*j;fill(ghost);c.drawRect(x,35,x+11,65,p);
      float u=Math.max(0,Math.min(1,5*v-j));if(u>0){fill(color);c.drawRect(x,65-30*u,x+11,65,p);}
     }
     if(plug){fill(MILK);float x=12+15*(int)(t*2%5);c.drawRect(x,36,x+10,43,p);}
     break;
    case 4:
     c.rotate(sin(t)*5*a,50,50);path.moveTo(50,5);path.lineTo(85,30);path.lineTo(76,73);path.lineTo(50,95);path.lineTo(24,73);path.lineTo(15,30);path.close();
     fill(ghost);c.drawPath(path,p);c.save();c.clipPath(path);fillTo(c,v,0,t);c.restore();
     gem(c,15,30,50,5,38,54,0x84ffffff);gem(c,85,30,38,54,50,95,0x66063395);
     gem(c,50,5,38,54,85,30,0x55ffffff);line(color,4);c.drawPath(path,p);
     spot(c,38,53,3+2*sin(t*3)*a,MILK);break;
    case 5:
     float beat=.93f+a*.085f*(float)Math.pow(Math.max(0,cos(t*4)),4);
     c.scale(beat,beat,50,52);path.moveTo(50,91);path.cubicTo(-42,31,35,-10,50,32);
     path.cubicTo(65,-10,142,31,50,91);path.close();
     fill(ghost);c.drawPath(path,p);c.save();c.clipPath(path);fillTo(c,v,a*.5f,t*3);c.restore();
     line(color,4);c.drawPath(path,p);line(v>.48?INK:MILK,4);
     q.reset();q.moveTo(20,52);q.lineTo(35,52);q.lineTo(44,39);q.lineTo(53,64);q.lineTo(60,52);q.lineTo(79,52);c.drawPath(q,p);break;
    case 6:
     line(ghost,5);c.drawCircle(50,50,42,p);line(color,5);c.drawArc(8,8,92,92,-90,360*v,false,p);
     shine();c.drawCircle(50,50,24,p);c.rotate(-28,50,50);
     line(0xccdcd6ff,4);c.drawOval(10,39,90,61,p);
     spot(c,50+40*cos(t),50+11*sin(t),6,0xffffc685);spot(c,63,17,3,-1);break;
    case 8:{
     // Four toes and a common fill line through the pad.
     path.moveTo(50,39);path.cubicTo(32,39,7,72,21,85);
     path.cubicTo(32,96,40,86,50,86);path.cubicTo(60,86,68,96,79,85);
     path.cubicTo(93,72,68,39,50,39);path.close();
     for(int j=0;j<4;j++){
      float x=16+j*22,y=(j==0||j==3?36:21)+3*sin(4*t-j)*a;
      box.set(x-8,y-12,x+8,y+12);path.addOval(box,Path.Direction.CCW);
     }
     fill(ghost);c.drawPath(path,p);c.save();c.clipPath(path);
     fillTo(c,v,a*.48f,t*2);c.restore();line(color,3);c.drawPath(path,p);
     spot(c,38,63,3,INK);spot(c,62,63,3,INK);line(INK,3);c.drawArc(44,64,56,73,8,164,false,p);break;
    }
    case 9:{
     line(MILK,6);c.drawLine(57,44,70,6,p);
     path.moveTo(18,24);path.lineTo(82,24);path.lineTo(72,92);path.lineTo(28,92);path.close();
     fill(ghost);c.drawPath(path,p);c.save();c.clipPath(path);
     c.translate(0,24);c.scale(1,.68f);fillTo(c,v,a*1.3f,t*3);
     for(int j=0;j<5;j++){
      float x=35+7.5f*j,y=84-(j%2)*14-5*sin(t*3+j)*a;
      spot(c,x,y,5,INK);spot(c,x-1,y-1,1.6f,MILK);
     }
     c.restore();line(color,4);c.drawPath(path,p);line(MILK,7);c.drawLine(14,23,86,23,p);break;
    }
    case 10:{
     float open=18+v*16+a*3*sin(t*2);
     for(int i=-2;i<=2;i++){
      c.save();c.rotate(i*open,50,77);
      path.reset();path.moveTo(50,83);path.cubicTo(20,63,44,28,50,11+Math.abs(i)*8);
      path.cubicTo(56,28,80,63,50,83);path.close();
      fill(ghost);c.drawPath(path,p);c.save();c.clipPath(path);
      c.translate(0,11+Math.abs(i)*8);c.scale(1,(72-Math.abs(i)*8)/100f);
      fillTo(c,v,.18f*a,t*2);c.restore();line(color,2.8f);c.drawPath(path,p);c.restore();
     }
     line(MILK,3);c.drawLine(28,92,72,92,p);spot(c,50,78,5,0xffffcb68);break;
    }
    case 11:{
     line(ghost,6);c.drawCircle(50,50,43,p);
     if(v>0){line(color,6);c.drawArc(7,7,93,93,-90,360*v,false,p);}
     path.moveTo(63,24);path.cubicTo(24,8,8,72,49,79);path.cubicTo(65,81,76,71,79,58);
     path.cubicTo(49,68,38,38,63,24);path.close();shine();c.drawPath(path,p);
     float sz=5+3*a*sin(t*3);fill(MILK);c.drawOval(63-sz,36-sz*.25f,63+sz,36+sz*.25f,p);
     c.drawOval(63-sz*.25f,36-sz,63+sz*.25f,36+sz,p);
     spot(c,74,47,2+a*cos(t*3),MILK);break;
    }
    default:
     fill(color);c.drawRoundRect(40,9,60,22,4,4,p);box.set(22,19,78,88);
     line(color,5);c.drawRoundRect(box,11,11,p);shine();c.drawRoundRect(28,82-v*57,72,82,5,5,p);
     for(int i=-1;i<=1;i+=2){
      float y=60+3*sin(t*2)*a;spot(c,50+30*i,y,13,0xffffdba7);spot(c,50+30*i,y+2,5,0xffff9192);
     }
     break;
   }
   if(plug&&skin!=3){
    spot(c,78,74,16,INK);q.reset();q.moveTo(81,60);q.lineTo(68,76);q.lineTo(77,76);q.lineTo(74,88);q.lineTo(88,70);q.lineTo(80,70);q.close();fill(0xffffdc76);c.drawPath(q,p);
   }
   c.restore();
  }
 }
}
