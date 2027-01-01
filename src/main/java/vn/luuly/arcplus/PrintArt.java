package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Surface.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;
final class PrintArt {
 static void paint(Surface s){
  float t=s.fine;
  switch(s.f){
   case MANGA:case POP:
    boolean pop=s.f==POP;
    for(int x=0;x<23;x++)for(int y=0;y<24;y++){
     s.dot(alpha(pop?0xffd21959:s.ink,.77f*t),x*11+5*(y%2),y*11,(.65f+(x+y)/20f)*(pop?2:1.45f));
    }
    if(pop){
     Path shape=new Path();
     for(int j=0;j<32;j++){
      float a=TAU*j/32,len=j%2==0?105+s.rand(22):66+s.rand(9);
      if(j==0)shape.moveTo(120+len,120);else shape.lineTo(120+len*cos(a),120+len*sin(a));
     }
     shape.close();s.color(mix(s.hi,W,.4f));s.c.drawPath(shape,s.p);s.stroke(shape,K,4);
    }else{
     for(int j=0;j<88;j++){
      int q=s.save();s.c.rotate(s.rand(360),120,120);
      s.poly(alpha(s.ink,.9f),91,-20,93+s.rand(12),-20,112,16+s.rand(59));s.restore(q);
     }
    }
    break;
   case BRUSH:
    s.dot(0xbadd443a,174,49,24);
    for(int j=0;j<4;j++){
     Path hill=new Path();hill.moveTo(0,241);
     for(int k=0;k<=240;k+=4){
      float y=147+j*21+23*sin(k*.033+j*4)+12*sin(k*.081+j*.93)+s.jitter(4);
      hill.lineTo(k,y);
     }
     hill.lineTo(245,241);hill.close();s.color(alpha(0xff123044,t*.25f));s.c.drawPath(hill,s.p);
    }
    s.box(0xffbb2b29,46,155,63,187,2);s.line(W,1,50,163,60,163);s.line(W,1,55,161,55,179);
    s.grain(2200,1.1f,.35f);break;
   case WATER:
    for(int i=0;i<8;i++){
     float x=s.rand(230),y=s.rand(230),a=23+s.rand(55);
     int col=new int[]{0xffff72ac,s.lo,0xffefb161,s.hi,0xff397fc1,W,0xff986aca,0xff2acebb}[i];
     for(int j=0;j<8;j++){
      Path spill=new Path();
      for(int k=0;k<34;k++){
       double angle=k*TAU/34.;float w=a*(.74f+s.rand(.3f));
       if(k==0)spill.moveTo(x+w,y);else spill.lineTo(x+cos(angle)*w,y+sin(angle)*w);
      }
      spill.close();s.color(alpha(col,t*.089f));s.c.drawPath(spill,s.p);
     }
     for(int k=0;k<17;k++)s.dot(alpha(col,.67f*t),x+s.jitter(89),y+s.jitter(80),s.rand(3.7f));
    }s.grain(3700,1.4f,.35f);break;
   case STAMP:
    Finish.stroke(s.c,s.path,s.p,null,0xfff5e7cb,38,1);
    Finish.stroke(s.c,s.path,s.p,null,0xfff8f3d1,3,.758f);
    s.ring(alpha(K,t*.81f),50,51,37,3);s.ring(alpha(K,t*.87f),50,51,30,1.7f);
    for(int i=0;i<3;i++)s.curve(alpha(K,t*.86f),2.6f,92,54-7*i,120,48-7*i,124,75-7*i,170,54-7*i);
    s.grain(1900,1.3f,.25f);break;
   case NOTE:
    for(int k=0;k<12;k++){
     s.line(alpha(0xff4785bd,t*.54f),1,0,19*k,240,19*k);
     s.line(alpha(0xff6899b9,t*.34f),1,19*k,0,19*k,240);
    }
    s.line(0x96f05067,2,43,0,43,240);
    for(int k=0;k<7;k++){
     float x=35+28*k;s.dot(K,x,29,6);s.line(0xff9da5b7,6,x,8,x,29);s.line(W,1.6f,x-2,9,x-2,27);
    }
    int z=s.save();s.c.rotate(-32,190,195);s.box(0xb3efaf66,145,190,239,208,1);s.restore(z);break;
   case FOLD:
    for(int k=0;k<6;k++){
     int n=s.save();s.c.rotate(60*k,120,120);
     s.poly(alpha(W,.52f*t),-1,0,120,121,126,-21);
     s.poly(alpha(K,.37f*t),46,-4,121,120,2,98);
     s.poly(alpha(W,.31f*t),23,22,123,120,22,63);
     s.line(alpha(W,.8f*t),1,121,119,45,-10);
     s.restore(n);
    }s.glow(alpha(s.lo,.41f),120,120,90);break;
   case SWEET:
    s.padded(1);
    for(int i=0;i<46*t+7;i++){
     float a=s.rand(TAU),radius=85+s.rand(24),x=120+radius*cos(a),y=120+radius*sin(a),angle=s.rand(TAU);
     int col=new int[]{0xffff4367,W,0xffffeb6c,0xff66eaff,0xff9573f2}[i%5];
     s.line(0x64880f20,5,x,y+2,x+11*cos(angle),y+2+11*sin(angle));s.line(col,5,x,y,x+11*cos(angle),y+11*sin(angle));
    }
    for(int j=0;j<2;j++){
     int w=s.save();s.c.rotate(j*180,120,120);s.dot(0xffff4d84,53,54,8);s.dot(0xffff4d84,66,54,8);
     s.poly(0xffff4d84,45,55,74,55,60,70);s.dot(W,51,51,2);s.restore(w);
    }break;
  }
  s.rim(4,.978f);
 }
}
