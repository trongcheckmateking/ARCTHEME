package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Character silhouettes with a clear, recessed zone reserved for the app mark. */
final class PetArt extends Atelier {
 private static final int COCOA=0xff392029, BLUSH=0xffff8d98;
 private final int coat,face;
 PetArt(GlassStyle style,Canvas canvas){
  super(style,canvas);
  coat=mix(mid,lo,.36f);
  face=lightMark?mix(base,W,.09f):mix(hi,CREAM,.62f);
 }
 private void eye(float x,float y,float radius){
  dot(alpha(W,.69f),x,y,radius+1.75f);
  round(x,y,radius,0xff5e3c38,K);
  dot(W,x-radius*.29f,y-radius*.36f,radius*.295f);
  dot(alpha(W,.75f),x+radius*.38f,y+radius*.44f,radius*.115f);
 }
 private void ears(int side){
  int save=save();c.scale(side,1,120,120);
  switch(f){
   case BUN:
    c.rotate(15,162,59);
    oval(shade,162,54,22,52);oval(hi,162,54,20,50);
    oval(mix(BLUSH,hi,.25f),162,60,10,25+17*fine);break;
   case SHIBA:case CALICO:{
    Path q=new Path();q.moveTo(139,61);q.cubicTo(157,33,195,2,204,15);
    q.quadTo(216,41,208,110);q.close();
    fill(q,f==CALICO?(side==1?COCOA:0xffdf7937):lo);stroke(q,alpha(K,.4f),2);
    poly(0xffffac9b,158,62,199,25,197,89);break;
   }
   case OTTER:case CUB:
    round(180,53,30,hi,shade);dot(mix(BLUSH,shade,.42f),180,53,19);
    if(f==CUB)arc(COCOA,8,180,53,26,26,179,190);
    break;
   case FROG:round(172,62,44,hi,lo);break;
   case PUFFIN:{
    float w=15+fine*14;c.rotate(19,199,149);oval(shade,199,149,w,56);
    oval(coat,196,143,w*.79f,48);restore(save);
    oval(0xffffaa31,120+side*38,215,28,15);return;
   }
   case AXO:
    for(int i=-1;i<=1;i++){
     int st=save();c.rotate(i*40,184,117);
     float h=8+6*fine;
     for(int m=0;m<5;m++)for(int a:new int[]{1,-1})
      line(mix(BLUSH,hi,.36f),4,195+m*6,117,201+m*6,117+a*(h-m));
     line(0xffdf5488,10,182,117,227,117);line(0xffffa7d9,3,183,115,225,115);
     restore(st);
    }break;
  }
  restore(save);
 }
 @Override void under(){ears(-1);ears(1);}
 @Override void decorate(){
  int y=f==BUN?93:f==FROG?63:f==AXO?85:81;
  if(f==PUFFIN){
   dot(0xff142442,120,120,171);
   oval(face,87,104,45,52);oval(face,153,104,45,52);
   oval(lightMark?base:hi,120,173,76,66);
  }else if(f==CALICO){
   dot(0xffd5712f,60,38,51);dot(COCOA,183,47,50);
   dot(0xffca7034,211,172,33);dot(COCOA,14,203,39);
  }else if(f==CUB){
   for(int i=-1;i<=1;i++){
    int x=120+i*32;poly(COCOA,x-12,42,x+12,42,x,52+(i==0?22:13)*fine);
   }
   for(int s:new int[]{-1,1})for(int i=0;i<3;i++){
    int x=120+s*108,t=86+i*30;float h=3+fine*10;
    poly(COCOA,x,t-h,x,t+h,x-s*41,t+5);
   }
  }else if(f==FROG){
   for(int i=0;i<4+22*fine;i++)dot(alpha(shade,.37f),rand(240),rand(240),2+rand(7));
  }else if(f==SHIBA){
   for(int s:new int[]{-1,1}){
    oval(CREAM,120+s*40,63,11,5);oval(CREAM,120+s*79,112,41,15);
   }
  }
  if(f!=PUFFIN&&f!=FROG){
   oval(face,120,165,74,75);grain(980,1.45f,.18f);
  }
  padded(.69f);quiet(77,.56f);
  for(int s:new int[]{-1,1}){
   int x=120+s*(f==FROG?52:f==AXO?37:40);
   if(f==FROG)continue;
   eye(x,y,f==BUN?9:11);
   oval(alpha(BLUSH,.82f),x+s*15,y+14,11,5);
   if(f==CALICO)for(int m=-1;m<=1;m++)line(COCOA,2.5f,x+s*14,y+12+m*5,x+s*(23+28*fine),y+12+m*12);
  }
  if(f==PUFFIN){
   poly(0xffff9828,102,94,120,86,138,94,120,109);
   line(0xffe8781a,2,106,95,134,95);
  }else if(f==FROG||f==AXO){
   float t=f==FROG?85:96;
   curve(COCOA,4.5f,103,t,109,t+12,131,t+12,137,t);
  }else{
   if(f==OTTER||f==SHIBA||f==CUB)oval(CREAM,120,y+12,27,18);
   oval(f==BUN?0xffb45268:COCOA,120,y+6,f==BUN?6:9,5.8f);
   for(int s:new int[]{-1,1})curve(COCOA,3,120,y+8,120,y+16,120+s*9,y+19,120+s*13,y+14);
  }
 }
 @Override void over(){
  if(f==FROG){
   for(int s:new int[]{-1,1}){
    int x=120+s*52;dot(0xfffff5d2,x,61,29);eye(x,61,19);
    oval(BLUSH,120+s*68,97,14,6);
   }
  }else if(f==OTTER){
   for(int s:new int[]{-1,1}){
    float x=120+s*65;round(x,163,10+fine*11,hi,shade);
    for(int m=-1;m<=1;m++)dot(alpha(shade,.6f),x+m*6,158,2.1f);
   }
  }else if(f==SHIBA){
   poly(0xffb72c3f,52,191,120,214,188,191,131,227,106,225);
   poly(0xfffa4a41,120,215,116,234,110+40*fine,232,136,211);
   ball(GOLD,120,218,9);
  }else if(f==CALICO){
   int st=save();c.rotate(17,180,49);
   poly(0xfff34652,181,51,154,36,154,66,181,51,207,36,207,66);
   ball(GOLD,181,51,8);restore(st);
  }
 }
}
