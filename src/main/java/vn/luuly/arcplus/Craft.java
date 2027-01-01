package vn.luuly.arcplus;

import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Surface.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** All surface coordinates are in icon space. Noise is seeded per variant in Surface. */
final class Craft {
 static void paint(Surface s){
  switch(s.f){
   case LANTERN:lantern(s);break;
   case BAMBOO:bamboo(s);break;
   case NACRE:nacre(s);break;
   case VINYL:record(s);break;
   default:throw new IllegalArgumentException("Unknown material");
  }
 }
 private static void lantern(Surface s){
  int ribs=3+Math.round(6*s.fine);
  s.glow(alpha(mix(s.hi,0xffffdf7b,.58f),.82f*s.shine),106,100,120);
  for(int n=-ribs;n<=ribs;n++){
   float t=n/(float)ribs,ex=120+t*42,tx=120+t*136;
   Path path=new Path();path.moveTo(ex,3);
   path.cubicTo(tx,43,tx,197,ex,237);
   s.stroke(path,alpha(s.lo,.28f),7);
   s.stroke(path,alpha(0x591116,.37f),2.6f);
   path.offset(2,0);
   s.stroke(path,alpha(0xffec99,.49f*s.shine),1.5f);
  }
  s.padded(1);s.grain(1800,1,.14f);
  s.glow(alpha(s.hi,.45f*s.shine),106,118,86);
  for(int end=0;end<2;end++){
   int st=s.save();if(end==1)s.c.scale(1,-1,120,120);
   s.box(0xff3c1821,71,0,169,24,9);
   s.box(0xffffc36a,73,18,167,23,2);
   for(int j=0;j<8;j++)s.line(j%3==0?0xfffceaa3:0xffa87035,3,80+j*11,7,80+j*11,17);
   s.restore(st);
  }
  s.rim(4,.978f);
 }
 private static void bamboo(Surface s){
  int st=s.save();
  s.c.rotate(36+s.v*3,120,120);
  float pitch=30-14*s.fine;
  int num=(int)Math.ceil(171/pitch);
  for(int i=-num;i<=num;i++){
   for(int j=-num;j<=num;j++){
    float x=120+i*pitch,y=120+j*pitch;
    int frame=s.save();
    s.c.translate(x,y);
    if((i+j)%2!=0)s.c.rotate(90);
    float h=pitch*.5f;
    s.box(alpha(K,.35f*s.deep),-h,-h-1,h+1,h+1,1);
    int base=mix(s.hi,s.lo,.23f+s.rand(.38f));
    s.color(W);
    s.p.setShader(new LinearGradient(-h,0,h,0,
     new int[]{mix(base,K,.20f),mix(base,W,.25f*s.shine),base,mix(base,K,.16f)},new float[]{0,.28f,.58f,1},Shader.TileMode.CLAMP));
    s.c.drawRect(-h,-h+.75f,h,h-.75f,s.p);
    for(int n=0;n<3;n++){
     float y0=s.jitter(h*.8f);
     s.line(alpha(n==1?K:W,.15f),.9f,-h,y0,h,y0+.4f);
    }
    s.line(alpha(W,.52f*s.shine),1.3f,-h,-h+1.1f,h,-h+1.1f);
    s.restore(frame);
   }
  }
  s.restore(st);s.padded(.87f);
  s.stitch(.925f,alpha(K,.46f),alpha(mix(s.hi,W,.65f),.93f),2.5f,7);
  s.rim(4,.979f);
 }
 private static void nacre(Surface s){
  int[] pearl={0xff7affeb,0xffffc1ea,0xff74caff,0xfff4faaf,0xffb093ff,0xff50edd2};
  s.padded(1);
  float offset=(s.g.angle-135)*TAU/360;
  int count=18+Math.round(7*s.fine);
  for(int j=0;j<count;j++){
   float t=j*TAU/count+offset,dt=TAU/count;
   float r=84+s.rand(14),far=128+s.rand(28);
   int col=pearl[(s.v+j)%pearl.length];
   int shine=pearl[(s.v+j+2)%pearl.length];
   Path splotch=new Path();
   splotch.moveTo(120+r*cos(t),120+r*sin(t));
   splotch.lineTo(120+(r+9)*cos(t+dt*.72f),120+(r+9)*sin(t+dt*.72f));
   splotch.lineTo(120+far*cos(t+dt*1.04f),120+far*sin(t+dt*1.04f));
   splotch.lineTo(120+far*cos(t+dt*.14f),120+far*sin(t+dt*.14f));splotch.close();
   s.color(W);s.p.setShader(new LinearGradient(120+81*cos(t),120+81*sin(t),120+128*cos(t),120+128*sin(t),
     new int[]{col,mix(shine,W,.73f),shine,s.lo},null,Shader.TileMode.CLAMP));
   s.p.setAlpha(Math.min(255,Math.round((.23f+.76f*s.fine)*s.shine*255)));
   s.c.drawPath(splotch,s.p);
   s.stroke(splotch,alpha(GOLD,.56f),1.1f);
   if(j%3==0)s.dot(alpha(W,.87f),120+79*cos(t),120+79*sin(t),2);
  }
  s.glow(alpha(W,.26f*s.shine),120+70*s.dx,120+66*s.dy,79);
  s.ring(alpha(GOLD,.67f),120,120,75,1.6f);s.rim(3,.98f);
 }
 private static void record(Surface s){
  s.color(0xff0d0d12);s.c.drawPath(s.path,s.p);
  int st=s.save();s.c.rotate(s.g.angle-135,120,120);
  s.wash(new SweepGradient(120,120,new int[]{0xff0e0f17,0xff2d3045,0xffa6b2c6,0xff303342,0xff11121a,0xff1b1d23,0xffccd9ec,0xff444756,0xff13151c,0xff0e0f17},
    new float[]{0,.07f,.13f,.16f,.27f,.54f,.63f,.68f,.82f,1}),.83f*s.shine);
  s.restore(st);
  float gap=6-4*s.fine;
  for(float r=74;r<143;r+=gap){
   s.ring(alpha(K,.78f),120,120,r,1.4f);s.ring(alpha(W,.18f),120,120,r+1,.85f);
  }
  s.dot(0xff040509,120,120,74);
  s.color(W);s.p.setShader(Finish.gradient(s.g));s.c.drawCircle(120,120,70,s.p);
  s.ring(alpha(W,.46f*s.shine),120,120,66,1.2f);
  s.ring(alpha(W,.29f*s.shine),120,120,62,1.2f);s.rim(2.4f,.98f);
 }
}
