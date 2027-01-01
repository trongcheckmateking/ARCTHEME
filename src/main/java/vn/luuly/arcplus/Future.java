package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Surface.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

final class Future {
 static void matrix(Bitmap logo,GlassStyle g){
  int cells=40-Math.round(g.prism*.18f);
  Bitmap samples=Bitmap.createScaledBitmap(logo,cells,cells,true);
  logo.eraseColor(0);
  Paint p=new Paint(3);Canvas c=new Canvas(logo);
  float pitch=240f/cells;
  for(int y=0;y<cells;y++)for(int x=0;x<cells;x++){
   int pixel=samples.getPixel(x,y);if(Color.alpha(pixel)<70)continue;
   p.setColor(pixel|0xff000000);
   c.drawCircle((x+.5f)*pitch,(y+.5f)*pitch,pitch*.423f,p);
  }
  samples.recycle();
 }
 static void paint(Surface s){
  float t=s.fine,l=s.shine;
  switch(s.f){
   case ANIME:
    for(int j=0;j<53;j++){
     int a=s.save();s.c.rotate(s.rand(360),120,120);
     s.poly(alpha(j%4==0?K:W,t*s.rand(.89f)),63,0,64+s.rand(17),0,110,42+s.rand(31));
     s.restore(a);
    }
    for(int i=0;i<2;i++){
     int n=s.save();if(i==1)s.c.rotate(180,120,120);
     for(int j=0;j<11;j++)s.dot(0xe6fffdf0,16+j*9,210+3*j,11+s.rand(23));s.restore(n);
    }
    s.star(50,52,24,.21f,GOLD);s.star(193,175,17,.16f,0xffffee75);s.star(176,194,10,.18f,W);
    break;
   case Y2K:
    s.padded(1);int n=s.save();s.c.rotate(-33,120,120);
    for(int i=0;i<2;i++){
     s.color(W);s.p.setStyle(Paint.Style.STROKE);s.p.setStrokeWidth(3+4*t);
     s.p.setShader(new LinearGradient(0,0,212,12,new int[]{s.ink,W,s.ink,W,s.hi},null,Shader.TileMode.CLAMP));
     s.c.drawOval(-19,73,259,167,s.p);s.c.rotate(14,120,120);
    }
    s.restore(n);s.star(67,46,25,.2f,W);s.star(175,194,22,.16f,W);s.dot(0xfff9ff99,180,44,9);
    break;
   case DOTS:
    for(int i=0;i<19;i++)for(int j=0;j<19;j++)s.dot(alpha(s.ink,.17f*t),12+i*12,12+j*12,1.8f);
    s.dot(0xffff3a21,184,45,8);break;
   case HOLO:
    int[] rainbow={0xff75e5ff,0xff93edbb,0xfffffaac,0xffffbde4,0xff9c80f6,0xff73d0ff};
    s.wash(new LinearGradient(0,0,s.dx*105,s.dy*105,rainbow,null,Shader.TileMode.MIRROR),.74f*t);
    s.wash(new SweepGradient(63,5,new int[]{0x93ffffff,0x250d0934,0xaaffffff,0x250d0934,0xb5ffffff},null),.84f*l);
    s.grain(2200,1.6f,.37f);
    for(int k=0;k<21;k++)s.star(s.rand(238),s.rand(240),s.rand(8),.25f,alpha(W,l*.66f));
    break;
   case CARBON:
    int z=s.save();s.c.rotate(-31,120,120);
    for(int i=-6;i<22;i++)for(int j=-5;j<23;j++){
     float x=i*14,y=j*14;
     boolean up=(i+j)%2==0;
     s.box(alpha(up?K:W,(up?.68f:.12f)*t),x,y,x+14,y+14,1);
     for(int k=1;k<=4;k++){
      int col=alpha(up?W:K,.25f*t);
      if(up)s.line(col,1,x+3*k,y,x+3*k,y+13);else s.line(col,1,x,y+3*k,x+13,y+3*k);
     }
    }
    int stripe=s.v==0?0xfffe3b32:s.ink;
    s.box(stripe,183,-50,195,300,0);s.box(stripe,201,-50,204,300,0);
    s.restore(z);s.padded(.68f);break;
   case FILM:
    s.glow(alpha(0xffff7106,.92f*l),14,41,119);
    s.glow(alpha(0xffdb3c26,.67f*t),211,226,87);s.grain(6800,1.1f,.65f);
    for(int k=0;k<2;k++){
     int j=s.save();s.c.rotate(k*180,120,120);
     s.box(0xff16131b,0,0,240,37,0);
     for(int i=0;i<8;i++)s.box(0xfff7c48f,21+i*26,16,36+i*26,29,2);
     s.restore(j);
    }
    s.line(0xffffb76e,2,185,176,199,176);s.dot(0xffff6248,180,176,2);
    break;
   case SYNTH:
    s.wash(new LinearGradient(0,21,0,168,new int[]{0x24ffc126,0x37f500f8,0x07110424},null,Shader.TileMode.CLAMP),1);
    int t0=s.save();s.c.clipRect(0,0,240,134);s.dot(0xfff87e66,120,82,61);
    for(int j=0;j<6;j++)s.line(s.hi,2+j,-1,72+12*j,241,72+12*j);
    s.restore(t0);s.box(0xb00a032d,0,135,240,240,0);
    for(int j=-13;j<14;j++)s.line(alpha(s.ink,t*.9f),1.8f,120+10*j,135,120+49*j,240);
    for(int j=0;j<8;j++)s.line(alpha(s.ink,t*.9f),1.8f,0,135+j*j*2,240,135+j*j*2);
    s.glow(0xe50e0929,120,112,114);break;
   case CHIP:
    for(int i=0;i<4;i++){
     int q=s.save();s.c.rotate(i*90,120,120);
     for(int j=0;j<8;j++){
      float x=51+j*20,h=27+s.rand(16);int col=alpha(s.ink,.95f*t);
      s.line(col,2,x,0,x,h);s.line(col,2,x,h,x+10,h+10);s.dot(col,x+10,h+10,3.7f);
     }
     s.restore(q);
    }
    s.box(alpha(s.ink,.6f*t),38,38,202,202,29);
    s.box(mix(s.lo,K,.5f),42,42,198,198,25);s.glow(alpha(s.ink,.13f),115,98,130);break;
  }
  s.rim(3.4f,.982f);
 }
}
