package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Surface.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

final class Landscape {
 static void stars(Surface s){
  for(int i=0;i<86;i++){
   float x=s.rand(240),y=s.rand(240);
   if(i%13==0)s.star(x,y,2+s.rand(6),.17f,alpha(W,.9f*s.shine));
   else s.dot(alpha(W,s.rand(.79f)),x,y,s.rand(1.9f));
  }
 }
 static void paint(Surface s){
  float t=s.fine;
  switch(s.f){
   case AURORA:
    stars(s);
    for(int j=0;j<151;j++){
     float x=j*1.7f,y=55+26*sin(x*.04)+35*sin(x*.023);
     int shade=mix(0xff31ffbd,0xffbd63ff,.48f+.44f*sin(x*.034));
     s.color(W);s.p.setStrokeWidth(2.9f);
     s.p.setShader(new LinearGradient(x,y,x+51,y+121,alpha(shade,.62f*t),shade&0xffffff,Shader.TileMode.CLAMP));
     s.c.drawLine(x,y,x+38,y+100+s.jitter(17),s.p);
    }
    for(int k=0;k<12;k++)s.poly(0xff0f1935,k*25-48,240,k*25,188+s.rand(33),k*25+43,242);break;
   case DUSK:
    s.glow(0xebffdb83,57,58,112);s.dot(0xfffff7ae,58,56,30);
    for(int i=0;i<5;i++){
     Path q=new Path();q.moveTo(0,241);
     for(int k=0;k<=10;k++)q.lineTo(k*24,116+23*i+s.jitter(12+19*t)+17*sin(i+k));
     q.lineTo(240,241);q.close();s.color(mix(s.lo,0xff121831,.09f+.207f*i));s.c.drawPath(q,s.p);
    }
    break;
   case SEA:
    for(int k=0;k<8;k++){
     Path h=new Path();h.moveTo(-20,15+k*28);h.cubicTo(70,100+k*26,122,-23+k*27,249,-14+k*32);
     h.lineTo(243,248);h.lineTo(-20,248);h.close();s.color(mix(s.hi,s.lo,k/7f));s.c.drawPath(h,s.p);s.stroke(h,alpha(W,t*.62f),2.4f);
    }
    for(int k=0;k<46;k++){
     float x=s.rand(235);s.dot(alpha(W,.83f*t),x,185+24*sin(x*.03)+s.jitter(15),s.rand(4));
    }break;
   case PINES:
    s.glow(alpha(W,.49f),71,78,120);
    for(int k=0;k<3;k++){
     int col=mix(s.lo,0xff071422,.36f*k);
     for(int j=0;j<5+10*t;j++){
      float x=s.rand(250),y=133+36*k+s.jitter(27),sz=17+s.rand(22);
      for(int a=0;a<4;a++)s.poly(col,x-sz*.63f-4*a,y+sz+14*a,x,y+13*a-sz*.51f,x+sz*.63f+4*a,y+sz+14*a);
     }
    }break;
   case MOON:
    stars(s);s.glow(alpha(GOLD,t*.45f),58,59,65);
    Path moon=new Path(),mask=new Path();moon.addCircle(60,58,30,Path.Direction.CW);mask.addCircle(74,46,28,Path.Direction.CW);
    moon.op(mask,Path.Op.DIFFERENCE);s.color(alpha(GOLD,.38f+.62f*t));s.c.drawPath(moon,s.p);
    s.star(182,186,16,.17f,GOLD);break;
   case SPACE:
    int save=s.save();s.c.rotate(-41,120,120);s.c.scale(1.63f,.79f,120,120);
    for(int j=0;j<1300;j++){
     float radius=s.rand(149),phi=(j%2)*3.14159f+radius*.024f;
     s.dot(alpha(j%3==0?0xff44f3ff:0xfffba8eb,t*s.rand(.82f)),120+radius*cos(phi)+s.jitter(18),120+radius*sin(phi)+s.jitter(18),s.rand(2.43f));
    }
    s.restore(save);stars(s);s.dot(0xffffb16d,61,51,14);s.curve(0xfffadde0,3,36,61,61,56,63,53,88,37);break;
   case BLOOM:
    for(int j=0;j<2;j++){
     int n=s.save();s.c.rotate(180*j,120,120);
     s.curve(0xc748233a,4,12,95,45,72,32,46,164,22);
     for(int k=0;k<3+t*7;k++){
      float x=s.rand(97)+36,y=108-x*.54f+s.jitter(17),a=3+s.rand(7);
      for(int b=0;b<5;b++){
       float angle=TAU*b/5;
       s.dot(b%2==0?0xffffb1c3:0xfff579a4,x+a*cos(angle),y+a*sin(angle),a*.76f);
      }s.dot(0xffffefbd,x,y,a*.5f);
     }s.restore(n);
    }break;
   case DRUM:Substance.paint(s);return;
  }
  s.rim(4,.984f);
 }
}
