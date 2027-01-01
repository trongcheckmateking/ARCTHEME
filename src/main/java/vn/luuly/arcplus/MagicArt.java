package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Facets, feathers and luminous illustrations. */
final class MagicArt extends Atelier {
 MagicArt(GlassStyle style,Canvas canvas){super(style,canvas);}
 @Override void under(){
  switch(f){
   case WYRM:
    for(int s:new int[]{-1,1}){
     int t=save();c.scale(s,1,120,120);
     Path horn=new Path();horn.moveTo(145,73);horn.cubicTo(177,63,181,42,181,7);
     horn.quadTo(215,47,177,94);horn.close();fill(horn,BRASS);stroke(horn,0xffa66033,3);
     curve(CREAM,5,164,70,183,58,185,39,185,20);
     poly(hi,162,95,231,56,221,98,235,92,202,151);
     poly(lo,180,104,221,72,209,110,223,103,200,140);
     restore(t);
    }break;
   case PHOENIX:
    for(int i=-2;i<=2;i++){
     int t=save();c.rotate(i*21,120,161);
     float len=(i==0?118:104)+fine*(i==0?39:25);
     Path fire=new Path();fire.moveTo(88,160);
     fire.cubicTo(75,112,151,89,109,161-len);
     fire.cubicTo(202,69,139,109,155,160);
     fire.close();fill(fire,i%2==0?hi:lo);stroke(fire,alpha(edge,.76f),3);restore(t);
    }
    break;
   case WING:
    for(int s:new int[]{-1,1}){
     int t=save();c.scale(s,1,120,120);
     int num=5+Math.round(fine*5);
     for(int i=num-1;i>=0;i--){
      float u=i/(num-1f),x=235-52*u*u,y=36+157*u;
      Path q=new Path();q.moveTo(153,104+63*u);q.quadTo(207+23*(1-u),104+147*u,x,y);
      q.quadTo(206-24*u,77+127*u,151,82+67*u);q.close();
      fill(q,mix(hi,CREAM,.85f-u*.59f));stroke(q,alpha(mix(lo,K,.24f),.67f),2.2f);
     }restore(t);
    }break;
   case FROST:
    for(int i=0;i<6;i++){
     int t=save();c.rotate(i*60,120,120);int count=1+Math.round(3*fine);
     line(edge,9,120,7,120,60);line(hi,4,119,7,119,60);
     for(int j=0;j<count;j++)for(int s:new int[]{-1,1}){
      int y=25+j*10;line(edge,6,120,y,120+s*(13+j*2),y-13);
     }ball(W,120,10,5);restore(t);
    }break;
   case PORTAL:
    for(int i=0;i<22;i++){
     float a=i*TAU/22;star(120+112*cos(a),120+112*sin(a),3+i%4,.32f,edge);
    }break;
  }
 }
 @Override void decorate(){
  switch(f){
   case WYRM:
    for(int i=0;i<3+fine*7;i++)for(int j=-1;j<8;j++){
     int x=30+26*j+i%2*13;
     arc(alpha(edge,.54f),2,x,66+17*i,16,17,24,132);
    }
    border(metal,3,.92f);quiet(83,.96f);break;
   case PRISM:{
    int n=6+Math.round(fine*14);int[] facets={hi,lo,edge,shade,W,TEAL};
    for(int i=0;i<n;i++){
     float a=i*TAU/n,b=(i+1)*TAU/n;
     float x=120+cos(a+.27f)*77,y=120+sin(a+.27f)*77;
     float x1=120+cos(a)*131,y1=120+sin(a)*131,x2=120+cos(b)*131,y2=120+sin(b)*131;
     poly(alpha(facets[i%6],.85f),x,y,x1,y1,x2,y2);
     poly(alpha(facets[(i+1)%6],.54f),x,y,x2,y2,120+cos(b+.27f)*77,120+sin(b+.27f)*77);
     line(alpha(W,.42f),1.5f,x,y,x1,y1);
    }
    glow(alpha(W,.57f),74,49,56);quiet(84,.8f);break;
   }
   case PHOENIX:
    for(int i=0;i<17;i++){
     float a=i*TAU/17;leaf(120+cos(a)*88,147+sin(a)*79,21+rand(21),12,a*57.3f-55,alpha(GOLD,.72f),0);
    }
    padded(.8f);quiet(80,.9f);break;
   case FROST:case WING:
    border(f==FROST?edge:BRASS,8,.92f);border(W,2,.83f);padded(.8f);break;
   case PORTAL:{
    int n=5+Math.round(fine*16);
    for(int i=0;i<n;i++){
     int t=save();c.rotate(i*360f/n,120,120);
     curve(alpha(edge,.24f),13,210,55,143,36,89,87,88,117);
     curve(i%2==0?hi:edge,3.5f,210,55,143,36,89,87,88,117);
     restore(t);
    }
    ring(alpha(edge,.63f),120,120,95,3);quiet(96,.92f);break;
   }
   case WIZARD:case SHROOM:
    padded(.78f);border(mix(edge,GOLD,.47f),3,.93f);break;
  }
 }
 @Override void over(){
  switch(f){
   case WYRM:
    ball(GOLD,120,73,18);ball(0xffd91e42,120,73,12);
    for(int s:new int[]{-1,1}){
     int t=save();c.scale(s,1,120,120);
     poly(metal,139,99,199,72,174,104,157,106);line(K,6,149,98,181,88);
     dot(0xffffba43,161,96,6);dot(K,161,96,3);
     curve(GOLD,4,189,176,233,207,244,121,217,149);
     restore(t);
    }break;
   case PHOENIX:
    for(int s:new int[]{-1,1}){
     int t=save();c.scale(s,1,120,120);
     Path q=new Path();q.moveTo(127,226);q.cubicTo(197,205,209,174,226,126);
     q.cubicTo(240,196,174,238,127,226);fill(q,GOLD);restore(t);
    }break;
   case WING:
    oval(alpha(GOLD,.34f),120,41,55,15);
    arc(GOLD,9,120,41,49,11,0,360);arc(CREAM,3,120,39,50,11,0,360);
    star(160,33,15,.23f,W);break;
   case PORTAL:case PRISM:case FROST:
    star(68,55,14,.22f,W);star(180,182,10,.26f,edge);break;
   case WIZARD:{
    Path q=new Path();q.moveTo(43,92);q.cubicTo(91,36,92,-21,201,23);
    q.quadTo(145,26,181,95);q.close();
    fill(q,mix(lo,0xff7330ac,.58f));stroke(q,metal,3);
    for(int i=0;i<4+fine*17;i++)star(89+rand(66),29+rand(43),2+rand(5),.26f,GOLD);
    oval(shade,120,94,111,16);oval(mix(hi,0xff9769ed,.57f),120,89,110,13);
    line(0xff934046,12,70,79,174,79);box(GOLD,105,65,141,93,5);box(0xff632c60,113,71,133,87,2);
    star(198,22,15,.35f,GOLD);break;
   }
   case SHROOM:{
    oval(shade,120,99,109,24);oval(0xffffd187,120,96,104,19);
    for(int i=-6;i<=6;i++)line(0xffc7744b,3,120+i*13,88,120+i*16,105-i*i*.2f);
    Path q=new Path();q.moveTo(12,95);q.cubicTo(27,-17,213,-17,228,95);
    q.quadTo(120,111,12,95);q.close();
    fill(q,mix(hi,lo,.32f));stroke(q,mix(lo,K,.29f),4);
    int t=save();c.clipPath(q);
    for(int i=0;i<3+fine*13;i++){
     float x=46+i%6*32,y=78-i/6*28;
     dot(alpha(CREAM,.93f),x+jitter(4),y+rand(4),7+rand(6));
    }
    arc(alpha(W,.7f),4,120,88,86,64,198,48);restore(t);
    star(189,143,13,.25f,BRASS);star(41,185,9,.24f,GOLD);break;
   }
  }
 }
}
