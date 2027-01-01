package vn.luuly.arcplus;

import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Silhouettes share a quiet area for the user's own mark, in 240 px coordinates. */
final class AdventureArt extends Atelier {
 private static final int ICEBLUE=0xff82f7ff,ROSE=0xffff587c;
 AdventureArt(GlassStyle style,Canvas canvas){super(style,canvas);}
 @Override void under(){
  switch(f){
   case BITCASTLE:
    for(int x:new int[]{29,174}){
     box(metal,x+6,8,x+12,68,0);box(ROSE,x+12,9,x+44,24,0);box(RED,x+12,24,x+34,30,0);
     box(lo,x-9,39,x+46,100,0);
     for(int i=-1;i<2;i++)box(edge,x+11+i*20,33,x+24+i*20,52,0);
     box(shade,x+10,59,x+23,84,0);
    }break;
   case JELLYFISH:
    for(int i=-2;i<=2;i++){
     int x=120+35*i;float bottom=195+39*fine-7*Math.abs(i);
     curve(mix(hi,ICEBLUE,.65f),11,x,153,x+36,192,x-21,193,x-7,bottom);
     curve(W,2,x,153,x+36,192,x-21,193,x-7,bottom);
    }break;
   case BOT:
    line(edge,7,120,60,120,20);ball(0xff65ffdf,120,20,14);
    for(int x:new int[]{6,199}){
     box(shade,x,102,x+35,172,14);box(metal,x+7,112,x+29,161,8);
    }break;
   case DRONE:
    for(int x:new int[]{51,189}){
     line(shade,13,x,35,x,87);int t=save();c.rotate((x<120?1:-1)*(fine*32-16),x,34);
     oval(edge,x,34,46,8);oval(lo,x,32,38,4);restore(t);ball(metal,x,34,12);
    }break;
  }
 }
 @Override void decorate(){
  if(f<JELLYFISH)pixel();else if(f<BOT)sea();else if(f<SPRING)robot();else season();
  quiet(f==BOT||f==DRONE?68:95,.87f);
 }
 // Tiny sprites on a fixed grid, also used for the stepped silhouettes at each corner.
 private void sprite(int x,int y,int d,int col,String... rows){
  for(String row:rows){
   for(int i=0;i<row.length();i++){
    char k=row.charAt(i);if(k!='.')box(k=='*'?W:k=='#'?col:shade,x+i*d,y,x+i*d+d,y+d,0);
   }y+=d;
  }
 }
 private void pixel(){
  border(alpha(edge,.66f),7,.92f);
  switch(f){
   case BITCASTLE:
    for(int j=0;j<2+fine*5;j++)for(int i=0;i<8;i++){
     int x=8+i*32-(j%2)*16,y=219-j*14;
     box(alpha(edge,.38f),x,y,x+29,y+10,0);
    }
    for(int i=0;i<8;i++)box(metal,14+i*29,51,30+i*29,66,0);
    sprite(102,189,7,BRASS,".###.","##*##","#####",".###.","..#..");break;
   case BITHEART:
    int n=1+Math.round(4*fine);
    for(int i=0;i<n;i++)sprite(120-17*n+34*i,28,4,ROSE,".##.##.","#*#####","#######",".#####.","..###..","...#...");
    box(shade,46,186,194,213,4);
    for(int i=0;i<7;i++)box(i<n+2?0xff76ffac:mid,52+i*20,192,69+i*20,207,0);
    break;
   case BITSPACE:
    for(int i=0;i<10+fine*60;i++){int x=8*(1+r.nextInt(28)),y=8*(1+r.nextInt(28));box(alpha(edge,.75f),x,y,x+5,y+5,0);}
    sprite(135,23,7,0xff88ffbe,".#.....#.","..#...#..",".#######.","##+###+##","#########","..#...#..",".#.....#.");
    sprite(26,158,8,ICEBLUE,"...*...","..***..","..*#*..",".**#**.","*******","..#.#..");break;
   case BITFOREST:
    for(int x:new int[]{12,55,147,187}){
     int y=x==12||x==187?37:14;
     sprite(x,y,7,x<120?0xff94e769:0xff46c795,"..#..",".###.","#####",".###.","#####","..+..","..+..");
    }
    for(int i=0;i<15;i++){
     float x=i*16,y=209-(i%4)*6;
     box(0xff57ae4b,x,y,x+16,y+10,0);box(0xff89f878,x,y,x+16,y+5,0);
     for(int j=0;j<1+fine*4;j++)box(mix(0xffbb6a3c,shade,rand(.76f)),x,y+10+j*8,x+16,y+18+j*8,0);
    }break;
  }
 }
 private void sea(){
  for(int i=0;i<4;i++)poly(alpha(W,.11f),47+i*48,0,85+i*48,0,i*48-20,210,i*48-26,210);
  switch(f){
   case JELLYFISH:
    glow(ICEBLUE,120,36,78);curve(alpha(W,.72f),9,47,82,54,48,81,33,103,30);
    for(int i=0;i<6;i++)oval(mix(hi,ICEBLUE,.55f),37+33*i,184,18,19);
    for(int i=0;i<7;i++)dot(alpha(W,.68f),134+rand(58),36+rand(28),2+rand(4));
    border(alpha(W,.65f),4,.94f);break;
   case DIVER:
    ring(shade,120,120,101,29);ring(BRASS,120,120,102,18);ring(hi,120,120,92,4);
    for(int i=0;i<8;i++)ball(lo,120+102*cos(TAU*i/8),120+102*sin(TAU*i/8),6);
    int ticks=12+Math.round(fine*36);
    for(int i=0;i<ticks;i++){int t=save();c.rotate(360f*i/ticks,120,120);line(edge,3,120,36,120,41+(i%3==0?6:0));restore(t);}
    break;
   case REEF:
    for(int j=0;j<3;j++){
     int t=save();if(j==0)c.scale(-1,1,120,120);if(j==2)c.rotate(60,120,120);
     int col=j==0?ROSE:j==1?0xffff945f:TEAL;
     curve(col,15,57,242,58,206,28,198,42,132);
     curve(col,10,42,188,22,174,25,164,18,155);
     curve(col,11,44,166,66,160,56,144,65,139);restore(t);
    }
    for(int i=0;i<4+fine*18;i++)ring(alpha(W,.78f),20+rand(200),18+rand(54),3+rand(6),2);break;
   case WHALE:
    Path tail=new Path();tail.moveTo(144,88);tail.cubicTo(162,40,110,70,104,23);
    tail.quadTo(152,20,168,49);tail.quadTo(186,19,228,27);
    tail.cubicTo(214,73,175,44,170,95);tail.close();fill(tail,edge);
    for(int i=0;i<3;i++)for(int x=-35;x<265;x+=99){
     float y=181+i*18,h=10+29*fine;curve(i==1?ICEBLUE:edge,8,x,y,x+30,y-h,x+63,y+h,x+99,y);
    }break;
  }
 }

 private void robot(){
  padded(.74f);border(alpha(edge,.8f),4,.91f);
  switch(f){
   case BOT:
    box(shade,64,59,176,84,16);
    for(int x:new int[]{94,146}){
     glow(alpha(ICEBLUE,.3f+.65f*fine),x,72,8+fine*19);
     box(mix(hi,ICEBLUE,fine),x-5,63,x+5,80,5);
    }
    for(int i=0;i<5;i++)box(edge,93+i*12,199,100+i*12,210,3);break;
   case GEARBOT:
    for(int x:new int[]{46,194}){
     int t=save();c.translate(x,x);int n=7+Math.round(10*fine);
     for(int i=0;i<n;i++){c.rotate(360f/n);box(BRASS,-65f/n,-47,65f/n,-28,2);}
     ring(metal,0,0,30,14);ring(edge,0,0,19,3);ball(metal,0,0,12);restore(t);
    }break;
   case NEONBOT:
    for(int i=0;i<4;i++){
     int t=save();c.rotate(i*90,120,120);
     poly(shade,7,7,100,7,69,29,49,30,30,49,29,69,7,100);
     poly(hi,11,11,76,11,62,19,43,19,19,43,19,62,11,76);
     glow(ICEBLUE,32,32,21);ball(ICEBLUE,32,32,6);
     for(int j=0;j<2+6*fine;j++)line(ICEBLUE,5,80+j*11,34,85+j*11,24);
     restore(t);
    }break;
   case DRONE:
    box(shade,66,62,174,86,12);ball(ICEBLUE,120,74,11);
    for(int x:new int[]{85,155})dot(RED,x,74,5);
    for(int i=0;i<3;i++)line(shade,4,92+i*6,195+6*i,148-i*6,195+6*i);
    break;
  }
 }
 private void blossom(float x,float y,float a){
  int t=save();c.translate(x,y);c.scale(a,a);c.rotate(x*3);
  for(int k=0;k<5;k++){
   c.rotate(72);oval(ROSE,0,-11,9,13);oval(0xffffc7df,0,-13,8,12);
  }
  dot(BRASS,0,0,6);restore(t);
 }
 private void maple(float x,float y,float a,int col){
  int t=save();c.translate(x,y);c.rotate(y-20);c.scale(a,a);
  poly(col,0,-34,8,-14,16,-20,13,-4,30,-13,26,0,33,2,12,15,17,22,0,18,-17,22,-12,15,-33,2,-26,0,-30,-13,-13,-4,-16,-20,-8,-14);
  line(CREAM,2,0,-18,0,32);restore(t);
 }
 private void season(){
  switch(f){
   case SPRING:
    curve(0xff5e354d,7,0,80,24,34,70,17,160,17);
    for(int i=0;i<5;i++)blossom(23+i*26,66-i*10+7*cos(i*3),.9f-.07f*i);
    for(int i=0;i<3+17*fine;i++)oval(i%2==0?0xffffb0ce:ROSE,25+rand(194),160+rand(63),5,9);
    blossom(185,191,1.15f);blossom(150,211,.68f);break;
   case SUMMER:
    int count=8+Math.round(14*fine);
    for(int i=0;i<count;i++){
     int t=save();c.rotate(360f*i/count,174,48);line(CREAM,5,174,12,174,2);restore(t);
    }
    round(174,48,29,0xfffff4b0,0xffff841e);
    oval(W,60,52,42,9);dot(W,51,44,16);dot(W,75,42,13);
    for(int i=0;i<7;i++)leaf(8,233,108-i*7,12,i*14-10,i%2==0?TEAL:0xff11786f,CREAM);
    break;
   case AUTUMN:
    oval(0xffb94325,68,246,182,57);oval(0xffffae42,215,243,126,49);
    for(int i=0;i<3+fine*12;i++)maple(15+rand(220),26+rand(185),.25f+rand(.2f),i%2==0?BRASS:RED);
    maple(63,50,1,RED);maple(181,186,1.12f,0xffe9571d);maple(204,67,.52f,BRASS);break;
   case WINTER:
    for(int i=0;i<12+fine*58;i++)dot(W,rand(240),rand(224),1+rand(3.2f));
    for(int x:new int[]{42,61,195})for(int i=0;i<3;i++){
     int y=145+i*17+(x==61?12:0);poly(0xff136071,x,y,x-16,y+34,x+16,y+34);
     poly(W,x,y,x-11,y+20,x+11,y+20);
    }
    box(0xffad4f35,132,186,181,221,2);poly(0xffff9762,122,190,155,165,189,190);
    line(W,7,122,190,155,165);line(W,7,155,165,189,190);box(BRASS,147,190,163,208,2);
    oval(W,105,236,150,31);break;
  }
 }
}

