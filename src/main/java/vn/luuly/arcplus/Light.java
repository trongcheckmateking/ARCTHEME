package vn.luuly.arcplus;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** A bounded, pre-drawn preview backdrop. No service and no access to wallpaper. */
final class Light extends Drawable {
 private static final int[][] colors={
  {0xff0a1827,0xff076276,0xff8bffea,0xff2458de},{0xff0d0c2c,0xff5234c5,0xff9ab4ff,0xff02aecc},
  {0xff34475b,0xff8eafdc,0xffffffff,0xff819dce},{0xff240b21,0xffa52754,0xffffb262,0xffb13199},
  {0xff030815,0xff0f327c,0xff68e5ff,0xff2938ad},{0xff290f2c,0xff93246a,0xffffafcc,0xffa25cf7},
  {0xff143751,0xff358cd9,0xffc5ffea,0xff59e9cc},{0xff08091c,0xff332575,0xff98b0ff,0xff311d71},
  {0xff516681,0xff5da1db,0xffd2ffff,0xff9dc9dc},{0xff050d1b,0xff0e50a2,0xff7affea,0xff6233e4},
  {0xff1b486e,0xff3990aa,0xffa6fff9,0xff3984df},{0xff00171f,0xff05666b,0xff43f5d1,0xff1550cb}};
 private final int[] tones;
 private final float corner;
 private final boolean light;
 private final Path clip=new Path(),band=new Path();
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final RectF rect=new RectF();
 private final Shader[] shaders=new Shader[6];
 Light(int mode,float radius,boolean bright){this(GlassStyle.preset(mode),radius,bright);}
 Light(GlassStyle s,float radius,boolean bright){
  light=bright;corner=radius;
  if(s.custom()||!Themes.isGlass(s)){
    int a=s.swatch>=0?Palette.chip(s.swatch,0):s.top(),b=s.swatch>=0?Palette.chip(s.swatch,1):s.bottom();
    tones=new int[]{Palette.mix(a,0xff030310,.84f),Palette.mix(a,0xff10102b,.26f),Palette.mix(b,0xfff8ffff,.33f),Palette.mix(a,b,.3f)};
  }else tones=colors[s.material];
  int[] t=tones;
  shaders[0]=new LinearGradient(15,25,388,228,bright?new int[]{0xffbccce4,0xffeef8ff,Palette.mix(t[1],0xffcfecff,.55f)}:new int[]{t[0],Palette.mix(t[0],t[1],.22f),Palette.mix(t[0],t[3],.55f)},null,Shader.TileMode.CLAMP);
  shaders[1]=new RadialGradient(282,134,162,t[1],t[1]&0xffffff,Shader.TileMode.CLAMP);
  shaders[2]=new RadialGradient(43,222,129,t[3],t[3]&0xffffff,Shader.TileMode.CLAMP);
  shaders[3]=new LinearGradient(-10,184,406,57,new int[]{t[1],t[2],t[3],t[2],0xffffffff},new float[]{0,.28f,.54f,.82f,1},Shader.TileMode.CLAMP);
  shaders[4]=new LinearGradient(0,199,371,24,new int[]{t[2],t[3],t[1],t[2]},null,Shader.TileMode.CLAMP);
  shaders[5]=new LinearGradient(0,0,362,179,new int[]{0xa5ffffff,0x24ffffff,0x17ffffff,0x75c7f5ff},null,Shader.TileMode.CLAMP);
 }
 @Override protected void onBoundsChange(Rect r){rect.set(r);clip.reset();clip.addRoundRect(rect,corner,corner,Path.Direction.CW);}
 @Override public void draw(Canvas c){
  if(rect.isEmpty())return;
  int save=c.save();c.clipPath(clip);c.translate(rect.left,rect.top);c.scale(rect.width()/400f,rect.height()/210f);
  p.setStyle(Paint.Style.FILL);
  for(int i=0;i<3;i++){p.setShader(shaders[i]);p.setAlpha(i==0?255:light?73:182);c.drawRect(0,0,400,210,p);}
  p.setStyle(Paint.Style.STROKE);
  for(int j=1;j>=0;j--){
    p.setShader(shaders[3+j]);
    for(int k=10;k>=0;k--){
     float d=k*k*.59f;band.reset();
     if(j==0){band.moveTo(-82,193+d);band.cubicTo(89,250+d,58,105+d,204,116+d*.42f);band.cubicTo(383,131-d*.3f,296,19+d,460,-8);}
     else {band.moveTo(-43,99+d);band.cubicTo(22,248-d,177,112+d,248,146);band.cubicTo(355,197-d,390,73-d,443,88);}
     p.setStrokeWidth(k==0?1.2f:k*k*.50f+2);
     p.setAlpha((j==0?1:0)+(k==0?(j==0?184:108):j==0?50-3*k:29-2*k));c.drawPath(band,p);
    }
  }
  c.restoreToCount(save);
  p.setShader(new LinearGradient(0,0,rect.width(),rect.height(),new int[]{0x94e6faff,0x29ffffff,0x19ffffff,0x55c5eaff},null,Shader.TileMode.CLAMP));p.setAlpha(215);p.setStrokeWidth(2.5f);c.drawPath(clip,p);
 }
 public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 public void setAlpha(int a){}public void setColorFilter(ColorFilter cf){}
}
