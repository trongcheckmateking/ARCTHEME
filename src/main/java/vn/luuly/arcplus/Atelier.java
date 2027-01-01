package vn.luuly.arcplus;

import android.graphics.*;
import static vn.luuly.arcplus.Atlas.*;
import static vn.luuly.arcplus.Finish.alpha;
import static vn.luuly.arcplus.Palette.mix;

/** Shared drawing tools for the illustrated collections, in a 240-unit artboard. */
abstract class Atelier extends Surface {
 static final int BRASS=0xffffd38a,TEAL=0xff22b9ac,RED=0xffe64032,CREAM=0xfffff0d1;
 final int mid,base,edge,metal,shade;
 final boolean lightMark;
 Atelier(GlassStyle g,Canvas cv){
  super(g,cv);path.set(outline(g));
  mid=mix(hi,lo,.5f);lightMark=Color.luminance(ink)>.34f;
  base=lightMark?mix(mid,K,.27f):mix(mid,W,.28f);
  edge=lightMark?mix(hi,W,.69f):mix(lo,K,.61f);
  metal=mix(BRASS,edge,lightMark?.13f:.4f);
  shade=mix(lo,K,.6f);
 }
 static int lift(int family){
  switch(family){
   case NONLA:return 23;
   case HOIAN:return 9;
   case TERRACE:return -10;
   case PHIN:return 7;
   case PAW:return 27;
   case WOOLLY:case PLUSH:return 19;
   case ROCKET:return -5;
   case PIANOKEY:return -10;
   case RIBBON:return 21;
   case BALLOON:return -17;
   case MATCHA:return 15;
   case BITCASTLE:return 17;
   case JELLYFISH:return -18;
   case BOT:case DRONE:return 24;
   case BUN:return 49;
   case SHIBA:case CALICO:case CUB:return 42;
   case PUFFIN:case OTTER:case AXO:return 44;
   case FROG:return 30;
   case BOBA:return 2;
   case POPICE:return -19;
   case FLAN:case BERRY:return 12;
   case WIZARD:return 43;
   case WYRM:return 34;
   case SHROOM:return 48;
   case WING:case PHOENIX:return 18;
   case PANDAGARDEN:return 44;
   case FAN:return -14;
   case PENDANT:return -3;
   case LION:return 30;
   case PALACE:return 14;
   case MAHJONG:return -9;
   case CASSETTE:return -24;
   case FLEECE:return 6;
   case SHELL:return -5;
   case POCKET:return -22;
   default:return 0;
  }
 }
 static Path outline(GlassStyle style){
  int family=Themes.family(style);
  Path path=new Path(Lens.shape(style.curve));
  float x=1,y=1,offset=0;
  switch(family){
   case NONLA:x=.88f;y=.74f;offset=24;break;
   case PHIN:x=.78f;y=.83f;offset=6;break;
   case PAW:x=.82f;y=.70f;offset=31;break;
   case WOOLLY:x=.79f;y=.72f;offset=14;break;
   case PLUSH:x=.87f;y=.82f;offset=17;break;
   case MOTH:x=.71f;y=.78f;break;
   case ASTRONAUT:x=.855f;y=.92f;break;
   case ROCKET:x=.73f;y=.78f;offset=-6;break;
   case ORBITAL:x=y=.73f;break;
   case HEADSET:x=.75f;y=.78f;offset=12;break;
   case SUNFLOWER:x=y=.71f;break;
   case CACTUS:x=.69f;y=.88f;break;
   case RIBBON:x=.91f;y=.77f;offset=23;break;
   case MATCHA:x=.89f;y=.76f;offset=13;break;
   case BALLOON:x=.84f;y=.78f;offset=-19;break;
   case BITCASTLE:x=.96f;y=.78f;offset=20;break;
   case JELLYFISH:x=.91f;y=.775f;offset=-19;break;
   case BOT:x=.815f;y=.76f;offset=23;break;
   case DRONE:x=.81f;y=.74f;offset=23;break;
   case SHIBA:case CALICO:case CUB:x=.896f;y=.80f;offset=18;break;
   case BUN:x=.833f;y=.715f;offset=31;break;
   case FROG:x=.94f;y=.755f;offset=20;break;
   case PUFFIN:case OTTER:x=.785f;y=.855f;offset=4;break;
   case AXO:x=.72f;y=.748f;offset=18;break;
   case BOBA:case FLAN:{
    boolean tea=family==BOBA;
    float a=tea?34:62,b=tea?61:15,t=tea?52:38,h=tea?230:210;
    float r=10+style.curve*2;
    path.reset();path.moveTo(a+r,t);path.lineTo(240-a-r,t);path.quadTo(240-a,t,240-a,t+r);
    path.lineTo(240-b,h-r);path.quadTo(240-b,h,240-b-r,h);
    path.lineTo(b+r,h);path.quadTo(b,h,b,h-r);path.lineTo(a,t+r);path.quadTo(a,t,a+r,t);path.close();
    return path;
   }
   case POPICE:x=.748f;y=.806f;offset=-21;break;
   case BERRY:{
    float k=style.curve*2;
    path.reset();path.moveTo(120,231);path.cubicTo(64,231,8-k,126,23,80);
    path.cubicTo(38,18,202,18,217,80);path.cubicTo(232+k,126,176,231,120,231);path.close();
    return path;
   }
   case TOAST:{
    float d=9+style.curve*3;
    path.reset();path.moveTo(29,88);path.cubicTo(-48,4,288,4,211,88);path.lineTo(211,225-d);
    path.quadTo(211,225,211-d,225);path.lineTo(29+d,225);path.quadTo(29,225,29,225-d);path.close();return path;
   }
   case WYRM:x=.78f;y=.75f;offset=23;break;
   case WIZARD:x=.76f;y=.63f;offset=40;break;
   case PRISM:{
    path.reset();int n=6+style.curve;
    for(int i=0;i<n;i++){double a=i*TAU/n-Math.PI*.5;
     float px=120+111*cos(a),py=120+113*sin(a);
     if(i==0)path.moveTo(px,py);else path.lineTo(px,py);
    }
    path.close();return path;
   }
   case PHOENIX:x=.745f;y=.728f;offset=26;break;
   case WING:x=y=.62f;offset=16;break;
   case FROST:x=y=.68f;break;
   case PORTAL:x=y=.91f;break;
   case SHROOM:x=.633f;y=.597f;offset=41;break;
   case PANDAGARDEN:x=.92f;y=.81f;offset=15;break;
   case LION:x=.92f;y=.79f;offset=22;break;
   case PENDANT:x=y=.855f;offset=-1;break;
   case KNOT:x=y=.777f;break;
   case FLEECE:x=.84f;y=.77f;offset=6;break;
   case SATURN:x=y=.795f;break;
   case CARPET:x=.96f;y=.87f;break;
   case CASSETTE:x=.99f;y=.84f;break;
   case FAN:{
    path.reset();
    path.moveTo(9,81);path.quadTo(117,-54,231,81);path.lineTo(133,213);path.quadTo(120,228,107,213);path.close();return path;
   }
   case SHELL:{
    path.reset();path.moveTo(80,211);path.cubicTo(75,195,4,153,9,98);
    path.cubicTo(12,0,219,-26,231,98);path.cubicTo(236,153,165,195,160,211);
    path.quadTo(120,233,80,211);path.close();return path;
   }
   default:return path;
  }
  Matrix m=new Matrix();m.setScale(x,y,120,120);m.postTranslate(0,offset);path.transform(m);return path;
 }
 @Override final void paintPlate(){
  under();
  mask(Finish.gradient(g));
  int st=save();c.clipPath(path);
  decorate();
  // Allow depth and light adjustments on even the flat print styles.
  wash(new RadialGradient(120+dx*58,120+dy*58,186,new int[]{
    alpha(W,.16f*shine),0x00ffffff,alpha(K,.38f*deep)},new float[]{0,.51f,1},Shader.TileMode.CLAMP),.86f);
  rim(4,.99f);restore(st);over();
 }
 abstract void decorate();
 void under(){}
 void over(){}
 void fill(Path q,int color){color(color);c.drawPath(q,p);}
 void round(float x,float y,float radius,int start,int end){
  color(W);p.setShader(new RadialGradient(x-radius*.29f,y-radius*.42f,radius*1.36f,start,end,Shader.TileMode.CLAMP));
  c.drawCircle(x,y,radius,p);p.setShader(null);
 }
 void border(int col,float w,float scale){
  if(rim==0)return;int st=save();c.scale(scale,scale,120,120+lift(f));
  stroke(path,col,w*rim);restore(st);
 }
 void quiet(float radius,float strength){
  int y=120+lift(f);
  wash(new RadialGradient(120,y,radius,new int[]{base,base,base&0xffffff},new float[]{0,.58f,1},Shader.TileMode.CLAMP),strength);
 }
 void ball(int col,float x,float y,float rad){
  dot(alpha(K,.34f),x,y+2,rad+1);
  round(x,y,rad,mix(col,W,.56f),mix(col,K,.57f));
  dot(alpha(W,.88f),x-rad*.28f,y-rad*.38f,.18f*rad);
 }
 void leaf(float x,float y,float length,float width,float angle,int body,int vein){
  int st=save();c.translate(x,y);c.rotate(angle);
  Path q=new Path();q.moveTo(0,0);q.quadTo(width,-length*.32f,0,-length);q.quadTo(-width,-length*.48f,0,0);
  fill(q,body);if(vein!=0)line(vein,1.55f,0,0,0,-length*.8f);restore(st);
 }
 void arc(int col,float width,float x,float y,float rx,float ry,float start,float sweep){
  color(col);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);
  c.drawArc(x-rx,y-ry,x+rx,y+ry,start,sweep,false,p);
 }
 void ray(int col,float width,float a,float inner,float outer){
  line(col,width,120+cos(a)*inner,120+sin(a)*inner,120+cos(a)*outer,120+sin(a)*outer);
 }
 void pearlRow(int color,int count,int rad,float size){
  for(int i=0;i<count;i++){
   float a=i*TAU/count;ball(color,120+rad*cos(a),120+rad*sin(a),size);
  }
 }
}
