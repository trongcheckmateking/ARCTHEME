package vn.luuly.arcplus;
import android.content.Context;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import java.io.*;

final class Art {
 private final Context c; private final Bitmap[] plates=new Bitmap[9];
 Art(Context c) throws IOException {this.c=c;plates[4]=read("plate.png");}
 Bitmap read(String path) throws IOException {try(InputStream in=c.getAssets().open(path)){Bitmap result=BitmapFactory.decodeStream(in);if(result==null)throw new IOException(path);return result;}}
 private final android.util.LruCache<String,Bitmap> marks=new android.util.LruCache<>(18);
 void trim(){marks.evictAll();Lens.trim();Finish.trim();}
 Bitmap render(String name,GlassStyle style) throws IOException {
  Bitmap mark=marks.get(name);
  if(mark==null){
   mark=name.startsWith("photo_")?BitmapFactory.decodeFile(LocalMarks.file(c,name).getPath()):read("marks/"+name+".webp");
   if(mark==null)throw new IOException("Ảnh riêng bị thiếu");
   marks.put(name,mark);
  }
  return compose(mark,style,Catalog.PHONE.equals(name));
 }
 Bitmap background(GlassStyle style) throws IOException {
  if(!Themes.isGlass(style))return Finish.base(style).copy(Bitmap.Config.ARGB_8888,false);
  if(style.optical())return Lens.plate(style).copy(Bitmap.Config.ARGB_8888,false);
  if(plates[style.curve]==null)plates[style.curve]=read("plates/"+style.curve+".png");
  Bitmap bitmap=Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  if(style.material!=0){
   Path silhouette=outline(style.curve);
   p.setShader(new LinearGradient(20,0,190,240,GlassStyle.palette[style.material],null,Shader.TileMode.CLAMP));
   p.setAlpha(Math.round(style.opacity*2.55f));
   canvas.drawPath(silhouette,p);
   p.setShader(new RadialGradient(36,12,192,0x6cffffff,0x00ffffff,Shader.TileMode.CLAMP));
   canvas.drawPath(silhouette,p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setColor(0x8cbce2fa);canvas.drawPath(silhouette,p);p.setStyle(Paint.Style.FILL);
  }
  p.setAlpha(Math.round(style.opacity*2.55f));
  if(style.light!=100){float f=style.light/100f;p.setColorFilter(new ColorMatrixColorFilter(new float[]{f,0,0,0,0,0,f,0,0,0,0,0,f,0,0,0,0,0,1,0}));}
  canvas.drawBitmap(plates[style.curve],null,new Rect(0,0,240,240),p);return bitmap;
 }
 private static Path outline(int curve){
  Path path=new Path();double factor=curve==9?1:2/(3.94-curve*.222);
  for(int i=0;i<180;i++){double a=i*Math.PI/90,co=Math.cos(a),si=Math.sin(a);
   float x=(float)(120+113*Math.copySign(Math.pow(Math.abs(co),factor),co)),y=(float)(120+113*Math.copySign(Math.pow(Math.abs(si),factor),si));
   if(i==0)path.moveTo(x,y);else path.lineTo(x,y);}
  path.close();return path;
 }
 Bitmap fallback(ResolveInfo app, GlassStyle style) throws IOException {
  Drawable d=app.loadIcon(c.getPackageManager());if(d instanceof AdaptiveIconDrawable){Drawable f=((AdaptiveIconDrawable)d).getForeground();if(f!=null)d=f;}
  Bitmap mark=Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(mark);int w=162,h=162;
  if(d.getIntrinsicWidth()>0&&d.getIntrinsicHeight()>0){float scale=162f/Math.max(d.getIntrinsicWidth(),d.getIntrinsicHeight());w=Math.max(1,Math.round(d.getIntrinsicWidth()*scale));h=Math.max(1,Math.round(d.getIntrinsicHeight()*scale));}
  d.setBounds((240-w)/2,(240-h)/2,(240+w)/2,(240+h)/2);d.draw(canvas);peel(mark,(240-w)/2,(240-h)/2,w,h);
  // Fit adaptive foregrounds that include generous launcher insets.
  int[] pixels=new int[240*240];mark.getPixels(pixels,0,240,0,0,240,240);
  int left=240,top=240,right=0,bottom=0;
  for(int i=0;i<pixels.length;i++)if(Color.alpha(pixels[i])>55){int x=i%240,y=i/240;left=Math.min(left,x);top=Math.min(top,y);right=Math.max(right,x);bottom=Math.max(bottom,y);}
  if(right<=left||bottom<=top){Drawable icon=app.loadIcon(c.getPackageManager());icon.setBounds(38,38,202,202);icon.draw(canvas);}
  else if(Math.max(right-left,bottom-top)<146){
    float f=164f/Math.max(right-left+1,bottom-top+1),dx=(right-left+1)*f*.5f,dy=(bottom-top+1)*f*.5f;
    Bitmap adjusted=Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);
    new Canvas(adjusted).drawBitmap(mark,new Rect(left,top,right+1,bottom+1),new RectF(120-dx,120-dy,120+dx,120+dy),new Paint(3));mark.recycle();mark=adjusted;
  }
  // Avoid square corners on legacy, fully opaque app logos.
  Bitmap rounded=Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);Canvas clipped=new Canvas(rounded);Paint brush=new Paint(3);
  clipped.drawRoundRect(new RectF(36,36,204,204),39,39,brush);
  brush.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));clipped.drawBitmap(mark,0,0,brush);mark.recycle();mark=rounded;Bitmap out=compose(mark,style,false);mark.recycle();return out;
 }
 private Bitmap compose(Bitmap mark,GlassStyle style,boolean phone)throws IOException{
  if(!Themes.isGlass(style))return Finish.render(mark,style,phone);
  Integer tint=style.tint;
  Bitmap result=Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(result);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  // The default green dialer has a white receiver. Explicit tints and theme
  // palettes retain the user's material and handset color.
  if(phone&&style.material==0&&style.tint==null&&!style.custom()){
   Path edge=outline(style.curve);
   Paint glass=new Paint(Paint.ANTI_ALIAS_FLAG);
   glass.setShader(new LinearGradient(55,8,168,229,new int[]{0xe64bfd73,0xe61de461,0xe409b34e},null,Shader.TileMode.CLAMP));
   glass.setAlpha(Math.round(style.opacity*2.55f));canvas.drawPath(edge,glass);
   glass.setShader(new RadialGradient(26,13,171,0x66ffffff,0x00e0ffe8,Shader.TileMode.CLAMP));
   canvas.drawPath(edge,glass);tint=Color.WHITE;
  }
  Bitmap plate=style.optical()?Lens.plate(style):background(style);canvas.drawBitmap(plate,null,new Rect(0,0,240,240),p);if(!style.optical())plate.recycle();
  if(tint==null&&style.material==7){
   ColorMatrix base=new ColorMatrix();base.setSaturation(.87f);p.setColorFilter(new ColorMatrixColorFilter(base));
  }
  // The original alpha silhouette is kept; RGB tint never colors the transparent glass.
  Bitmap painted=mark;
  if(tint!=null&&(style.material>=6||style.custom()))painted=tone(mark,tint);
  else if(tint!=null) {
    if(dense(mark)) {
      float r=Color.red(tint)/255f,g=Color.green(tint)/255f,b=Color.blue(tint)/255f;
      // Preserve detail in filled, multitone glyphs; all channels share the chosen hue.
      p.setColorFilter(new ColorMatrixColorFilter(new float[]{
       .76f*.2126f*r,.76f*.7152f*r,.76f*.0722f*r,0,61.2f*r,
       .76f*.2126f*g,.76f*.7152f*g,.76f*.0722f*g,0,61.2f*g,
       .76f*.2126f*b,.76f*.7152f*b,.76f*.0722f*b,0,61.2f*b,
       0,0,0,1,0}));
    } else p.setColorFilter(new PorterDuffColorFilter(tint,PorterDuff.Mode.SRC_IN));
  }
  float half=(phone?106f:120f)*style.size/100f;canvas.clipPath(outline(style.curve));canvas.translate(style.x,style.y);if(style.rotation!=0)canvas.rotate(style.rotation,120,120);RectF bounds=new RectF(120-half,120-half,120+half,120+half);Lens.floatMark(canvas,painted,bounds,style);canvas.drawBitmap(painted,null,bounds,p);
  if(painted!=mark)painted.recycle();
  return result;
 }
 // Remap different parts of multicolour marks to the chosen glass tone.
 // Percentiles ignore loss from compression along the boundary of single-colour logos.
 static Bitmap tone(Bitmap src,int color){return tone(src,color,false);}
 // Solid surfaces need luminance contrast even on top of an opaque, dark keyline.
 // Keep the original silhouette and preserve the glass renderer's older alpha mapping.
 static Bitmap tone(Bitmap src,int color,boolean solid){
  int w=src.getWidth(),h=src.getHeight(),n=0;
  int[] pixels=new int[w*h],hist=new int[256];
  src.getPixels(pixels,0,w,0,0,w,h);
  for(int c:pixels)if(Color.alpha(c)>180){hist[shade(c)]++;n++;}
  int a=0,b=255,min=Math.max(1,n/14);
  for(int k=0;a<255&&(k+=hist[a])<min;a++){}
  for(int k=0;b>0&&(k+=hist[b])<min;b--){}
  boolean textured=b-a>=27,bright=Color.luminance(color)>.24f;
  int rgb=color&0xffffff;
  float amplitude=textured?Math.min(.52f,.24f+(b-a)/375f):0f;
  int[] lut=new int[256];
  for(int j=0;j<256;j++){
   float t=Math.max(0,Math.min(1,(j-a)/(float)Math.max(1,b-a)));
   float shade=amplitude*(bright?1-t:t);
   lut[j]=solid?Palette.mix(color,bright?0xff0d1121:0xffedf4ff,shade)&0xffffff
               :Math.round(255*(1-shade));
  }
  for(int i=0;i<pixels.length;i++){
   int c=pixels[i],alpha=Color.alpha(c);
   if(alpha>0)pixels[i]=solid?(alpha<<24)|lut[shade(c)]:rgb|(((alpha*lut[shade(c)]+127)/255)<<24);
  }
  return Bitmap.createBitmap(pixels,w,h,Bitmap.Config.ARGB_8888);
 }
 private static int shade(int c){return (Color.red(c)*52+Color.green(c)*174+Color.blue(c)*30)>>8;}
 private static boolean dense(Bitmap source){
  int w=source.getWidth(),h=source.getHeight();int[] pixels=new int[w*h];source.getPixels(pixels,0,w,0,0,w,h);int left=w,top=h,right=-1,bottom=-1,count=0,min=255,max=0;
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=pixels[y*w+x];if(Color.alpha(c)<160)continue;left=Math.min(left,x);right=Math.max(right,x);top=Math.min(top,y);bottom=Math.max(bottom,y);count++;int l=(54*Color.red(c)+183*Color.green(c)+19*Color.blue(c))/256;min=Math.min(min,l);max=Math.max(max,l);}
  return count>0&&count>.72f*(right-left+1)*(bottom-top+1)&&max-min>35;
 }
 private static int difference(int a,int b){return Math.max(Math.abs(Color.red(a)-Color.red(b)),Math.max(Math.abs(Color.green(a)-Color.green(b)),Math.abs(Color.blue(a)-Color.blue(b))));}
 private static void peel(Bitmap mark,int x,int y,int w,int h){
  if(w<8||h<8)return;int[] p=new int[w*h];mark.getPixels(p,0,w,x,y,w,h);
  int[] corners={p[0],p[w-1],p[(h-1)*w],p[w*h-1]};int bg=corners[0];if(Color.alpha(bg)<240)return;
  for(int c:corners)if(Color.alpha(c)<240||difference(c,bg)>20)return;
  boolean[] seen=new boolean[p.length];int[] queue=new int[p.length];int tail=0,head=0;
  for(int i=0;i<p.length;i++)if((i<w||i>=p.length-w||i%w==0||i%w==w-1)&&Color.alpha(p[i])>=220&&difference(p[i],bg)<=24){seen[i]=true;queue[tail++]=i;}
  while(head<tail){int i=queue[head++];int[] neighbors={i-w,i+w,i%w>0?i-1:-1,i%w<w-1?i+1:-1};for(int n:neighbors)if(n>=0&&n<p.length&&!seen[n]&&Color.alpha(p[n])>=220&&difference(p[n],bg)<=24){seen[n]=true;queue[tail++]=n;}}
  if(tail<p.length*.08||tail>p.length*.85)return;
  for(int i=0;i<tail;i++)p[queue[i]]=0;mark.setPixels(p,0,w,x,y,w,h);
 }
 static byte[] png(Bitmap b)throws IOException{ByteArrayOutputStream bytes=new ByteArrayOutputStream();if(!b.compress(Bitmap.CompressFormat.PNG,100,bytes))throw new IOException("PNG encoding");return bytes.toByteArray();}
}
