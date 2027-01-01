package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Palette.mix;
import static vn.luuly.arcplus.Finish.alpha;

final class WorldArt extends Atelier {
 WorldArt(GlassStyle g,Canvas c){super(g,c);}
 @Override void decorate(){
  switch(f){
   case STAINED:glass();break;
   case DECO:deco();break;
   case GEAR:mechanism();break;
   case AERO:aero();break;
   case BAUHAUS:bauhaus();break;
   case MAKI:maki();break;
   case AZUL:ceramic();break;
   case WAVE:waves();break;
   case CARPET:weave();break;
   case CASSETTE:cassette();break;
   case FLEECE:wool();break;
   case SHELL:scallop();break;
   case TROPIC:jungle();break;
   case SATURN:planet();break;
   case DONUT:cake();break;
   case POCKET:console();break;
  }
 }
 @Override void under(){
  if(f==SATURN)orbit(false);
  if(f==FLEECE){
   int count=15+Math.round(fine*10);
   for(int j=0;j<count;j++){
    float a=j*TAU/count;
    round(120+cos(a)*85,124+sin(a)*82,23+rand(5),mix(hi,W,.57f),mix(lo,shade,.41f));
   }
  }
  if(f==CARPET)for(int j=0;j<27;j++){
   float x=27+j*7,y=rand(5);
   for(int k:new int[]{-1,1})line(j%2==0?CREAM:hi,3,x,120+k*91,x+jitter(2),120+k*(108+y));
  }
 }
 @Override void over(){
  if(f==SATURN)orbit(true);
  if(f==FLEECE){
   for(int sign:new int[]{-1,1}){
    int st=save();c.rotate(sign*30,120+sign*85,89);
    oval(shade,120+sign*85,89,28,15);oval(0xfff79594,120+sign*85,91,21,9);restore(st);
    dot(shade,120+sign*22,69,5);
   }
   oval(shade,120,75,7,5);
  }
  if(f==SHELL){ball(0xffffefd6,120,204,18);ring(metal,120,204,19,2);}
 }
 private void glass(){
  int lead=0xff102131;
  int[] colors={mix(hi,TEAL,.78f),0xffcf3053,0xff4087ce,0xffedab49,0xff874899,0xff008876};
  int n=8+2*Math.round(6*fine);
  for(int i=0;i<n;i++){
   int st=save();c.rotate(i*360f/n,120,120);
   float w=116*(float)Math.tan(Math.PI/n);
   Path q=new Path();q.moveTo(120,9);q.lineTo(120+w,39);q.lineTo(120,94);q.lineTo(120-w,39);q.close();
   int tone=mix(colors[(i+v)%6],hi,.19f);
   color(W);p.setShader(new LinearGradient(120-w,12,120+w,85,mix(tone,W,.48f),mix(tone,K,.6f),Shader.TileMode.CLAMP));
   c.drawPath(q,p);stroke(q,lead,4);
   poly(alpha(W,.2f),120,12,120+w-3,40,120,80);
   Path arch=new Path();arch.moveTo(120-w,39);arch.lineTo(120,9);arch.lineTo(120-w*1.25f,-22);arch.lineTo(120-w*1.9f,9);arch.close();
   fill(arch,colors[(i+3+v)%6]);stroke(arch,lead,4);ball(BRASS,120,17,4);
   restore(st);
  }
  dot(lead,120,120,71);round(120,120,66,hi,lo);
  ring(metal,120,120,64,2);grain(2200,2,.19f);
  border(lead,7,.965f);border(metal,2,.96f);
 }
 private void deco(){
  int gold=lightMark?0xfff1cc82:0xff725130;
  int n=3+(int)(fine*7);
  for(int j=0;j<4;j++){
   int st=save();c.rotate(j*90,120,120);
   for(int i=-n;i<=n;i++)line(gold,1.8f,120,69,120+i*72f/n,12);
   poly(base,72,12,120,57,168,12);line(gold,4,68,12,120,58);line(gold,4,172,12,120,58);
   poly(gold,105,11,135,11,120,39);
   for(int i=0;i<4;i++){
    int x=20+7*i,y=82-11*i;
    line(gold,2,x,x,y,x);line(gold,2,x,x,x,y);line(gold,2,x,y,x+22,y+22);
   }
   restore(st);
  }
  quiet(91,.96f);border(gold,2,.93f);border(gold,1,.88f);
 }
 private void gear(float x,float y,float radius,int count,int hue){
  int st=save();c.translate(x,y);c.rotate(rand(360));
  Path shape=new Path();
  for(int i=0;i<count*4;i++){
   float a=i*TAU/(4*count),rr=i%4<2?radius:radius*.78f;
   if(i==0)shape.moveTo(rr,0);else shape.lineTo(rr*cos(a),rr*sin(a));
  }
  shape.close();color(W);
  p.setShader(new LinearGradient(-radius*.5f,-radius,radius*.6f,radius,new int[]{mix(hue,K,.36f),mix(W,hue,.35f),hue,mix(hue,K,.53f),hue},null,Shader.TileMode.CLAMP));
  c.drawPath(shape,p);stroke(shape,shade,1.5f);
  ring(shade,0,0,radius*.54f,4);dot(0xff271d20,0,0,radius*.44f);
  for(int i=0;i<5;i++)line(hue,4,0,0,cos(i*TAU/5)*radius*.51f,sin(i*TAU/5)*radius*.51f);
  ball(hue,0,0,radius*.19f);restore(st);
 }
 private void mechanism(){
  dot(0xff261f26,120,120,111);
  for(int i=0;i<11;i++){
   float a=TAU*i/11;
   gear(120+91*cos(a),120+91*sin(a),i%3==1?33:26,8+(int)(8*fine)+i%3,i%2==0?0xffde9952:0xffacb0ab);
  }
  dot(0xff4b3530,120,120,71);round(120,120,63,hi,lo);ring(BRASS,120,120,65,3);
  for(int j=0;j<4;j++){
   float a=j*TAU/4,x=120+65*cos(a),y=120+65*sin(a);
   ball(0xffcf9159,x,y,6);line(K,1.5f,x-2,y+2,x+2,y-2);
  }
  border(BRASS,4,.97f);grain(700,1.4f,.2f);
 }
 private void aero(){
  glow(alpha(W,.65f),46,18,104);
  for(int i=0;i<3;i++){
   Path wave=new Path();wave.moveTo(-12,164+i*22);
   wave.cubicTo(72,109+i*28,142,237-i*8,250,94+i*23);wave.lineTo(250,250);wave.lineTo(-12,250);wave.close();
   fill(wave,i==0?0x9cdbfffb:i==1?0xff8ce524:0xff36a735);stroke(wave,0xaaffffff,2.5f);
  }
  for(int j=0;j<4+fine*15;j++){
   float x=rand(223),y=rand(206),rad=5+rand(12);
   ring(0x73e4ffff,x,y,rad,2);arc(W,2,x,y,rad*.76f,rad*.76f,210,64);dot(0xc0ffffff,x+rad*.42f,y+rad*.55f,rad*.13f);
  }
  quiet(102,.86f);
  Path gloss=new Path();gloss.moveTo(10,73);gloss.lineTo(16,12);gloss.lineTo(215,12);
  gloss.lineTo(229,63);gloss.cubicTo(152,52,90,127,10,73);
  color(W);p.setShader(new LinearGradient(0,8,0,96,alpha(W,.72f*shine),0x08ffffff,Shader.TileMode.CLAMP));c.drawPath(gloss,p);
  padded(.42f);border(0x8dffffff,2,.95f);
 }
 private void bauhaus(){
  int red=0xffec4837,yellow=0xffffbd25,blue=0xff1054b9;
  box(red,0,0,81,74,0);dot(yellow,85,12,61);box(blue,151,0,240,115,0);dot(0xff151525,215,115,53);
  box(yellow,0,115,74,239,0);dot(blue,28,153,42);poly(red,97,232,230,143,230,244);
  int n=4+Math.round(fine*5);
  for(int i=0;i<n;i++){line(CREAM,3,166+i*8,14,166+i*8,53);line(K,3,13+i*8,197,13+i*8,230);}
  round(120,120,78,hi,lo);arc(K,3,120,120,78,78,42,179);
 }
 private void maki(){
  dot(0xff102420,120,120,114);dot(CREAM,120,120,100);
  for(int j=0;j<74+fine*94;j++){
   float a=rand(TAU),r=78+rand(21),x=120+r*cos(a),y=120+r*sin(a);
   int st=save();c.rotate(rand(180),x,y);
   oval(0xffdfc992,x+.4f,y+1,4,8);oval(j%3==0?W:0xfffff4db,x,y,4,8);restore(st);
  }
  int[] fillings={0xfff18953,0xff78ab49,0xffffcf56,0xfff9836b};
  for(int j=0;j<4;j++)arc(fillings[j],16,120,120,69,69,j*90,79);
  dot(shade,120,120,62);round(120,120,59,hi,lo);ring(0x5cf1ffb8,120,120,108,2);grain(1600,1.7f,.19f);
 }
 private void ceramic(){
  int pigment=lightMark?mix(CREAM,W,.46f):mix(ink,K,.15f);
  for(int j=0;j<4;j++){
   int st=save();c.rotate(j*90,120,120);
   for(int i=0;i<7;i++)leaf(20,20,52+8*sin(i*2),14,86+i*16,alpha(pigment,.53f+fine*.4f),hi);
   arc(pigment,3,28,28,59,59,0,90);arc(pigment,2,28,28,64,64,0,90);
   for(int i=-2;i<=2;i++)leaf(120,53,31+6*cos(i),10,i*32,pigment,0);
   dot(pigment,120,52,6);restore(st);
  }
  border(pigment,3,.937f);border(pigment,1.5f,.9f);grain(1900,1.8f,.23f);quiet(78,.85f);
 }
 private void waves(){
  int n=3+Math.round(2*fine);
  dot(0xfff76042,153,65,40);
  for(int j=0;j<8;j++)for(int k=-1;k<5;k++){
   float x=k*67+(j%2)*33,y=100+j*(21+4*fine);
   dot(mix(mid,lo,Math.min(.92f,j*.14f)),x,y,34);
   for(int t=0;t<n;t++)arc(alpha(edge,.78f),2.3f,x,y,34-t*28f/n,34-t*28f/n,180,180);
  }
  for(int i=0;i<3;i++){float x=37+i*17,y=39+i%2*2;line(edge,2,x-6,y-4,x,y);line(edge,2,x,y,x+7,y-4);}
  quiet(102,.99f);border(alpha(metal,.67f),2,.952f);
 }
 private void weave(){
  for(int k=0;k<4;k++){
   int st=save();c.rotate(k*90,120,120);c.translate(0,k%2==0?11:1);
   line(BRASS,3,16,17,222,17);line(BRASS,3,16,46,222,46);
   for(int i=0;i<7;i++){
    float x=31+30*i;
    poly(i%2==0?metal:CREAM,x-15,31,x,18,x+15,31,x,45);
    poly(i%2==0?lo:RED,x-10,31,x,22,x+10,31,x,40);
    dot(BRASS,x,31,3);
   }
   restore(st);
  }
  for(int k=0;k<4;k++){
   int st=save();c.rotate(90*k,120,120);
   line(metal,2,120,43,197,120);line(alpha(metal,.7f),3,120,36,204,120);
   restore(st);
  }
  quiet(77,.95f);
  for(int j=0;j<75+62*fine;j++){
   float y=rand(230);line(j%2==0?0x1dffffff:0x1d000000,1.25f,2,y,239,y);
  }
  grain(1500,2,.27f);
 }
 private void cassette(){
  int body=mix(lo,K,.7f);
  box(body,0,0,240,240,9);box(0xff201d26,15,39,225,200,18);
  box(mid,23,47,217,184,11);
  box(hi,26,49,214,54,2);
  for(int i=0;i<4;i++)box(new int[]{0xffea3a46,0xffff8532,0xffffbc53,0xff58d7bc}[i],23,133+i*10,217,143+i*10,0);
  box(K,53,136,187,177,18);
  for(int i=0;i<6+fine*10;i++)line(CREAM,1.4f,95+3*i,153,95+3*i,161);
  for(int side:new int[]{-1,1}){
   int x=120+42*side;
   dot(CREAM,x,156,16);dot(K,x,156,10);
   for(int j=0;j<6;j++){float a=j*TAU/6;dot(CREAM,x+9*cos(a),156+9*sin(a),2.3f);}
   for(int y:new int[]{46,192})ball(0xffaea694,120+98*side,y,3.6f);
  }
  poly(0xff433c42,47,220,58,190,182,190,193,220);
  for(int x:new int[]{73,90,150,167})dot(K,x,201,5);
  quiet(68,.87f);border(0x6dffffff,1.5f,.96f);
 }
 private void wool(){
  for(int i=0;i<20;i++){
   float a=i*TAU/20,x=120+cos(a)*79,y=122+sin(a)*73;
   round(x,y,23,mix(hi,W,.32f),mix(lo,shade,.46f));arc(alpha(CREAM,.52f),3,x,y,15,15,121,236);
  }
  grain(3400,2,.29f);quiet(86,.91f);
  for(int j=0;j<3;j++){
   float x=120+(j-1)*28;round(x,44,19,mix(hi,W,.6f),lo);
   arc(alpha(CREAM,.8f),2.5f,x,44,10,10,213,285);
  }
 }
 private void scallop(){
  int n=8+Math.round(fine*9);
  for(int i=0;i<n;i++){
   float a=-.96f+i*1.92f/n,b=a+.96f/n,d=a+1.92f/n;
   poly(alpha(W,.43f*shine),120,210,120+sin(a)*263,210-cos(a)*263,120+sin(b)*263,210-cos(b)*263);
   poly(alpha(shade,.36f),120,210,120+sin(b)*263,210-cos(b)*263,120+sin(d)*263,210-cos(d)*263);
   line(alpha(CREAM,.7f),2.4f,120,210,120+sin(a)*249,210-cos(a)*249);
  }
  wash(new LinearGradient(32,177,185,39,new int[]{0x8061ffe9,0x0095ffff,0x6eff8cb2,0x4cffda77},null,Shader.TileMode.CLAMP),.8f);
  quiet(94,.9f);border(0x99fff9ef,4,.961f);
 }
 private void jungle(){
  for(int i=0;i<8+Math.round(4*fine);i++){
   int st=save();c.rotate(i*137,120,120);c.translate(jitter(28),jitter(12));
   int hue=i%2==0?0xff298060:0xff87b748;
   for(int sign:new int[]{-1,1}){
    for(int j=0;j<7;j++)leaf(120,77-j*12,38+rand(13),14,sign*(56-j*4),mix(hue,lo,.3f+rand(.23f)),alpha(CREAM,.23f));
   }
   line(alpha(CREAM,.65f),2,120,75,120,-9);restore(st);
  }
  quiet(99,.99f);
  for(int i=0;i<3;i++){
   int st=save();c.rotate(120*i,120,120);
   for(int j=0;j<5;j++)leaf(72,49,23,19,72*j,0xfffa7977,0xfff8b765);
   dot(0xffffd96e,72,49,7);restore(st);
  }
 }
 private void orbit(boolean front){
  int st=save();c.rotate(-27,120,120);
  int[] shades={metal,hi,0xfffae5cd,lo,0xfffaad78};
  for(int i=0;i<5;i++)arc(shades[i],i==3?1.5f:3.7f,120,120,110+i*4,38+i*3,front?0:180,180);
  restore(st);
 }
 private void planet(){
  int st=save();c.rotate(-27,120,120);
  for(int i=0;i<8+fine*11;i++){
   float y=rand(185)+31;
   curve(alpha(i%2==0?W:shade,.12f+rand(.16f)),2+rand(12),0,y,49,y+14,180,y+11,240,y);
  }
  restore(st);quiet(71,.92f);
  wash(new RadialGradient(120+dx*46,120+dy*46,139,new int[]{0x88ffefda,0x007f9eee,0xa70e142f},new float[]{0,.53f,1},Shader.TileMode.CLAMP),deep);
 }
 private void cake(){
  round(120,120,114,0xffffce79,0xffad5025);
  ring(0xffffba5e,120,120,101,10);
  Path q=new Path();
  for(int j=0;j<=200;j++){
   float a=TAU*j/200,r=94+sin(8*a)*5+sin(13*a)*4+sin(5*a)*5;
   float x=120+cos(a)*r,y=120+sin(a)*r;
   if(j==0)q.moveTo(x,y);else q.lineTo(x,y);
  }
  q.close();stroke(q,0x99983922,7);fill(q,mid);stroke(q,alpha(W,.49f),3.4f);
  int[] sprinkles={0xff38c2c9,0xffffe682,0xfff24266,0xfffdfee5,0xff7944ba};
  for(int i=0;i<15+54*fine;i++){
   float a=rand(TAU),r=65+rand(21),x=120+cos(a)*r,y=120+sin(a)*r,dx=jitter(6),dy=jitter(6);
   line(alpha(shade,.46f),5,x-dx,y-dy+1.9f,x+dx,y+dy+1.9f);
   line(sprinkles[i%5],4.5f,x-dx,y-dy,x+dx,y+dy);
  }
  round(120,120,60,hi,lo);ring(alpha(shade,.45f),120,120,60,4);
  arc(0x9affffff,5,120,120,91,94,196,42);
 }
 private void console(){
  border(alpha(K,.45f),9,.95f);box(0xff272a38,27,24,213,161,17);
  box(0xff090e15,40,34,200,149,8);box(mid,44,38,196,145,7);
  for(int i=0;i<5+fine*22;i++){
   float y=39+i*105f/(5+fine*22);line(0x33000811,1.6f,46,y,194,y);
  }
  dot(0xffff6566,33,85,3);
  box(K,49,168,64,214,3);box(K,33,183,80,199,3);
  dot(0xff4a4952,56,191,5);ball(0xffed255c,157,198,13);ball(0xfff7335f,188,184,13);
  for(int i=0;i<3;i++)line(0xff333643,3,96+9*i,206,102+9*i,198);
  quiet(59,.54f);
 }
}
