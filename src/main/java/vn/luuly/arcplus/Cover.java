package vn.luuly.arcplus;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Accent backdrops for the in-app samples only. */
final class Cover extends Drawable {
 private final int kind;
 private final float radius;
 private final int accent;
 private final boolean bright;
 private final Paint p=new Paint(3);
 private final Path path=new Path();
 private final Shader bg,blob,beam;
 private Cover(GlassStyle s,float r,boolean bright){
  kind=Themes.family(s);radius=r;this.bright=bright;
  accent=kind==Themes.NEON&&s.tint!=null?s.tint:Palette.mix(Themes.all[kind].accent,s.top(),.38f);
  int paper=bright?0xffecf2fa:0xff070916;
  int lo=Palette.mix(accent,paper,bright?.5f:.83f),hi=Palette.mix(accent,paper,bright?.82f:.68f);
  bg=new LinearGradient(0,0,380,180,new int[]{paper,lo,hi},null,Shader.TileMode.CLAMP);
  blob=new RadialGradient(303,94,151,Finish.alpha(accent,bright?.41f:.38f),0,Shader.TileMode.CLAMP);
  beam=new LinearGradient(21,0,376,50,Finish.alpha(accent,.13f),Finish.alpha(accent,.44f),Shader.TileMode.CLAMP);
 }
 static Drawable of(GlassStyle s,float radius,boolean bright){
  return Themes.isGlass(s)?new Light(s,radius,bright):new Cover(s,radius,bright);
 }
 @Override public void draw(Canvas c){
  Rect b=getBounds();if(b.isEmpty())return;
  int state=c.save();p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);p.setShader(bg);
  path.reset();path.addRoundRect(new RectF(b),radius,radius,Path.Direction.CW);c.clipPath(path);
  c.translate(b.left,b.top);c.scale(b.width()/400f,b.height()/210f);
  c.drawRect(0,0,400,210,p);p.setShader(blob);c.drawRect(0,0,400,210,p);p.setShader(beam);
  p.setStrokeWidth(1.5f);
  switch(kind){
   case Themes.CLAY:
    c.drawCircle(365,193,84,p);c.drawCircle(78,0,48,p);p.setColor(0x25ffffff);p.setShader(null);c.drawCircle(36,155,23,p);break;
   case Themes.NEON:
    p.setStyle(Paint.Style.STROKE);for(int j=0;j<9;j++)c.drawLine(155+44*j,-5,-16+44*j,215,p);
    for(int i=0;i<5;i++)c.drawLine(155,40*i,400,40*i,p);break;
   case Themes.PAPER:
    c.rotate(-22,200,120);c.drawRect(-50,55,470,144,p);c.drawRect(-50,150,500,182,p);break;
   case Themes.INK:
    p.setStyle(Paint.Style.STROKE);c.drawCircle(316,93,99,p);c.drawCircle(316,93,126,p);break;
   case Themes.PIXEL:
    for(int i=0;i<18;i++){int x=((i*11+6)%20)*20,y=20*((i*7+1)%11);c.drawRect(x,y,x+19,y+19,p);}break;
   case Themes.METAL:
    c.rotate(-24,200,110);for(int i=0;i<16;i++)c.drawLine(25*i,-120,25*i,300,p);break;
   case Themes.STICKER:
    for(int i=0;i<14;i++)for(int j=0;j<7;j++)c.drawCircle(i*32,(j+.5f*(i%2))*32,3.4f,p);break;
   default:
    p.setAlpha(112);
    if(kind>=Atlas.CLOISON){
     CollectionCover.draw(c,p,kind);
    }else if(kind==Atlas.FLUTE||kind==Atlas.KEYCAP){
     for(int j=0;j<20;j++)c.drawRoundRect(j*23,-5,j*23+10,220,4,4,p);
    }else if(kind==Atlas.LOTUS){
     for(int j=0;j<14;j++){c.rotate(360f/14,300,123);c.drawOval(274,-4,326,117,p);}
    }else if(kind==Atlas.METEOR){
     for(int j=0;j<45;j++)c.drawCircle(j*253%400,j*121%210,j%4+1,p);
    }else if(kind==Atlas.LANTERN){
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.1f);
     for(int n=-5;n<6;n++)c.drawOval(278-19*Math.abs(n),-29,278+19*Math.abs(n),239,p);
    }else if(kind==Atlas.BAMBOO){
     p.setStrokeWidth(6);
     for(int n=-210;n<620;n+=36){c.drawLine(n,0,n+210,210,p);c.drawLine(n,0,n-210,210,p);}
    }else if(kind==Atlas.VINYL){
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);
     for(int n=54;n<182;n+=7)c.drawCircle(339,145,n,p);
    }else if(kind==Atlas.NACRE){
     c.translate(299,121);
     for(int j=0;j<26;j++){
      c.rotate(360f/26);c.drawRect(93,-8,147,10,p);
     }
    }else if(Atlas.in(kind,1)){
     c.drawCircle(373,192,85,p);c.drawCircle(97,-5,48,p);
     c.drawCircle(341,33,19,p);c.drawCircle(39,163,12,p);
    }else if(Atlas.in(kind,2)||Atlas.in(kind,3)){
     c.rotate(-27,200,105);c.drawRect(296,-120,337,310,p);c.drawRect(347,-120,354,310,p);
    }else if(Atlas.in(kind,6)){
     p.setStyle(Paint.Style.STROKE);for(int j=0;j<8;j++)c.drawCircle(317,192,18+j*16,p);
    }else{
     p.setStyle(Paint.Style.STROKE);c.drawCircle(370,225,175,p);c.drawCircle(370,225,132,p);
    }
  }
  c.restoreToCount(state);p.setShader(null);p.setStyle(Paint.Style.STROKE);
  p.setColor(0x25ffffff);p.setStrokeWidth(2);c.drawPath(path,p);
 }
 @Override public void setAlpha(int a){}@Override public void setColorFilter(ColorFilter f){}
 @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
