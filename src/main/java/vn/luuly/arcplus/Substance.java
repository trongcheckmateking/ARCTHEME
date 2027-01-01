package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Surface.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

final class Substance {
 static void bolt(Surface s,float x,float y){
  s.dot(0x9a020212,x+1,y+2,10);s.dot(0xffc9d4e0,x,y,8);
  s.dot(0xff66788e,x,y+1,6);s.line(0xff1c2231,3,x-4,y+4,x+4,y-4);
 }
 static void paint(Surface s){
  float t=s.fine,l=s.shine;
  int st=s.save();
  switch(s.f){
   case IRON:
    s.padded(1);s.grain(5800,1.55f,.48f);
    for(int i=0;i<85;i++){
     float x=s.rand(340)-50,y=s.rand(320)-40,d=s.rand(90);
     s.line(alpha(i%2==0?K:W,.24f*t),s.rand(1.6f)+.3f,x,y,x+d,y-d*.48f);
    }
    s.rim(14,.95f);s.rim(3,.854f);
    for(int a:new int[]{50,190})for(int b:new int[]{46,194})bolt(s,a,b);
    break;
   case STONE:
    s.padded(1.1f);
    for(int j=0;j<480;j++){
     float x=s.rand(240),y=s.rand(240),k=.9f+s.rand(3.4f);
     s.oval(alpha(W,.39f*t),x,y+.9f,k+1,k*.77f);
     s.oval(alpha(j%3==0?K:s.lo,.67f*t),x,y,k+1,k*.77f);
    }
    s.grain(5000,1.6f,.72f);
    for(int j=0;j<4;j++)s.curve(alpha(0xfffff6de,.49f*t),1+s.rand(3),-20,95+4*j,58,78+9*j,37,-2,260,25+10*j);
    s.rim(5,.984f);break;
   case CHROME:
    s.c.rotate(s.g.angle-148,120,120);
    s.wash(new LinearGradient(55,0,65,245,new int[]{s.lo,K,s.hi,W,s.lo,K,s.lo,s.hi,W,s.lo},
     new float[]{0,.063f,.23f,.34f,.48f,.497f,.61f,.79f,.9f,1},Shader.TileMode.MIRROR),.38f+.57f*t);
    s.wash(new LinearGradient(0,0,230,10,new int[]{0xaa0b182d,0xaaffffff,0x12ffffff,0x37000000,0xbaffffff,0xcc11222b},null,Shader.TileMode.CLAMP),.79f);
    s.restore(st);st=s.save();
    Finish.stroke(s.c,s.path,s.p,new SweepGradient(120,120,new int[]{W,K,W,s.hi,K,s.hi,W,K,W},null),W,13*s.rim,.937f);
    s.rim(3,.85f);s.glow(alpha(W,l),58,41,17);s.star(56,43,19,.135f,W);break;
   case BUBBLE:
    s.c.drawColor(0,PorterDuff.Mode.CLEAR);
    s.wash(new RadialGradient(116,116,117,new int[]{alpha(s.hi,.06f),alpha(s.hi,.11f),alpha(s.lo,.33f),alpha(s.hi,.73f),0x28faffff},
     new float[]{0,.58f,.83f,.95f,1},Shader.TileMode.CLAMP),1);
    SweepGradient film=new SweepGradient(120,120,new int[]{0xffa4e7ff,0xff9d89ff,0xffff88cc,0xffffeb72,0xff59ffdf,W,0xfff0b4ff,0xffa4e7ff},null);
    for(int i=6;i>=1;i--)Finish.stroke(s.c,s.path,s.p,film,alpha(W,t*(.27f-.034f*i)),i*6*s.rim,.96f);
    s.rim(3,.984f);s.rim(3,.895f);
    s.curve(alpha(W,.92f*l),9,39,76,55,45,77,34,105,30);
    s.dot(W,35,94,4);s.curve(alpha(W,.76f*l),4,166,204,193,187,202,165,207,150);break;
   case GEL:
    s.padded(1.4f);s.glow(alpha(s.hi,.8f),116,200,100);
    lacquer(s,t);s.rim(7,.95f);break;
   case COIN:case DRUM:
    s.padded(.85f);s.grain(1350,1.3f,.15f);
    s.ring(alpha(K,.76f),120,120,101,4);s.ring(alpha(W,.8f*l),120,119,99,2);
    boolean drum=s.f==DRUM;
    for(int i=0;i<(drum?28:64);i++){
     int n=s.save();s.c.rotate(360f*i/(drum?28:64),120,120);
     if(drum){
      s.poly(alpha(s.ink,.83f*t),109,23,131,23,120,37);
      s.dot(alpha(s.ink,t),120,16,2.2f);
      if(i%4==0){s.poly(alpha(s.ink,.79f*t),100,51,116,40,123,50,139,41,120,58);s.dot(s.ink,122,44,2);}
     }else{
      s.line(alpha(K,.79f*t),4,120,26,120,39);s.line(alpha(W,.82f*t),2,118,25,118,38);
     }s.restore(n);
    }
    s.ring(alpha(W,.69f),120,120,drum?80:76,3);s.ring(alpha(K,.57f),120,121,drum?77:73,2);s.rim(8,.96f);
    break;
   case MARBLE:case JADE:case LAVA:case ICE:
    if(s.f==JADE){
     for(int i=0;i<32;i++)s.glow(alpha(i%3==0?W:s.lo,t*.34f),s.rand(240),s.rand(240),s.rand(72)+27);
    }
    if(s.f==LAVA||s.f==ICE){
     for(int i=-1;i<6;i++)for(int j=0;j<5;j++){
      float x=52*i+15*sin(3*i+2*j),y=j*54+17*cos(i*5+j);
      s.poly(alpha((i+j)%2==0?W:K,s.rand(.3f)*t),x,y,x+s.rand(89),y+55,x-14,y+59);
     }
    }
    int col=s.f==LAVA?(s.v==0?0xffff5506:s.ink):s.f==MARBLE?0xffc7995d:W;
    for(int i=0;i<(s.f==LAVA?11:6);i++){
     float x=i*52-90,y=-8;
     Path q=new Path();q.moveTo(x,y);
     for(int j=1;j<=17;j++){
      x+=s.jitter(23)+6;y+=6+s.rand(18);q.lineTo(x,y);
      if(j%4==0){q.lineTo(x+29,y+s.jitter(42));q.moveTo(x,y);}
     }
     s.stroke(q,alpha(col,t*.18f),9+s.rand(8));
     s.stroke(q,alpha(col,t),.9f+s.rand(s.f==LAVA?5:2.1f));
     if(s.f==LAVA)s.stroke(q,alpha(0xffffefa2,t),1.5f);
    }
    s.padded(.81f);s.grain(1700,1.1f,s.f==LAVA?.43f:.24f);s.rim(8,.96f);
    if(s.f==JADE||s.f==ICE)lacquer(s,.45f);break;
   case WOOD:
    s.c.rotate(-21,120,120);
    for(int j=0;j<60;j++){
     float u=j*6-72;
     s.curve(alpha(j%3==0?W:K,.36f*t),1+s.rand(3),u,-62,u+33+18*sin(j*.3),40,u-30,123,u+4,293);
    }
    for(int j=0;j<7;j++){
     s.color(alpha(K,.41f*t));s.p.setStrokeWidth(1.6f);s.p.setStyle(Paint.Style.STROKE);
     s.c.drawOval(51-3*j,62-6*j,55+3*j,72+6*j,s.p);
    }
    s.restore(st);st=s.save();s.padded(.78f);s.rim(12,.945f);break;
   case LACQUER:case CHINA:
    boolean ceramic=s.f==CHINA;int paint=ceramic?s.ink:GOLD;
    for(int side=0;side<2;side++){
     int j=s.save();s.c.rotate(180*side,120,120);
     s.curve(alpha(paint,.92f*t),3.3f,10,131,31,40,47,55,164,14);
     for(int k=0;k<12;k++){
      int n=s.save();float x=24+10*k,y=55-3*k+29*(float)Math.exp(-.43f*k);
      s.c.rotate(k%2==0?-55:40,x,y);
      s.oval(alpha(paint,.98f*t),x,y,4,12);
      if(ceramic)s.oval(alpha(W,.7f),x,y,1.2f,8);
      s.restore(n);
     }s.restore(j);
    }
    if(ceramic){
     Finish.stroke(s.c,s.path,s.p,null,alpha(s.ink,.74f),5*s.rim,.922f);
     Finish.stroke(s.c,s.path,s.p,null,alpha(s.ink,.65f),2*s.rim,.84f);
    }else{
     for(int j=0;j<71;j++)s.dot(alpha(GOLD,t*s.rand(.94f)),s.rand(240),s.rand(240),s.rand(2.9f));
     lacquer(s,.34f);
    }
    s.rim(4,.977f);break;
  }
  s.restore(st);
 }
 static void lacquer(Surface s,float strength){
  s.oval(alpha(W,.46f*strength*s.shine),114,48,82,29);
  s.curve(alpha(W,.89f*strength*s.shine),8,43,60,58,30,79,30,115,30);
  s.curve(alpha(W,.75f*strength*s.shine),5,160,207,201,202,205,186,207,166);
  s.dot(alpha(W,.8f*s.shine),34,79,4);
 }
}
