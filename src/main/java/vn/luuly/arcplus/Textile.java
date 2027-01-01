package vn.luuly.arcplus;

import java.util.Random;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Surface.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Plush, brushed and stitched materials use shared thread batches, with an irregular, transparent nap. */
final class Textile {
 static void ears(Surface s){
  boolean cat=s.f==CAT, rabbit=!cat&&(s.v==1||s.v==3),panda=!cat&&s.v==2;
  for(int side:new int[]{-1,1}){
   int n=s.save();if(side>0)s.c.scale(-1,1,120,120);
   int fur=panda?0xff282539:mix(s.hi,s.lo,.45f);
   int inner=panda?0xff47405b:mix(fur,0xffff89a5,.49f);
   if(cat){
    Path q=new Path();q.moveTo(24,104);q.quadTo(13,15,31,10);q.quadTo(43,4,99,56);q.close();
    s.color(fur);s.c.drawPath(q,s.p);s.stroke(q,mix(fur,W,.36f),4);
    s.poly(inner,33,71,33,25,75,59);
   }else{
    float x=rabbit?66:52,y=rabbit?52:54;
    s.c.rotate(rabbit?-20:-33,x,y);
    float w=rabbit?26:40,h=rabbit?52:41;
    s.oval(panda?0xff8592ae:mix(fur,K,.34f),x,y+2,w+2,h+2);
    s.oval(fur,x,y,w,h);s.oval(mix(inner,K,.24f),x,y,w*.67f,h*.68f);
    s.oval(inner,x,y+4,w*.62f,h*.61f);
    for(int i=0;i<440;i++){
     float a=s.rand(TAU),z=.72f+s.rand(.3f);
     s.line(alpha(i%2==0?W:K,s.rand(.27f)),1.6f,x+cos(a)*w*z,y+sin(a)*h*z,x+cos(a+.09f)*(w*z+2),y+sin(a+.09f)*(h*z+3));
    }
   }
   s.restore(n);
  }
 }
 static void hair(Surface s,int count,float len,boolean halo){
  PathMeasure m=halo?new PathMeasure(s.path,true):null;
  float[] pos=new float[2],t=new float[2],segments=new float[4*(count/6)];
  for(int batch=0;batch<6;batch++){
   int color=batch==0||batch==3?K:batch==1?s.hi:W;
   for(int a=0;a<segments.length;a+=4){
    float x,y,ux,uy;
    if(halo){
     m.getPosTan(s.rand(m.getLength()),pos,t);
     float inset=s.rand(5);x=pos[0]-inset*t[1];y=pos[1]+inset*t[0];
     float turn=s.jitter(.85f);ux=t[1]+t[0]*turn;uy=-t[0]+t[1]*turn;
    }else{
     x=s.rand(240);y=s.rand(240);
     float angle=(float)Math.atan2(y-120,x-120)+.5f*sin(x*.076+y*.042)+s.jitter(.6f);
     ux=cos(angle);uy=sin(angle);
    }
    float l=len*(.25f+s.rand(.75f));
    segments[a]=x;segments[a+1]=y;segments[a+2]=x+ux*l;segments[a+3]=y+uy*l;
   }
   float density=halo?.63f:.09f+.13f*s.fine;
   s.color(alpha(halo?mix(mix(s.hi,s.lo,.4f),color,.29f):color,density*(batch%3==0?.6f:1)));
   s.p.setStrokeWidth(batch<3?2.1f:.99f);s.c.drawLines(segments,s.p);
  }
 }
 static void halo(Surface s){
  hair(s,2200,2+(s.f==COTTON?10:6)*s.fine,true);
  if(s.f==COTTON)return;
  for(int side:new int[]{-1,1}){
   float x=120+side*78;
   s.oval(0x7dff8494,x,159,11,7);
   if(s.f==CAT){
    for(int i=-1;i<=1;i++)s.line(alpha(s.ink,.86f),2.8f,x,151+i*6,x+side*21,151+i*12);
   }else{
    s.line(0xaafff9e7,2,x-5,160,x-2,157);s.line(0xaafff9e7,2,x+2,160,x+5,157);
   }
  }
 }
 static void thread(Canvas canvas,Bitmap mark,GlassStyle g){
  if(g.prism==0)return;
  Canvas c=new Canvas(mark);
  Paint p=new Paint(3);p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP));
  p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(1.05f);
  Random r=new Random(42764);
  float[] points=new float[3100];
  for(int pass=0;pass<2;pass++){
   for(int j=0;j<points.length;j+=4){
    float x=r.nextFloat()*222+9,y=r.nextFloat()*222+9;
    points[j]=x;points[j+1]=y;points[j+2]=x+2+r.nextFloat()*3;points[j+3]=y-3+r.nextFloat()*3;
   }
   p.setColor(alpha(pass==0?W:K,.0027f*g.prism));c.drawLines(points,p);
  }
  p.setXfermode(null);p.setAlpha(205);canvas.drawBitmap(mark,null,new Rect(0,0,240,240),p);
 }
 static void paint(Surface s){
  float t=s.fine;
  s.padded(.93f);
  switch(s.f){
   case COTTON:case BEAR:case CAT:
    if(s.f==COTTON){
     for(int i=0;i<38;i++){
      float a=TAU*i/38;
      s.glow(alpha(i%4==1?s.lo:W,.39f*t),120+cos(a)*s.rand(114),120+sin(a)*s.rand(107),29+s.rand(48));
     }
    }else if(s.f==CAT){
     for(int k=-1;k<2;k++)s.poly(alpha(s.ink,.5f*t),112+24*k,40,128+24*k,40,120+24*k,k==0?79:70);
     if(s.v==2){s.dot(0xafd27f36,37,90,47);s.dot(0xaa252339,200,65,47);}
    }
    hair(s,(int)(4600+6700*t),s.f==COTTON?7+t*10:4+t*6,false);
    if(s.f!=COTTON)s.stitch(.891f,0x77402727,alpha(W,.89f*s.shine),2.7f*s.rim,6);
    s.rim(3.2f,.98f);break;
   case KNIT:
    for(int col=0;col<14;col++)for(int row=-1;row<17;row++){
     float x=col*18+4,y=row*16;
     for(int k:new int[]{-1,1}){
      s.curve(alpha(K,.45f*t),8,x+k*8,y,x+k*8,y+8,x+k*3,y+11,x,y+16);
      s.curve(alpha(W,.7f*t),4,x+k*7,y,x+k*7,y+5,x+k*3,y+10,x-2,y+14);
     }
    }s.grain(2400,1.3f,.25f);s.rim(4,.98f);break;
   case VELVET:case SILK:
    int z=s.save();s.c.rotate(s.f==SILK?-30:29,120,120);
    for(int i=-80;i<320;i+=2){
     float k=sin(i*.059f+sin(i*.033)*1.04);
     float b=sin(i*.042);
     float v=s.f==VELVET?.32f:.58f;
     s.curve(alpha(k<0?K:W,v*k*k*t*(k>0?s.shine:1)),2.5f,i,-100,i+79+b*30,60,i-75,145,i+47,350);
    }s.restore(z);
    if(s.f==VELVET){hair(s,6100,3.8f,false);s.stitch(.909f,0x70031621,0xc6edc895,2*s.rim,5);}
    s.rim(7,.978f);break;
   case DENIM:
    for(int k=-245;k<250;k+=5){
     s.line(alpha(W,.52f*t),1.8f,k,0,k+240,240);s.line(alpha(K,.39f*t),2.4f,k+2,0,k+242,240);
    }
    s.grain(4300,1.5f,.38f);
    s.stitch(.91f,0xcc001328,0xffffbf66,s.rim*2.8f,7);s.rim(4,.977f);break;
   case FELT:
    hair(s,5500,4,false);
    s.stitch(.927f,0x77420e25,0xfffffaf4,(2+t*2)*s.rim,6);
    s.stitch(.83f,0x44050c10,alpha(s.ink,.47f),1.8f,3);break;
   case LEATHER:
    for(int k=0;k<1750;k++){
     float x=s.rand(240),y=s.rand(240),d=1+s.rand(3);
     s.oval(alpha(W,.21f*t),x,y+1,d,1.75f);s.oval(alpha(K,.26f*t),x,y,d,1.75f);
    }
    s.stitch(.86f,0xa4130811,0xffeeb77d,2.4f*s.rim,6);s.rim(10,.975f);break;
   case QUILT:
    for(int i=-4;i<8;i++)for(int j=-4;j<8;j++){
     float x=120+32*(i-j),y=120+32*(i+j);
     s.glow(alpha(W,.42f*t*s.shine),x-4,y-4,28);
     s.line(alpha(K,.53f*t),3,x,y-32,x+32,y);
     s.line(alpha(K,.53f*t),3,x,y-32,x-32,y);
     s.line(alpha(W,.63f*t),2,x,y-29,x-30,y+1);s.line(alpha(W,.63f*t),2,x,y-29,x+30,y+1);
     s.dot(0xff80523b,x,y-32,3);s.dot(GOLD,x,y-33,2);
    }s.rim(6,.984f);break;
  }
 }
}
