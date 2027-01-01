package vn.luuly.arcwidgets;
import android.graphics.Rect;
import static vn.luuly.arcwidgets.MewOptions.*;

/** Physics is stepped by monotonic time. Inputs and outputs are absolute display pixels. */
final class MewMovement {
 float x,y,floor,vy,cycle,edge;
 int dir=1,phase;
 boolean falling;
 void home(Rect b,float left,float top,MewOptions o){
  x=left;y=o.get(PATH)==2?b.bottom:top;floor=y;
  dir=x>b.centerX()?-1:1;phase=0;falling=false;edge=cycle=vy=0;
 }
 void drop(){falling=true;vy=0;phase=0;cycle=0;}
 void step(Rect b,float density,float seconds,MewOptions o){
  float dt=Math.min(.08f,Math.max(0,seconds));
  if(falling){
   vy+=density*1160*dt;y+=dt*vy;
   if(y>=b.bottom){
    y=b.bottom;
    if(vy<density*95){falling=false;floor=y;vy=0;}
    else vy=-vy*.39f;
   }
   return;
  }
  float stride=dt*density*o.speed*o.tempo();
  if(stride<=0)return;
  if(o.get(PATH)==1&&phase!=0){
   edge+=stride*1.3f;
   float available=Math.max(0,floor-b.top);
   if(available<density*15)available=-Math.min(b.bottom-floor,88*density);
   float span=Math.min(Math.abs(available),density*104);
   float t=span>0?Math.min(1,edge/(2*span)):1;
   y=floor-Math.signum(available)*span*(float)Math.sin(Math.PI*t);
   if(t==1){phase=0;edge=0;y=floor;cycle=0;}
   return;
  }
  cycle+=dt*o.tempo();
  float beat=cycle%8;
  phase=o.on(PLAYFUL)&&beat>=6&&beat<6.65f?2:0;
  if(phase==2){y=floor;return;}
  x+=stride*dir;
  if(x>=b.right||x<=b.left){
   x=Math.max(b.left,Math.min(b.right,x));dir=x>=b.right?-1:1;
   if(o.get(PATH)==1){phase=1;edge=0;}
  }
  float jump=o.on(PLAYFUL)&&beat>2.5f&&beat<3.25f?(beat-2.5f)/.75f:0;
  float height=o.get(CHAR)==2?9:o.get(CHAR)==1?39:23;
  y=Math.max(b.top,floor-4*jump*(1-jump)*height*density);
 }
 /** Count deliberate direction changes, ignoring small touch jitter. */
 static final class Stroke {
  int reversals,dir;float last;
  void start(float value){last=value;dir=reversals=0;}
  void move(float px,float step){
   float dx=px-last;if(Math.abs(dx)<step)return;
   int next=dx>0?1:-1;if(dir!=0&&next!=dir)reversals++;
   last=px;dir=next;
  }
  boolean soothing(){return reversals>=2;}
 }
}
