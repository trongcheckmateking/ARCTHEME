package vn.luuly.arcplus;

import android.graphics.*;
import android.util.LruCache;
import java.util.Random;
import static vn.luuly.arcplus.Themes.*;

/** Non-glass artwork. Each background is reusable across logos of the same finish. */
final class Finish {
 private static final LruCache<String,Bitmap> cache=new LruCache<>(14);
 static void trim(){cache.evictAll();}
 static int alpha(int color,float n){return (color&0xffffff)|(GlassStyle.clamp(Math.round(n*255),0,255)<<24);}
 static Bitmap empty(){return Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);}
 static float x(int a){return (float)Math.cos(Math.toRadians(a-270));}
 static float y(int a){return (float)Math.sin(Math.toRadians(a-270));}
 static Shader gradient(GlassStyle g){
  int angle=g.direction==-1?g.angle:g.direction;
  float dx=127*x(angle),dy=127*y(angle);
  return new LinearGradient(120+dx,120+dy,120-dx,120-dy,g.colors(),new float[]{0,.01f*g.stop,1},Shader.TileMode.CLAMP);
 }
 static Shader lighting(GlassStyle g,int high,int low){
  float dx=x(g.angle)*120,dy=y(g.angle)*120;
  return new LinearGradient(120+dx,120+dy,120-dx,120-dy,high,low,Shader.TileMode.CLAMP);
 }
 static void stroke(Canvas c,Path path,Paint p,Shader shader,int color,float width,float scale){
  if(width<=0)return;
  p.setShader(shader);p.setColor(color);p.setStyle(Paint.Style.STROKE);
  p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(width);
  int state=c.save();c.scale(scale,scale,120,120);c.drawPath(path,p);c.restoreToCount(state);
  p.setShader(null);p.setStyle(Paint.Style.FILL);
 }
 static Bitmap base(GlassStyle g){
  int group=family(g);
  String key=g.material+"|"+g.curve+"|"+g.light+"|"+g.depth+"|"+g.angle+"|"+g.first+"|"+g.last+"|"+g.middle+
    "|"+g.direction+"|"+g.stop+"|"+g.opacity+"|"+g.prism+"|"+g.rim+"|"+g.tint;
  Bitmap plate=cache.get(key);if(plate!=null)return plate;
  if(group>=8){plate=Surface.make(g);cache.put(key,plate);return plate;}
  plate=empty();Canvas c=new Canvas(plate);Paint p=new Paint(3);
  float depth=g.depth*.01f,shine=g.light*.01f,rim=g.rim*.01f,fine=g.prism*.01f;
  if(group==PIXEL)pixelPlate(c,g);
  else if(group!=STICKER){
   Path path=Lens.shape(g.curve);
   int clip=c.save();c.clipPath(path);
   p.setShader(gradient(g));c.drawRect(0,0,240,240,p);p.setShader(null);
   int glow=g.tint==null?0xff49fdff:g.tint;
   switch(group){
    case CLAY:{
     Shader soft=lighting(g,alpha(0xffffff,.55f*shine),alpha(0x22123d,.36f));
     // Graduated bevel and a soft pool of bounced light on the lower edge.
     for(int k=11;k>=1;k--)stroke(c,path,p,soft,alpha(0xffffff,(12-k)*depth*.071f),5+k*(3+3*fine),1);
     float tx=120+70*x(g.angle),ty=120+70*y(g.angle);
     p.setShader(new RadialGradient(tx,ty,151,alpha(0xffffff,.36f*shine),0x00ffffff,Shader.TileMode.CLAMP));
     c.drawPath(path,p);p.setShader(null);
     stroke(c,path,p,soft,alpha(0xffffff,.74f),6*rim,.976f);
     break;
    }
    case NEON:{
     p.setShader(new RadialGradient(120,120,118,alpha(glow,.075f*shine),0,Shader.TileMode.CLAMP));
     c.drawPath(path,p);p.setShader(null);
     if(rim>0){
      for(int k=8;k>0;k--)stroke(c,path,p,null,alpha(glow,(9-k)*.004f*shine*depth),k*6*rim,.966f);
      stroke(c,path,p,lighting(g,alpha(glow,.93f*shine),alpha(glow,.35f*shine)),Color.WHITE,3.1f*rim,.962f);
     }
     break;
    }
    case PAPER:{
     int state=c.save();c.rotate(g.angle-135,120,120);
     for(int k=0;k<3;k++){
      int h=63+52*k;
      Path sheet=new Path();sheet.moveTo(-85,h+28);sheet.cubicTo(20,h+148,129,h-119,332,h-16);sheet.lineTo(320,350);sheet.lineTo(-90,350);sheet.close();
      int color=Palette.mix(g.top(),g.bottom(),.33f*(k+1));
      if(k==1&&g.middle!=0)color=g.middle;
      p.setShadowLayer(2+10*depth,-1,-1-5*depth,alpha(0x220d1d,.36f*depth));
      p.setColor(color);c.drawPath(sheet,p);p.clearShadowLayer();
      stroke(c,sheet,p,null,alpha(0xffffff,.49f*shine),1.65f*rim,1);
     }
     c.restoreToCount(state);
     Path fold=new Path();float d=39+22*depth;
     fold.moveTo(233-d,7+d);fold.lineTo(233,7+d);fold.lineTo(233-d,7);fold.close();
     p.setColor(Palette.mix(g.top(),0xfff7ed,.57f));p.setShadowLayer(9,-2,5,0x460e1022);c.drawPath(fold,p);p.clearShadowLayer();
     Path corner=new Path();corner.moveTo(233-d,7);corner.lineTo(233,7);corner.lineTo(233,7+d);corner.close();
     p.setColor(Palette.mix(g.bottom(),0xff182031,.28f));c.drawPath(corner,p);
     Random r=new Random(33);
     for(int j=0;j<1100;j++){
      p.setColor(alpha(j%2==0?0x331112:0xffffff,.17f*fine));float a=6+r.nextInt(228),b=6+r.nextInt(228);
      c.drawRect(a,b,a+1+r.nextFloat()*2,b+1,p);
     }
     stroke(c,path,p,null,alpha(0xffffff,.56f*shine),3*rim,.991f);break;
    }
    case METAL:{
     float dx=x(g.angle)*132,dy=y(g.angle)*132;
     Shader sheen=new LinearGradient(120+dx,120+dy,120-dx,120-dy,
      new int[]{0x94ffffff,0x40142c4f,0x4f161d34,0x8affffff,0x27ffffff,0x75111b28,0x9cf7fbff,0x5c0f2337},
      new float[]{0,.08f,.19f,.37f,.47f,.72f,.9f,1},Shader.TileMode.CLAMP);
     p.setShader(sheen);p.setAlpha(Math.min(255,Math.round(shine*200)));c.drawPath(path,p);p.setShader(null);
     Random r=new Random(950);int state=c.save();c.rotate(g.angle-135,120,120);
     p.setStrokeWidth(.9f);
     for(int j=0;j<700;j++){
      p.setColor(alpha(j%2==0?0x091425:0xffffff,fine*.21f*r.nextFloat()));float u=r.nextInt(360)-60,v=r.nextInt(360)-60;
      c.drawLine(u-75,v,u+75,v,p);
     }
     c.restoreToCount(state);
     stroke(c,path,p,sheen,Color.WHITE,10*rim,.97f);
     stroke(c,path,p,lighting(g,0xfff5fbff,0xba091626),Color.WHITE,3.5f*rim,.978f);
     stroke(c,path,p,lighting(g,0x9b14213d,0xaff5ffff),Color.WHITE,2*rim,.929f);
     break;
    }
    case INK:stroke(c,path,p,null,alpha(g.tint==null?0xffffffff:g.tint,.72f),3.25f*rim,.944f);break;
   }
   c.restoreToCount(clip);
  }
  cache.put(key,plate);return plate;
 }
 private static boolean inside(int x,int y,int r){
  if(x<1||x>28||y<1||y>28)return false;
  int dx=Math.max(0,Math.abs(2*x-29)-27+2*r),dy=Math.max(0,Math.abs(2*y-29)-27+2*r);
  return dx*dx+dy*dy<=4*r*r;
 }
 static void pixelPlate(Canvas c,GlassStyle g){
  Paint p=new Paint();int r=2+g.curve;
  p.setShader(gradient(g));float dx=x(g.angle),dy=y(g.angle);
  int thick=g.rim>130?2:1;
  for(int i=1;i<=28;i++)for(int j=1;j<=28;j++)if(inside(i,j,r)){
   int a=i*8,b=j*8;p.setColor(Color.WHITE);
   c.drawRect(a,b,a+8,b+8,p);Shader s=p.getShader();p.setShader(null);
   if(g.rim>0&&(!inside(i-thick,j,r)||!inside(i+thick,j,r)||!inside(i,j-thick,r)||!inside(i,j+thick,r)))
     p.setColor(alpha(0x100d31,.69f*Math.min(1,g.rim*.013f)));
   else if(!inside(i+Math.round(2.5f*dx),j+Math.round(2.5f*dy),r))
     p.setColor(alpha(0xffffff,g.light*.0031f));
   else if(!inside(i-Math.round((2+.037f*g.depth)*dx),j-Math.round((2+.037f*g.depth)*dy),r))
     p.setColor(alpha(0x170c31,g.depth*.0064f));
   else p.setColor((i+j)%2==0?0x08ffffff:0x080f0834);
   c.drawRect(a,b,a+8,b+8,p);p.setShader(s);
  }
 }

 static void ink(Canvas c,Bitmap b,float dx,float dy,int color){
  Paint p=new Paint(3);p.setColorFilter(new PorterDuffColorFilter(color,PorterDuff.Mode.SRC_IN));
  c.drawBitmap(b,null,new RectF(dx,dy,240+dx,240+dy),p);
 }
 static void haze(Canvas c,Bitmap source,float x,float y,int color,float width){
  if(width<.1f||Color.alpha(color)==0)return;
  Paint soft=new Paint(3);soft.setMaskFilter(new BlurMaskFilter(width,BlurMaskFilter.Blur.NORMAL));
  int[] offset=new int[2];Bitmap mask=source.extractAlpha(soft,offset);
  Paint p=new Paint(3);p.setColor(color);float l=x+offset[0],t=y+offset[1];
  c.drawBitmap(mask,null,new RectF(l,t,l+mask.getWidth(),t+mask.getHeight()),p);mask.recycle();
 }
 /** Circular dilatation of an alpha silhouette, including disconnected letters. */
 private static Bitmap stickerMask(Bitmap logo,int radius){
  int[] rgb=new int[57600];logo.getPixels(rgb,0,240,0,0,240,240);
  int[] dist=new int[57600];int max=1024;
  for(int i=0;i<dist.length;i++){
   if((rgb[i]>>>24)>95){dist[i]=0;continue;}
   int n=max,col=i%240;
   if(col>0)n=Math.min(n,dist[i-1]+3);
   if(i>=240){
    n=Math.min(n,dist[i-240]+3);
    if(col>0)n=Math.min(n,dist[i-241]+4);
    if(col<239)n=Math.min(n,dist[i-239]+4);
   }
   dist[i]=n;
  }
  for(int i=dist.length-1;i>=0;i--){
   int n=dist[i],col=i%240;
   if(col<239)n=Math.min(n,dist[i+1]+3);
   if(i<dist.length-240){
    n=Math.min(n,dist[i+240]+3);
    if(col>0)n=Math.min(n,dist[i+239]+4);
    if(col<239)n=Math.min(n,dist[i+241]+4);
   }
   dist[i]=n;rgb[i]=alpha(0xffffff,radius+.6f-n/3f);
  }
  Bitmap result=empty();result.setPixels(rgb,0,240,0,0,240,240);return result;
 }
 private static void sticker(Canvas c,Bitmap glyph,GlassStyle g,float dx,float dy){
  int width=Math.round(g.rim*.094f),nib=Math.round(g.prism*.044f);
  if(width+nib>0){
   Bitmap b=stickerMask(glyph,width+nib);
   if(g.shadow>0){
    haze(c,b,dx*5,dy*6,alpha(0x03101c,g.shadow*.0045f),6);
    ink(c,b,dx*(1+g.depth*.083f),dy*(1+g.depth*.083f),alpha(0x141020,g.shadow*.0076f));
   }
   if(width>0){
    Paint p=new Paint(3);p.setShader(gradient(g));p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
    new Canvas(b).drawRect(0,0,240,240,p);p.reset();p.setAlpha(Math.round(2.55f*g.opacity));
    c.drawBitmap(b,null,new Rect(0,0,240,240),p);
   }
   b.recycle();
   if(nib>0){
    Bitmap line=stickerMask(glyph,nib);ink(c,line,0,0,0xff111626);line.recycle();
   }
  }
 }
 private static Bitmap pixelLogo(Bitmap logo,GlassStyle g){
  int cells=50-Math.round(.29f*g.prism);
  Bitmap small=Bitmap.createScaledBitmap(logo,cells,cells,true);
  int[] buf=new int[cells*cells];small.getPixels(buf,0,cells,0,0,cells,cells);
  for(int i=0;i<buf.length;i++){
   int alpha=buf[i]>>>24;
   if(alpha<87)buf[i]=0;
   else buf[i]=(buf[i]&0x00ffffff)|(Math.max(160,alpha)<<24);
  }
  small.setPixels(buf,0,cells,0,0,cells,cells);
  Bitmap out=Bitmap.createScaledBitmap(small,240,240,false);small.recycle();return out;
 }
 static Bitmap render(Bitmap mark,GlassStyle g,boolean phone){
  int f=family(g);if(f>=8)return Surface.compose(mark,g,phone);Bitmap out=empty();Canvas c=new Canvas(out);
  Rect frame=new Rect(0,0,240,240);Paint p=new Paint(3);
  if(f!=STICKER){
   p.setAlpha(Math.round(2.55f*g.opacity));c.drawBitmap(base(g),null,frame,p);p.setAlpha(255);
   c.clipPath(Lens.shape(g.curve));
  }
  Bitmap glyph=empty();Canvas layer=new Canvas(glyph);
  Bitmap tone=g.tint==null?mark:Art.tone(mark,g.tint,true);
  float limit=(phone?106:120)*g.size*.01f;
  if(f==STICKER)limit*=.92f;
  layer.translate(g.x,g.y);layer.rotate(g.rotation,120,120);
  layer.drawBitmap(tone,null,new RectF(120-limit,120-limit,120+limit,120+limit),p);
  if(tone!=mark)tone.recycle();
  float dx=-x(g.angle),dy=-y(g.angle),d=g.depth*.01f,shadow=g.shadow*.01f,shine=g.light*.01f;
  int hue=g.tint==null?0xff54faff:g.tint;
  switch(f){
   case CLAY:
    haze(c,glyph,dx*(6+6*d),dy*(6+6*d),alpha(0x210b32,.65f*shadow),5+7*g.prism*.01f);
    for(int k=Math.round(8*d);k>0;k--)ink(c,glyph,dx*k,dy*k,Palette.mix(hue,0xff1e113e,.12f+.039f*k));
    ink(c,glyph,-dx*1.5f,-dy*1.5f,alpha(0xffffff,.83f*shine));break;
   case NEON:
    haze(c,glyph,0,0,alpha(hue,.88f*d*shine),28);
    haze(c,glyph,0,0,alpha(hue,d*shine),9.5f);
    if(shadow>0)haze(c,glyph,0,0,alpha(hue,.9f*shadow),4);
    break;
   case PAPER:
    haze(c,glyph,dx*(3+7*d),dy*(3+7*d),alpha(0x281422,.86f*shadow),4);
    ink(c,glyph,dx*2,dy*2,alpha(0x583722,.56f*shadow));break;
   case METAL:
    ink(c,glyph,dx*(1+3*d),dy*(1+3*d),alpha(0xffffff,shadow*.89f));
    ink(c,glyph,-dx*(1+3*d),-dy*(1+3*d),alpha(0x080d17,shadow*.84f));break;
   case STICKER:sticker(c,glyph,g,dx,dy);break;
   case PIXEL:
    Bitmap raw=glyph;glyph=pixelLogo(raw,g);raw.recycle();
    int step=240/(50-Math.round(.29f*g.prism));
    ink(c,glyph,Math.signum(dx)*step,Math.signum(dy)*step,alpha(0x110e33,.9f*shadow));p.setFilterBitmap(false);break;
   case INK:haze(c,glyph,0,5,alpha(0x000000,shadow*.56f),6);break;
  }
  c.drawBitmap(glyph,null,frame,p);
  if(f==NEON&&g.prism>0)ink(c,glyph,0,0,alpha(0xffffff,.0048f*g.prism*shine));
  glyph.recycle();return out;
 }
}
