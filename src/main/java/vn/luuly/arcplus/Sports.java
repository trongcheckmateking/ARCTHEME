package vn.luuly.arcplus;
import android.graphics.*;
import static vn.luuly.arcplus.Surface.*;
import static vn.luuly.arcplus.Finish.alpha;
final class Sports {
 static void paint(Surface s){
  int seam=alpha(K,.95f);
  switch(s.v){
   case 0:
    for(int i=0;i<6;i++){
     int n=s.save();s.c.rotate(i*60,120,120);
     s.poly(seam,82,0,158,0,146,28,120,42,94,28);
     s.line(seam,3,146,28,178,36);s.line(seam,3,94,28,62,36);
     s.line(0x75091325,2,120,41,119,50);
     s.restore(n);
    }
    break;
   case 1:
    s.line(seam,6,8,118,232,118);s.line(seam,6,120,0,120,240);
    for(int i=0;i<2;i++){
     int n=s.save();if(i==1)s.c.scale(-1,1,120,120);
     s.curve(seam,6,54,23,105,57,105,177,54,217);
     s.restore(n);
    }s.wash(new RadialGradient(120,120,101,new int[]{0xfff9a347,0xe8f9a045,0x00ec8f3a},new float[]{0,.56f,1},Shader.TileMode.CLAMP),1);break;
   case 2:
    for(int j=0;j<2;j++){
     int n=s.save();s.c.rotate(180*j+34,120,120);
     s.curve(0x53555c16,15,45,12,90,66,90,172,45,227);
     s.curve(0xfffcffff,11,45,12,90,66,90,172,45,227);
     s.restore(n);
    }break;
   case 3:
    for(int j=0;j<3;j++){
     int n=s.save();s.c.rotate(120*j,120,120);
     s.curve(0xff1062ba,26,-18,108,30,38,140,0,242,75);
     s.curve(0xffffba32,18,-9,130,45,51,178,23,256,119);
     s.restore(n);
    }break;
   case 4:
    for(int j=0;j<2;j++){
     int n=s.save();s.c.rotate(180*j+15,120,120);
     s.curve(0x99ab352b,2,36,9,65,59,70,170,36,231);
     for(int i=0;i<17;i++){
      float y=22+12.25f*i,x=60-(y-120)*(y-120)*.0021f;
      s.line(0xffab2724,3.6f,x-7,y-3,x,y+1);s.line(0xffba2923,3.6f,x,y+1,x+8,y-3);
     }s.restore(n);
    }break;
   case 5:
    s.dot(0xfffaf6e9,120,120,73);s.ring(0x9fbac9df,120,120,74,3);s.oval(0x8df9feff,84,32,30,7);break;
  }
  s.padded(1);s.grain(3300,1.85f,.25f);s.rim(4,.98f);
 }
}
