package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Palette.mix;
import static vn.luuly.arcplus.Finish.alpha;

/** Motifs drawn in local coordinates. Central space remains free for the user's logo. */
final class ChinaArt extends Atelier {
 ChinaArt(GlassStyle g,Canvas c){super(g,c);}
 @Override void decorate(){
  switch(f){
   case CLOISON:enamel();break;
   case DUN:ceiling();break;
   case MOONGATE:moonGate();break;
   case PANDAGARDEN:panda();break;
   case KOI:pond();break;
   case SEAL:stamp();break;
   case CLOUDCN:clouds();break;
   case FAN:folds();break;
   case PEONY:peony();break;
   case PENDANT:jade();break;
   case LION:lion();break;
   case PALACE:palace();break;
   case MAHJONG:tile();break;
   case BAMBOOINK:brush();break;
   case KNOT:braid();break;
   case HARBOR:night();break;
  }
 }
 @Override void under(){
  if(f==PANDAGARDEN){
   for(int x:new int[]{54,186}){
    round(x,46,35,0xff344052,0xff060b14);
    dot(0xff10192a,x,51,24);
    arc(0xff798394,2.5f,x,47,30,30,200,75);
   }
  }else if(f==PENDANT){
   for(int side:new int[]{-1,1}){
    line(0xff8b211e,7,120,1,120+side*12,34);
    line(RED,2,120,1,120+side*12,34);
   }
   ball(metal,120,215,10);ball(RED,120,228,9);
  }else if(f==LION){
   for(int sign:new int[]{-1,1}){
    int x=120+sign*81;round(x,63,30,BRASS,RED);dot(shade,x,63,18);dot(metal,x,62,8);
   }
   ball(metal,120,27,22);ball(RED,120,28,13);
  }else if(f==KNOT){
   for(int j=0;j<4;j++){
    int st=save();c.rotate(90*j,120,120);
    for(int x:new int[]{70,120,170}){
     arc(shade,14,x,x==120?29:44,16,18,0,360);
     arc(hi,10,x,x==120?29:44,16,18,0,360);
     arc(metal,1.7f,x,x==120?29:44,16,18,0,360);
    }
    restore(st);
   }
  }
 }
 @Override void over(){
  if(f==LION){
   for(int sign:new int[]{-1,1}){
    int x=120+sign*51;
    int n=10+Math.round(10*fine);
    for(int j=0;j<n;j++){
     float a=j*TAU/n;dot(CREAM,x+34*cos(a),58+34*sin(a),10);
    }
    round(x,58,36,metal,0xffaa4923);dot(K,x,58,30);
    arc(W,5,x,58,24,24,40,272);
    dot(TEAL,x-sign*3,58,15);dot(K,x-sign*4,58,12);dot(W,x-7,51,6);dot(W,x+6,60,3);
    arc(hi,9,x,53,39,36,204,126);arc(metal,2,x,52,39,36,204,126);
   }
   ball(metal,120,72,13);ball(RED,120,70,8);
  }
  if(f==FAN){
   line(0xff903c27,3,120,205,132,222);ball(metal,120,204,9);
   for(int i=-4;i<=4;i++)line(i%2==0?RED:0xffb72e22,2.3f,132,220,137+i*2,235);
   ball(metal,132,219,4);
  }
 }
 private void enamel(){
  padded(.8f);float w=1.3f+2.2f*fine;
  for(int j=0;j<2;j++){
   int st=save();c.rotate(j*180,120,120);
   curve(metal,w,4,165,46,112,0,10,152,29);
   curve(metal,w*.68f,57,45,119,14,140,89,213,17);
   for(int i=0;i<6;i++){
    int k=save();c.rotate(i*60,52,55);
    Path petal=new Path();petal.moveTo(52,55);petal.cubicTo(19,25,62,1,64,32);petal.quadTo(63,43,52,55);
    fill(petal,(i%2==0)?0xffe85b50:0xffffb69d);stroke(petal,metal,w);restore(k);
   }
   ball(BRASS,52,55,10);
   for(int i=0;i<5;i++){
    float x=86+24*i,y=32+11*sin(i*.96);
    leaf(x,y,31,16,95+i*13,metal,0);leaf(x,y,26,11,95+i*13,mix(TEAL,lo,i*.13f),0);
   }
   arc(metal,w,37,129,21,25,55,289);ball(metal,36,130,5);restore(st);
  }
  quiet(84,.85f);border(metal,w,.948f);
 }
 private void ceiling(){
  int pet=8+2*Math.round(fine*4);
  int a=mix(RED,hi,.22f),b=mix(TEAL,lo,.24f);
  dot(0xff351b27,120,120,111);ring(metal,120,120,108,4);
  for(int i=0;i<pet;i++){
   int st=save();c.rotate(i*360f/pet,120,120);
   poly(metal,120,10,145,51,120,83,95,51);
   poly(i%2==0?a:b,120,14,141,50,120,80,99,50);
   leaf(120,68,42,23,0,mix(CREAM,i%2==0?a:b,.29f),shade);
   dot(metal,120,37,4);restore(st);
  }
  pearlRow(CREAM,pet*2,101,2.65f);
  ring(metal,120,120,72,7);round(120,120,68,hi,lo);
  ring(alpha(metal,.75f),120,120,62,1.6f);grain(860,1.7f,.18f);
 }
 private void moonGate(){
  int wood=mix(shade,0xff8e4426,.68f);
  for(int i=-1;i<=7;i++)for(int j=-1;j<=7;j++){
   int x=i*38,y=j*38;
   box(wood,x,y,x+34,y+34,0);box(metal,x+3,y+3,x+31,y+31,0);
   box(shade,x+5,y+5,x+29,y+29,0);line(wood,5,x+17,y,x+17,y+32);
  }
  round(120,120,106,metal,wood);dot(shade,120,120,102);
  int st=save();Path q=new Path();q.addCircle(120,120,96,Path.Direction.CW);c.clipPath(q);
  mask(Finish.gradient(g));glow(alpha(CREAM,.52f),157,59,57);dot(CREAM,157,59,23);
  for(int i=0;i<3;i++){
   int y=111+i*24;
   for(int j=0;j<6;j++){
    int x=j*49-10;int h=(int)(rand(58)+16);
    poly(alpha(shade,(.17f+.14f*i)*(.4f+fine)),x-66,y+15,x,y-h,x+45,y-5,x+64,y+15);
   }
  }
  box(lo,0,163,240,240,0);
  for(int j=0;j<16;j++){
   float x=rand(220),y=166+rand(49);line(alpha(CREAM,.52f),1.5f,x,y,x+rand(43),y);
  }
  for(int n=0;n<3;n++){
   int x=53,y=105+n*19,w=17+n*4;
   box(shade,x-w*.55f,y,x+w*.55f,y+24,0);
   poly(shade,x-w,y-6,x,y-16,x+w,y-6,x+w+6,y-11,x+w,y,x-w,y);
   box(metal,x-4,y+1,x+4,y+7,0);
  }
  quiet(78,.89f);restore(st);
 }
 private void panda(){
  padded(.86f);
  for(int side:new int[]{-1,1}){
   int x=120+side*50,st=save();
   c.rotate(-side*34,x,80);oval(0xff152132,x,80,20,25);dot(W,x-side*3,79,9);dot(K,x-side*3,78,7);dot(W,x-4,75,3);
   restore(st);oval(alpha(0xfff3808e,.72f),120+side*75,117,14,7);
  }
  oval(K,120,95,9,6);
  curve(K,3,108,102,114,109,122,106,120,97);curve(K,3,132,102,125,109,119,106,120,97);
  for(int i=0;i<3;i++)leaf(44,195,49-i*5,16,52+i*28,0xff4b9460,0xffcced8d);
  grain(2250,2.3f,.25f);
  for(int j=0;j<160*fine;j++){float a=TAU*r.nextFloat();float x=120+100*cos(a),y=135+90*sin(a);line(alpha(edge,.26f),2,x,y,x-8*cos(a),y-8*sin(a));}
 }
 private void pond(){
  glow(alpha(TEAL,.33f),65,74,131);
  for(int i=0;i<4+fine*12;i++)ring(alpha(W,.36f),i%2==0?162:65,i%2==0?62:175,9+i*6,1.8f);
  for(int n=0;n<2;n++){
   int st=save();c.rotate(180*n-25,120,120);int fish=n==0?0xffff6131:CREAM;
   Path a=new Path();a.moveTo(55,78);a.cubicTo(35,79,34,42,74,31);a.cubicTo(109,21,132,42,163,32);a.cubicTo(152,52,99,39,80,62);a.quadTo(64,77,55,78);
   fill(a,fish);poly(fish,154,37,185,18,177,38,192,54);
   poly(fish,70,61,102,75,91,53);dot(n==1?RED:W,66,52,10);oval(n==1?RED:W,96,40,12,7);
   dot(K,51,67,3);dot(W,50,66,1.2f);arc(alpha(W,.6f),2,92,94,58,57,218,62);
   dot(0x8028a46a,195,119,18);leaf(190,123,19,12,44,0xffffb5c4,0);restore(st);
  }
  quiet(82,.83f);border(alpha(W,.8f),2,.965f);
 }
 private void stamp(){
  border(ink,8,.88f);border(ink,2,.79f);
  for(int j=0;j<4;j++){
   int st=save();c.rotate(j*90,120,120);
   poly(ink,17,60,17,22,25,15,58,17,42,24,25,25,25,48);
   line(ink,5,35,36,58,36);line(ink,5,36,36,36,58);
   for(int k=0;k<95*fine;k++){
    float x=rand(240),y=11+rand(29);
    box(k%3==0?ink:mid,x,y,x+rand(9),y+rand(6),.4f);
   }
   restore(st);
  }
  grain(2800,2,.37f);
 }
 private void clouds(){
  for(int i=0;i<3;i++){
   int st=save();c.rotate(180*i+(i==2?72:0),120,120);
   int tint=mix(mid,edge,.43f);
   for(int j=0;j<3;j++){
    float x=19+73*j,y=40+14*sin(2*j);
    curve(metal,6,x-82,y-14,x-22,y-13,x-34,y+33,x+12,y+16);
    dot(metal,x,y,20);dot(tint,x,y,17);
    arc(metal,2.4f,x,y,11+4*fine,11+4*fine,10,285);
    arc(metal,2.5f,x,y+2,6,6,180,220);
    curve(tint,3,x-82,y-14,x-22,y-13,x-34,y+33,x+12,y+16);
   }
   restore(st);
  }
  quiet(89,1);border(metal,2,.97f);
 }
 private void folds(){
  int n=8+2*Math.round(6*fine);
  float start=-.705f;
  for(int i=0;i<n;i++){
   float a=start+i*1.41f/n,b=a+.705f/n,d=a+1.41f/n;
   poly(alpha(W,.24f*shine),120,215,120+sin(a)*227,215-cos(a)*227,120+sin(b)*227,215-cos(b)*227);
   poly(alpha(K,.42f*deep),120,215,120+sin(b)*227,215-cos(b)*227,120+sin(d)*227,215-cos(d)*227);
   line(i%2==0?metal:shade,4,120,209,120+sin(a)*70,215-cos(a)*70);
  }
  arc(metal,6,120,215,217,191,222,96);arc(metal,3,120,215,192,177,222,96);
  arc(metal,3,120,215,64,65,220,99);
  quiet(80,.68f);
 }
 private void peony(){
  int petals=9+Math.round(fine*6);
  for(int layer=0;layer<4;layer++){
   int n=petals-layer*2;
   for(int j=0;j<n;j++){
    int st=save();c.rotate((j+.38f*layer)*360/n,120,120);
    float y=12+layer*17+jitter(6),b=22+6*layer+fine*8;
    Path q=new Path();q.moveTo(120,138);
    q.cubicTo(122-b,y+57,114-b*1.5f,y-9,120,y+2);q.cubicTo(115+b*1.1f,y-12,119+b,y+65,120,138);
    color(W);p.setShader(new LinearGradient(110,y,132,y+54,mix(hi,W,.51f),lo,Shader.TileMode.CLAMP));c.drawPath(q,p);
    stroke(q,alpha(CREAM,.4f),1.7f);restore(st);
   }
  }
  quiet(96,1);pearlRow(metal,22,67,2.3f);
 }
 private void jade(){
  glow(alpha(CREAM,.52f),55,80,79);
  for(int j=0;j<10+fine*16;j++){
   float x=rand(230);
   curve(alpha(W,.087f),1+rand(12),x,0,x-67,104,x+70,113,x-42,250);
  }
  ring(alpha(K,.35f),120,119,87,9);ring(alpha(W,.6f),120,117,87,3);
  for(int i=0;i<12;i++){
   int st=save();c.rotate(i*30,120,120);
   arc(alpha(shade,.58f),4,120,42,13,9,-38,295);
   arc(alpha(CREAM,.55f),2,120,41,13,9,-38,295);restore(st);
  }
  ring(metal,120,120,62,2);quiet(74,.7f);padded(.9f);
  dot(shade,120,38,9);line(0xffa92022,7,120,39,120,18);ball(metal,120,20,6);
 }
 private void lion(){
  for(int j=0;j<2;j++){
   int st=save();if(j==1)c.scale(-1,1,120,120);
   for(int k=0;k<4;k++){
    float y=91+28*k;
    arc(metal,8,36,y,14,14,69,225);dot(RED,35,y,7);
   }
   curve(CREAM,9,116,194,108,205,70,178,56,205);
   curve(shade,4,114,192,108,202,70,175,56,203);restore(st);
  }
  for(int k=0;k<12;k++)dot(k%2==0?metal:CREAM,54+k*12,207+8*sin(k*.28f),6);
  grain(1200,3,.22f);quiet(69,.9f);
 }
 private void palace(){
  int count=9+(int)(fine*10);
  for(int side=0;side<2;side++){
   int st=save();if(side==1)c.scale(-1,1,120,120);
   box(mix(lo,K,.3f),8,42,32,234,1);box(hi,15,42,26,234,3);line(metal,3,35,48,35,225);
   for(int j=0;j<5;j++)ball(metal,48,78+27*j,5);
   restore(st);
  }
  for(int m=0;m<2;m++){
   int y=3+29*m;
   Path roof=new Path();roof.moveTo(-5,y+11);roof.quadTo(23,y+42,120,y-11);roof.quadTo(217,y+42,245,y+11);
   roof.lineTo(226,y+40);roof.quadTo(120,y+29,14,y+40);roof.close();
   fill(roof,mix(metal,RED,.3f));stroke(roof,shade,3);
   for(int j=0;j<=count;j++){
    float x=12+216f*j/count,dy=Math.abs(120-x)/110f;
    line(0xff904327,3,x,y+33,(x-120)*.86f+120,y+5+dy*17);
    ball(metal,x,y+35,4);
   }
  }
  for(int j=0;j<3;j++)box(j==1?shade:metal,17-j*5,201+j*9,223+j*5,206+j*9,3);
  quiet(91,.84f);
 }
 private void tile(){
  int depth=12+(int)(fine*21),back=lightMark?mix(BRASS,lo,.3f):0xff126957;
  box(back,0,145,240,240,0);box(alpha(W,.37f),4,185,236,225,8);
  int st=save();c.scale(.98f,.98f,120,120);c.translate(0,-depth);
  color(W);p.setShader(Finish.gradient(g));c.drawPath(path,p);
  stroke(path,alpha(shade,.65f),4);restore(st);
  for(int side:new int[]{-1,1}){
   int x=120+side*82;
   for(int j=0;j<3;j++)ring(j==1?RED:back,x,79+29*j,7,4);
   line(alpha(W,.79f),3,x,25,120+side*60,25);
  }
  box(alpha(W,.35f),47,28,192,32,2);padded(.65f);
 }
 private void brush(){
  grain(2300,1.5f,.29f);
  dot(0xffd65239,164,61,27);
  int stalk=lightMark?0xffecdbbe:0xff233530;
  for(int side=0;side<2;side++){
   int st=save();if(side==1){c.rotate(180,120,120);c.translate(-13,22);}
   line(alpha(stalk,.93f),7,13,214,62,-6);
   line(alpha(stalk,.53f),5,20,210,68,0);
   for(int i=0;i<4;i++){
    float x=26+10*i,y=157-44*i;
    line(stalk,3,x-7,y-2,x+8,y+1);line(stalk,2,x,y,x+28,y-17);
    for(int j=0;j<2+fine*3;j++)leaf(x+21,y-14,19+rand(46),5+rand(6),26+rand(122),alpha(stalk,.47f+rand(.4f)),0);
   }
   restore(st);
  }
  quiet(96,.95f);
  box(0xffbe352f,42,177,61,201,2);line(CREAM,1.4f,47,181,47,197);
  line(CREAM,1.5f,55,183,55,196);line(CREAM,1,47,190,55,190);
 }
 private void braid(){
  float width=9+fine*11;
  for(int j=0;j<4;j++){
   int st=save();c.rotate(j*90,120,120);
   int cord=lightMark?mix(hi,RED,.38f):mix(lo,RED,.58f);
   for(int i=0;i<5;i++){
    float x=42+i*34;
    for(int pass=0;pass<3;pass++){
     int col=pass==0?shade:pass==1?cord:metal;
     float w=pass==0?width+3:pass==1?width:1.75f;
     line(col,w,x-20,36,x+33,88);
     line(col,w,x+13,68,x+50,32);
    }
   }
   restore(st);
  }
  quiet(77,1);border(metal,3,.6f);border(alpha(metal,.6f),2,.665f);
 }
 private void night(){
  glow(alpha(0xfff12d90,.55f),187,78,108);glow(alpha(0xff1cf3ff,.45f),12,155,99);
  for(int n=0;n<15;n++){
   float x=n*17,h=22+rand(43);box(shade,x,221-h,x+16,239,0);
   for(int j=0;j<h/6;j++){
    int col=r.nextBoolean()?0xff21fbef:0xffff6287;
    line(alpha(col,.27f+.7f*fine),2,x+2+rand(4),226-j*7,x+12,226-j*7);
   }
  }
  for(int side:new int[]{-1,1}){
   int col=side>0?0xffff4da1:0xff24f5ff;
   float x=120+side*87,y=side>0?31:61;
   box(alpha(col,.28f+.4f*fine),x-17,y-3,x+17,y+110,6);
   box(col,x-13,y,x+13,y+108,5);box(K,x-10,y+3,x+10,y+105,4);
   for(int j=0;j<4;j++){
    float y0=y+16+j*25;line(col,3,x-6,y0-4,x+6,y0-4);line(col,2,x-4,y0+3,x+5,y0+3);
    line(col,2.5f,x+j-2,y0-9,x-2,y0+7);
   }
  }
  curve(0xfff44d7d,2,-8,12,53,65,146,40,180,-1);
  for(int i=0;i<4;i++){float x=42+31*i,y=37-9*cos(i*1.3f);oval(RED,x,y,9,10);line(BRASS,2,x,y-7,x,y+10);}
  quiet(88,.86f);border(0x8e48eeff,1.5f,.956f);
 }
}
