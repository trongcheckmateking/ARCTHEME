package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Baking, fruit, and candy. Details stay towards the edge for legibility. */
final class BakeryArt extends Atelier {
 private static final int BROWN=0xff7a361c,BUTTER=0xffffc15a;
 BakeryArt(GlassStyle s,Canvas cv){super(s,cv);}
 @Override void under(){
  if(f==BOBA){
   line(0xff633443,23,142,68,169,13);line(0xfff68c93,18,142,68,169,13);
   for(int i=0;i<3;i++)line(W,5,156+i*6,23+i*13,179-i*6,22+i*13);
  }else if(f==POPICE){
   box(BROWN,100,164,140,235,20);box(0xffebaf6c,102,164,138,231,18);
   line(0xffffdea4,5,111,180,111,221);line(BROWN,2,129,171,129,209);
  }else if(f==FLAN){
   oval(0xff627287,120,209,112,26);oval(0xffedf7ff,120,202,112,26);
   oval(0xffaf5725,120,203,94,16);
  }
 }
 @Override void decorate(){
  switch(f){
   case BOBA: tea();break;
   case WAFFLE: waffle();break;
   case POPICE: iceCream();break;
   case COOKIE: cookie();break;
   case MELON: melon();break;
   case FLAN: pudding();break;
   case BERRY: berry();break;
   case TOAST: toast();break;
  }
 }
 private void tea(){
  for(int i=0;i<6;i++){
   int st=save();float x=49+rand(142),y=70+rand(35);
   c.rotate(jitter(25),x,y);box(alpha(W,.42f),x-12,y-12,x+12,y+12,5);restore(st);
  }
  for(int i=0;i<4+9*fine;i++){
   float x=74+i%5*23+(i/5%2)*10,y=215-i/5*21;
   ball(i%3==0?0xff703c36:0xff352335,x,y,11);
  }
  line(alpha(W,.72f),6,50,75,67,189);line(alpha(W,.3f),3,184,78,165,203);
  quiet(70,.72f);
 }
 private void waffle(){
  border(BROWN,18,.94f);border(BUTTER,8,.88f);
  int n=3+Math.round(5*fine);float w=186f/n;
  for(int i=0;i<n;i++)for(int j=0;j<n;j++){
   float x=27+w*i,y=27+w*j;
   box(alpha(W,.48f),x,y+3,x+w-5,y+w-2,7);
   box(mix(lo,BROWN,.54f),x,y,x+w-5,y+w-5,7);
   box(alpha(hi,.44f),x+2,y+3,x+w-7,y+w-6,5);
  }
  quiet(112,.93f);grain(880,1.2f,.14f);
 }
 private void iceCream(){
  padded(.88f);
  for(int s:new int[]{-1,1}){int x=120+s*57;
   line(alpha(K,.15f),14,x,36,x,162);line(alpha(W,.32f),5,x-4,39,x-4,167);
  }
  int col=lightMark?0xffffc78a:0xff7f3440;
  box(col,15,-1,225,43,19);
  for(int i=0;i<6;i++){
   int x=55+i*26;
   line(col,27,x,28,x,38+rand(i%5==0?36:17));
  }
  int[] cand={0xff65fff1,0xffff6686,0xffffca42,0xffeee4ff};
  for(int i=0;i<3+fine*24;i++){
   float x=51+rand(134),y=12+rand(31);line(cand[i%4],4.8f,x,y,x+jitter(9),y+6);
  }
  quiet(77,.55f);
 }
 private void cookie(){
  padded(.95f);grain(3100,1.8f,.31f);
  for(int i=0;i<12+fine*28;i++){
   float a=i*2.4f,t=74+rand(27),x=120+t*cos(a),y=120+t*sin(a);
   float w=4+rand(6);int col=i%5==0?CREAM:0xff572b26;
   oval(alpha(K,.32f),x,y+2,w+2,w);round(x,y,w,mix(col,W,.16f),mix(col,K,.51f));
  }
  quiet(87,.88f);
 }
 private void melon(){
  border(0xff126346,23,.897f);border(0xff9ddb57,11,.81f);border(CREAM,7,.733f);
  int count=8+Math.round(13*fine);
  for(int i=0;i<count;i++){
   int st=save();c.rotate(360f*i/count,120,120);
   leaf(120,54,15,10,0,0xff461e2f,0);
   line(0xff89cb57,4,119,10,117,18);restore(st);
  }
  grain(1480,1.25f,.24f);quiet(71,.66f);
 }
 private void pudding(){
  for(int i=-3;i<=3;i++)line(alpha(W,.19f),11,120+i*16,42,120+i*27,210);
  for(int i=0;i<7;i++){
   float x=64+i*19;line(BROWN,16,x,49,x,48+fine*(17+rand(31)));
  }
  line(alpha(W,.56f),5,68,97,42,186);
  quiet(87,.72f);
 }
 private void berry(){
  padded(.64f);
  for(int i=0;i<10+fine*36;i++){
   float a=i*2.4f,t=79+rand(25);
   float y=125+t*sin(a),x=120+cos(a)*t*(1.1f-(y-52)*.0027f);
   oval(alpha(K,.26f),x,y-1,4.2f,7.2f);oval(0xffffeda7,x,y,2.7f,5.2f);
  }
  quiet(86,.82f);
 }
 private void toast(){
  stroke(path,0xffad5827,32);stroke(path,0xff73301f,11);
  int col=mix(lo,BROWN,.5f);
  for(int i=0;i<10+fine*188;i++)dot(alpha(col,.26f),rand(240),rand(240),1+rand(2));
  grain(1700,1.7f,.35f);quiet(91,.83f);
 }
 @Override void over(){
  switch(f){
   case BOBA:
    box(0xff322338,24,42,216,67,11);box(0xffffead7,25,41,215,59,9);
    line(W,5,39,47,180,47);break;
   case WAFFLE:case TOAST:{
    int st=save();c.rotate(-14,162,52);
    box(BROWN,140,35,186,76,9);box(BUTTER,140,32,186,72,9);
    box(0xffffed97,140,27,186,64,9);line(CREAM,4,149,34,178,34);restore(st);break;
   }
   case FLAN:
    oval(BROWN,120,47,60,19);oval(0xffcc6535,120,43,59,17);
    arc(0xffffc184,4,120,41,44,11,190,86);
    ball(0xffe73b4b,139,28,18);curve(0xff49923c,5,138,20,141,12,142,7,156,5);break;
   case BERRY:
    for(int i=-2;i<=2;i++)leaf(120,34,52,24,i*52+180,0xff238450,0xffbdec61);
    leaf(120,44,41,15,18,0xff67aa36,0xffc6e567);break;
  }
 }
}
