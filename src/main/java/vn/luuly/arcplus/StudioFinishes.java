package vn.luuly.arcplus;

import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Surface.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Deterministic textures. The cached plate is shared by all marks in a style. */
final class StudioFinishes {
 static void paint(Surface s){
  switch(s.f){
   case FLUTE: ribs(s); break;
   case LOTUS: flower(s); break;
   case BROCADE: weave(s); break;
   case LATTE: coffee(s); break;
   case KINTSUGI: porcelain(s); break;
   case AMBER: resin(s); break;
   case KEYCAP: key(s); break;
   case METEOR: sky(s); break;
  }
 }
 private static void ribs(Surface s){
  s.glow(alpha(0x3cf9ff,.3f*s.shine),52,206,153);
  int save=s.save();s.c.rotate((s.v%3-1)*9,120,120);
  float gap=240f/(6+Math.round(11*s.fine));
  LinearGradient wave=new LinearGradient(0,0,gap,0,
   new int[]{alpha(K,.47f*s.deep),alpha(W,.52f*s.shine),alpha(W,.07f),alpha(K,.19f),alpha(K,.47f*s.deep)},
   new float[]{0,.14f,.45f,.9f,1},Shader.TileMode.REPEAT);
  s.wash(wave,.89f);
  for(float x=-50;x<290;x+=gap){
   float y=85+46*sin(x*.022f);
   s.line(alpha(W,.34f*s.shine),1.5f,x+gap*.18f,0,x+gap*.18f,y);
   s.line(alpha(s.hi,.65f),2,x+gap*.8f,y+28,x+gap*.8f,236);
  }
  s.restore(save);s.padded(.53f);s.rim(3.3f,.987f);
 }
 private static void flower(Surface s){
  int count=8+Math.round(s.fine*6);int save=s.save();
  s.c.rotate(s.v*11,120,120);
  for(int layer=0;layer<2;layer++){
   Path leaf=new Path();leaf.moveTo(120,4);leaf.cubicTo(74,41,94,76,120,103);
   leaf.cubicTo(146,76,166,41,120,4);leaf.close();
   for(int n=0;n<count;n++){
    s.c.rotate(360f/count,120,120);
    s.color(W);s.p.setShader(new LinearGradient(108,2,131,89,new int[]{alpha(mix(W,s.hi,.23f),.85f*s.shine),alpha(s.hi,.82f),alpha(s.lo,.72f)},null,Shader.TileMode.CLAMP));
    s.p.setShadowLayer(5,1.7f,2,alpha(K,.56f*s.deep));s.c.drawPath(leaf,s.p);s.p.clearShadowLayer();
    s.stroke(leaf,alpha(GOLD,.84f*s.shine*s.rim),1.4f);s.line(alpha(W,.43f*s.shine),1,120,9,120,42);
   }
   s.c.scale(.83f,.83f,120,120);s.c.rotate(180f/count,120,120);
  }
  s.restore(save);s.glow(alpha(s.lo,.91f),120,120,99);s.rim(2,.99f);
 }
 private static void weave(Surface s){
  int wool=s.g.pale()?0xff752c34:0xffffc17b,thread=s.g.pale()?0xff245b66:0xff88eee0;
  s.padded(.45f);float pitch=7-3.3f*s.fine;
  for(float n=0;n<246;n+=pitch){
   s.line(alpha(K,.22f*s.deep),2,n,0,n,240);s.line(alpha(W,.17f*s.shine),1,0,n,240,n);
  }
  int st=s.save();for(int e=0;e<4;e++){
   for(int j=0;j<5;j++){
    float x=40+40*j;int ink=(j%2==0?wool:thread);
    for(int i=-3;i<=3;i++)for(int k=-3;k<=3;k++){
     int d=Math.abs(i)+Math.abs(k);if(d==3||d==0){
      float X=x+i*5,Y=25+k*5;
      s.line(alpha(ink,.89f),4,X-1,Y+1,X+1,Y-1);
     }
    }
   }
   s.c.rotate(90,120,120);
  }
  s.restore(st);s.stitch(.93f,alpha(K,.48f*s.deep),alpha(wool,.92f*s.rim),2.7f,6);
 }
 private static void coffee(Surface s){
  int foam=mix(s.hi,0xfffff9ec,.86f);
  int save=s.save();s.c.rotate(s.v*25,120,120);
  for(int j=0;j<3;j++){
   Path a=new Path();float turns=TAU*(1+s.fine*.91f);
   for(int i=0;i<=134;i++){
    float prog=i/134f,angle=turns*prog+j*TAU/3,rad=110-56*prog+5*sin(angle*3);
    float x=120+rad*cos(angle),y=120+rad*sin(angle);
    if(i==0)a.moveTo(x,y);else a.lineTo(x,y);
   }
   s.stroke(a,alpha(s.lo,.6f*s.deep),13);s.stroke(a,alpha(foam,.8f*s.shine),7);
   s.c.rotate(5,120,120);s.stroke(a,alpha(foam,.43f),2.1f);
  }
  s.restore(save);
  for(int j=0;j<110;j++){
   float a=s.rand(TAU),r=89+s.rand(20);
   s.dot(alpha(foam,.7f),120+r*cos(a),120+r*sin(a),.55f+s.rand(1.85f));
  }
  s.glow(alpha(s.hi,.8f),120,120,99);s.padded(.68f);
  s.ring(alpha(foam,.85f*s.rim),120,120,109,6);s.rim(4,.98f);
 }
 private static void porcelain(Surface s){
  s.grain(3000,1.5f,.19f);s.padded(.56f);
  int st=s.save();int n=3+Math.round(4*s.fine);
  for(int j=0;j<n;j++){
   s.c.rotate(360f/n+s.jitter(10),120,120);
   float x=120+s.jitter(41),y=-7;Path p=new Path();p.moveTo(x,y);
   for(int k=0;k<6;k++){
    x+=s.jitter(19);y+=8+s.rand(9);p.lineTo(x,y);
    if(k==2){s.line(0xffdaaa55,2,x,y,x+17,y-3);s.line(0xffe9cb85,1.8f,x+17,y-3,x+26,y-12);}
   }
   s.stroke(p,alpha(0x46210a,.87f*s.deep),5.9f);
   s.stroke(p,0xffd89942,3.9f);s.stroke(p,alpha(0xffffef9f,.99f*s.shine),1.7f);
  }
  s.restore(st);s.glow(alpha(s.lo,.78f),120,120,79);
  s.rim(2.8f,.985f);
 }
 private static void resin(Surface s){
  s.padded(1);s.glow(alpha(W,.6f*s.shine),177,205,108);
  s.glow(alpha(s.lo,.53f),80,72,94);
  for(int j=0;j<16+58*s.fine;j++){
   float a=s.rand(TAU),r=71+s.rand(49),x=120+r*cos(a),y=120+r*sin(a),w=1+s.rand(6);
   if(j%3==0)s.poly(alpha(GOLD,.78f),x-w,y,x+.6f*w,y-1.6f*w,x+w,y,x,y+w);
   else{
    s.dot(alpha(s.lo,.6f),x,y,w);
    s.ring(alpha(W,.36f*s.shine),x,y,w,1.1f);
    s.dot(alpha(W,.8f*s.shine),x-.4f*w,y-.5f*w,.35f*w);
   }
  }
  s.curve(alpha(W,.69f*s.shine),5,26,67,35,22,52,19,110,17);s.rim(4,.974f);
 }
 private static void key(Surface s){
  float d=14+16*s.fine;
  s.wash(Finish.lighting(s.g,alpha(W,.31f*s.shine),alpha(K,.78f*s.deep)),1);
  int base=alpha(s.ink,.82f*s.shine);s.box(base,29,191,211,219,13);
  s.box(alpha(K,.67f*s.deep),d-3,d-3,243-d,229-d,29);
  s.color(W);s.p.setShader(Finish.gradient(s.g));s.c.drawRoundRect(d,d-6,240-d,220-d,25,25,s.p);
  s.line(alpha(W,.39f*s.shine),2,29+d,d-3,211-d,d-3);
  s.line(alpha(K,.38f*s.deep),1.7f,11,225,d+6,213-d);
  s.line(alpha(K,.38f*s.deep),1.7f,229,225,234-d,213-d);s.grain(3100,1.1f,.12f);s.rim(2,.99f);
 }
 private static void sky(Surface s){
  s.glow(alpha(s.hi,.74f),174,55,128);
  s.glow(alpha(0x4cbaff,.3f*s.shine),28,195,104);
  for(int j=0;j<100+195*s.fine;j++)
   s.dot(alpha(W,s.rand(.94f)*s.shine),s.rand(240),s.rand(240),.32f+s.rand(1.36f));
  for(int j=0;j<6;j++){
   float x=s.rand(200),y=j<3?23+s.rand(61):157+s.rand(65);
   int st=s.save();s.c.rotate(-30,x,y);s.color(W);
   s.p.setShader(new LinearGradient(x,y,x+89,y,alpha(W,.99f*s.shine),0x0032ccff,Shader.TileMode.CLAMP));
   s.c.drawOval(x,y-1.4f,x+100,y+1.4f,s.p);
   s.glow(alpha(W,.88f*s.shine),x,y,8);s.restore(st);
  }
  s.glow(alpha(s.lo,.62f),120,120,83);s.padded(.38f);s.rim(2.4f,.99f);
 }
}

