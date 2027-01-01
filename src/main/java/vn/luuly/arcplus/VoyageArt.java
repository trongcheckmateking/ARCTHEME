package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Six illustrated sets. Draw silhouettes first, then preserve the central mark. */
final class VoyageArt extends Atelier {
 static final int MINT48=0xff76ffcc,PINK=0xffff7097,SKY=0xff71e6ff,SUN=0xffffb435;
 VoyageArt(GlassStyle g,Canvas c){super(g,c);}
 @Override void under(){
  switch(f){
   case ASTRONAUT:
    for(int x:new int[]{5,200}){
     box(shade,x,84,x+35,158,14);box(hi,x+3,89,x+32,152,10);box(BRASS,x+8,100,x+27,134,7);
    }break;
   case ROCKET:
    poly(RED,23,199,28,145,66,103,91,157);
    poly(RED,217,199,212,145,174,103,149,157);
    for(int k=-1;k<=1;k++){
     float x=120+k*24,h=201+fine*34-Math.abs(k)*6;
     poly(0xffff6c20,x-19,173,x+19,173,x,h);
     poly(BRASS,x-9,188,x+9,188,x,h-9);
    }break;
   case ORBITAL:
    ring(alpha(edge,.6f),120,120,105,3);
    for(int i=0;i<2;i++){
     float a=TAU*(i*.5f+.38f*fine);
     ball(i==0?PINK:MINT48,120+101*cos(a),120+101*sin(a),14);
    }break;
   case HEADSET:
    arc(shade,17,120,111,101,96,179,182);arc(metal,7,120,111,101,96,179,182);
    for(int x:new int[]{4,190}){
     box(shade,x,95,x+46,185,20);box(hi,x+5,100,x+41,178,16);
     for(int i=0;i<2+6*fine;i++)line(edge,3,x+10,115+i*7,x+34,115+i*7);
    }break;
   case SUNFLOWER:
    int n=10+Math.round(9*fine);
    for(int i=0;i<n;i++){
     int t=save();c.rotate(i*360f/n,120,120);
     oval(0xffed8415,120,40,18,39);oval(SUN,122,40,16,36);
     line(0xffffdf62,3,120,12,120,54);restore(t);
    }break;
   case CACTUS:
    for(int s:new int[]{-1,1}){
     int t=save();c.scale(s,1,120,120);
     int y=s>0?62:86;
     curve(0xff41b978,28,164,149,214,152,219,137,219,y);
     for(int k=0;k<2+4*fine;k++)line(CREAM,3,226,y+k*10,236,y+k*10-6);
     restore(t);
    }break;
   case RIBBON:
    for(int s:new int[]{-1,1}){
     int t=save();c.scale(s,1,120,120);
     Path q=new Path();q.moveTo(120,64);q.cubicTo(103,16,64+fine*19,0,43+fine*20,19);
     q.cubicTo(5+fine*30,62,83,78,120,64);q.close();
     fill(q,PINK);stroke(q,0xffc62d5f,5);curve(CREAM,4,115,53,91,23,58,18,55,34);
     restore(t);
    }
    ball(BRASS,120,49,18);break;
   case BALLOON:
    for(int x:new int[]{82,158})line(metal,5,x,170,x<120?98:142,212);
    box(0xff824422,90,206,150,234,7);box(BRASS,87,201,153,212,4);
    for(int x=99;x<150;x+=13)line(SUN,3,x,215,x,229);break;
   case MATCHA:
    oval(0xfff4fff0,120,52,93,36);oval(0xff509133,120,52,85,30);
    for(int i=0;i<5+24*fine;i++)dot(CREAM,120+jitter(52),37+jitter(9),2+rand(3));
    break;
  }
 }
 @Override void decorate(){
  if(f<HEADSET)cosmos();
  else if(f<TENT)music();
  else if(f<SUNFLOWER)camp();
  else if(f<TORII)garden();
  else if(f<FIREWORK)japan();
  else festival();
  quiet(90,.9f);
 }
 private void ticks(int count,int col,float rad,float len){
  for(int i=0;i<count;i++){
   int t=save();c.rotate(i*360f/count,120,120);
   line(col,3,120,120-rad,120,120-rad+len*(i%3==0?1.5f:1));restore(t);
  }
 }
 private void cosmos(){
  switch(f){
   case ASTRONAUT:
    padded(.9f);border(metal,9,.87f);border(shade,4,.815f);
    curve(alpha(W,.8f),9,60,85,65,56,93,42,119,44);
    box(shade,66,192,174,220,12);
    for(int k=0;k<2+7*fine;k++)box(k>6?PINK:MINT48,77+k*10,199,83+k*10,212,2);break;
   case ROCKET:
    padded(.72f);
    poly(RED,0,63,120,1,240,63);
    poly(metal,8,64,120,48,232,64,120,57);
    ring(alpha(edge,.83f),120,115,62,5);
    for(int y:new int[]{176,184})line(shade,5,76,y,164,y);break;
   case ORBITAL:
    round(120,120,81,mix(hi,W,.19f),lo);border(BRASS,3,.91f);
    for(int i=-2;i<3;i++)arc(alpha(edge,.45f),4,109,91+i*30,89,32,9,162);break;
   case BLACKHOLE:
    for(int i=0;i<85;i++)dot(alpha(edge,.74f),rand(240),rand(240),rand(2.3f));
    glow(SUN,120,120,119);dot(shade,120,120,74);
    int n=4+Math.round(12*fine);
    for(int i=0;i<n;i++){
     int t=save();c.rotate(-40+i*4,120,120);
     int col=i%3==0?CREAM:i%2==0?SUN:alpha(hi,.81f);
     arc(col,i%3==0?4:2,120,120,125,51+i*2,3,175);restore(t);
    }
    arc(BRASS,7,120,120,76,77,178,186);break;
  }
 }
 private void music(){
  switch(f){
   case HEADSET:
    padded(.84f);border(edge,4,.9f);
    for(int k=-3;k<4;k++){
     float h=k==0?20:3+rand(13);
     line(edge,5,120+10*k,193,120+10*k,193-h);
    }break;
   case PIANOKEY:
    int n=6+Math.round(fine*8);float w=232f/n;
    for(int i=0;i<n;i++){
     float x=4+i*w;box(CREAM,x,174,x+w-2,229,2);
     if(i%7!=2&&i%7!=6)box(0xff0c1022,x+.62f*w,170,x+1.23f*w,208,2);
    }
    line(RED,4,0,172,240,172);
    for(int k=0;k<3;k++)line(alpha(edge,.6f),2,0,32+k*8,240,32+k*8);
    dot(edge,167,47,9);line(edge,4,174,46,174,22);break;
   case EQUALIZER:
    for(int s=0;s<2;s++)for(int i=0;i<15;i++){
     int h=1+Math.round((1+.85f*sin(i*1.7+s))*fine*3);
     for(int k=0;k<h;k++){
      int x=16+i*14,y=s==0?17+k*9:215-k*9;
      box(k>3?PINK:k>1?BRASS:MINT48,x,y,x+10,y+6,2);
     }
    }break;
   case DECK:
    padded(.8f);border(edge,3,.92f);
    for(int xy:new int[]{50,190}){
     int t=save();c.translate(xy-120,xy-120);
     ticks(5+Math.round(fine*12),metal,30,5);ball(shade,120,120,21);
     line(SKY,5,120,120,131,110);restore(t);
    }
    for(int k=0;k<3;k++){
     int x=35+k*15;line(shade,6,x,166,x,205);dot(MINT48,x,169+k*13,6);
    }
    for(int k=0;k<4;k++)box(k==3?PINK:MINT48,147+13*k,34,156+13*k,50,3);break;
  }
 }

 private void camp(){
  padded(.75f);
  switch(f){
   case TENT:
    dot(CREAM,68,43,17);dot(mix(base,K,.15f),76,37,16);
    for(int i=0;i<5+22*fine;i++)dot(BRASS,24+rand(192),17+rand(160),1+rand(2));
    for(int x:new int[]{37,57,190,206}){
     int y=x%3==1?86:121;
     line(shade,5,x,y+17,x,212);
     for(int h=0;h<3;h++)poly(TEAL,x,y+h*18,x-22,y+h*18+37,x+22,y+h*18+37);
    }
    oval(shade,120,207,134,24);
    poly(SUN,44,210,108,136,155,146,200,210);
    poly(CREAM,44,210,108,136,144,210);poly(shade,81,210,106,161,123,210);break;
   case CAMPFIRE:
    line(0xff963c22,18,65,185,174,213);line(BRASS,14,57,215,172,180);
    for(int i=0;i<3;i++){
     int x=78+i*42;leaf(x,201,65+31*(i%2),68,(i-1)*19,RED,0);
     leaf(x,196,45+20*(i%2),46,(1-i)*10,SUN,0);
    }
    for(int i=0;i<7+26*fine;i++)oval(i%2==0?SUN:RED,120+jitter(95),30+rand(122),2,4);break;
   case COMPASS48:
    ring(BRASS,120,120,100,6);ring(metal,120,120,80,2);
    ticks(20+Math.round(fine*36),metal,94,8);
    for(int i=0;i<4;i++){
     int t=save();c.rotate(i*90,120,120);
     poly(i==0?RED:BRASS,120,19,134,68,120,60,106,68);
     poly(alpha(K,.27f),120,19,120,60,106,68);restore(t);
    }break;
   case MOUNTAIN48:
    dot(SUN,168,62,39);
    for(int k=0;k<2+fine*4;k++){
     int x=k%2==0?43:195,y=75+20*k;
     poly(mix(hi,shade,.15f+k*.14f),x-117,219,x,y,x+142,219);
     poly(CREAM,x,y,x-24,y+30,x-3,y+21,x+16,y+31);
    }
    oval(TEAL,120,214,136,27);
    for(int k=0;k<5;k++)line(SKY,3,57+k*16,191+k*6,90+k*16,191+k*6);break;
  }
 }
 private void garden(){
  padded(.86f);
  switch(f){
   case SUNFLOWER:
    ring(0xff763818,120,120,79,14);ring(SUN,120,120,70,3);
    for(int k=0;k<28;k++){
     float a=TAU*k/28;dot(BRASS,120+77*cos(a),120+77*sin(a),3);
    }break;
   case CACTUS:
    for(int i=-2;i<=2;i++){
     int x=120+i*31;
     curve(alpha(MINT48,.6f),5,120,10,x+i*15,49,x+i*15,164,120,239);
    }
    for(int j=0;j<6;j++)leaf(154,54,32,26,60*j,PINK,CREAM);
    ball(SUN,154,54,9);break;
   case HONEY:
    for(int i=0;i<5+14*fine;i++){
     float a=TAU*i/19,x=120+cos(a)*92,y=120+sin(a)*92;
     for(int j=0;j<6;j++)line(BRASS,3,x+18*cos(j*TAU/6),y+18*sin(j*TAU/6),
        x+18*cos((j+1)*TAU/6),y+18*sin((j+1)*TAU/6));
    }
    oval(CREAM,76,159,10,15);oval(W,90,159,10,15);oval(SUN,81,178,24,15);
    for(int x=72;x<90;x+=14)line(shade,7,x,167,x,189);dot(shade,98,174,3);break;
   case LILY:
    for(int k=0;k<3+fine*8;k++)arc(alpha(SKY,.75f),3,118,179,23+k*14,6+k*4,5,240);
    oval(TEAL,114,187,61,14);
    for(int j=-3;j<=3;j++)leaf(121,186,44,27,j*26,j%2==0?PINK:CREAM,0);
    ball(SUN,121,181,9);break;
  }
 }
 private void japan(){
  padded(.76f);
  switch(f){
   case TORII:
    dot(RED,163,85,43);
    for(int k=0;k<2+fine*8;k++){
     int x=k%2==0?40:170;line(alpha(CREAM,.72f),6,x-22,64+k*15,x+rand(60),64+k*15);
    }
    poly(shade,1,208,57,167,120,191,174,160,239,214,239,237,1,237);
    for(int x:new int[]{44,196}){
     line(RED,15,x,53,x,202);line(shade,16,x,189,x,205);
    }
    line(RED,12,22,78,220,78);
    curve(RED,17,13,36,66,53,172,53,228,36);curve(shade,10,13,28,77,46,166,46,228,28);
    box(BRASS,108,50,132,75,3);break;
   case DARUMA:
    ring(RED,120,120,97,18);ring(BRASS,120,120,88,4);
    for(int side:new int[]{-1,1}){
     int t=save();c.scale(side,1,120,120);
     curve(shade,8,40,86,52,51,65,55,98,71);
     for(int i=0;i<2+fine*6;i++)line(RED,4,32,102+i*9,60,96+i*8);
     curve(BRASS,5,63,164,50,182,94,192,97,216);restore(t);
    }
    ball(SUN,120,193,15);break;
   case KOINOBORI:
    for(int k=0;k<3+fine*5;k++)for(int i=0;i<7;i++)
      arc(k%2==0?CREAM:alpha(SKY,.85f),4,73+k*20,26+31*i+(k%2)*14,19,15,-89,178);
    arc(RED,9,19,120,54,103,-83,166);dot(W,47,74,17);dot(shade,46,74,11);dot(W,43,70,4);break;
   case MATCHA:
    arc(CREAM,8,120,45,110,34,9,162);
    arc(alpha(TEAL,.85f),13,120,178,93,30,8,164);
    for(int i=0;i<2;i++)leaf(129,189,47,32,i*89-38,i==0?0xff509133:MINT48,CREAM);break;
  }
 }
 private void festival(){
  padded(.82f);
  switch(f){
   case FIREWORK:
    int n=8+Math.round(fine*20);
    for(int i=0;i<2;i++){
     int x=i==0?61:175,y=i==0?62:169;
     for(int k=0;k<n;k++){
      float a=TAU*k/n,d=k%2==0?33:49;int col=(i+k)%2==0?BRASS:i==0?PINK:SKY;
      line(col,3,x+11*cos(a),y+11*sin(a),x+d*cos(a),y+d*sin(a));
      dot(col,x+(d+7)*cos(a),y+(d+7)*sin(a),2);
     }
    }break;
   case MOONCAKE:
    int count=11+Math.round(12*fine);
    for(int i=0;i<count;i++){
     float a=TAU*i/count;ring(SUN,120+93*cos(a),120+93*sin(a),15,5);
    }
    ring(BRASS,120,120,75,5);ring(0xffba6a24,120,120,67,3);
    dot(CREAM,120,55,16);dot(SUN,127,51,13);break;
   case BALLOON:
    int b=3+Math.round(fine*6);
    for(int i=-b;i<=b;i++)curve(i%2==0?PINK:BRASS,66f/b,120,2,120+145*i/b,26,120+126*i/b,139,120,206);
    arc(BRASS,9,120,112,102,47,4,172);break;
   case RIBBON:
    for(int x=0;x<240;x+=23)for(int y=51;y<235;y+=23)dot(alpha(CREAM,.45f),x,y,3);
    box(PINK,101,42,139,233,5);box(BRASS,111,42,129,233,5);
    box(PINK,0,71,240,94,4);line(BRASS,7,12,82,228,82);
    break;
  }
 }
}

