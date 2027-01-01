package vn.luuly.arcplus;

import android.graphics.*;
import android.util.LruCache;

/** Reuses the actual icon material without any app logo, wallpaper or image export. */
public final class WidgetTheme {
 private final GlassStyle look;
 private static final LruCache<String,Bitmap> cache=new LruCache<String,Bitmap>(4096){
  @Override protected int sizeOf(String key, Bitmap image){return Math.max(1,image.getAllocationByteCount()/1024);}
 };
 public WidgetTheme(String encoded){look=GlassStyle.decode(encoded);}
 public String id(){return look.encode();}
 public String name(){return Themes.name(look);}
 public String variant(){return look.title();}
 public boolean light(){return look.pale();}
 static void trim(){cache.evictAll();}
 public Bitmap plate(boolean light,boolean wide,boolean tall){
  String key=id()+"|"+light+wide+tall;
  Bitmap b=cache.get(key);if(b!=null)return b;
  int w=wide?512:268,h=tall?337:wide?217:268;
  b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(b);Paint p=new Paint(3);
  int neutral=light?0xfffafdff:0xff050a17;
  int high=Palette.mix(look.top(),neutral,.48f),low=Palette.mix(look.bottom(),neutral,.56f);
  p.setShader(new LinearGradient(0,0,w,h,high,low,Shader.TileMode.CLAMP));
  float rad=Math.min(52,21+look.curve*4);
  RectF r=new RectF(2,2,w-2,h-2);
  Path clip=new Path();clip.addRoundRect(r,rad,rad,Path.Direction.CW);
  p.setAlpha(Themes.isGlass(look)?215:248);c.drawPath(clip,p);p.setAlpha(255);
  c.save();c.clipPath(clip);p.setShader(null);
  Bitmap texture=Themes.isGlass(look)?Lens.plate(look):Finish.base(look);
  p.setAlpha(174);
  // One undistorted, oversized motif beside the text, with a low-contrast centre.
  float d=Math.min(w,h)*1.32f,mid=w*.84f;
  c.drawBitmap(texture,null,new RectF(mid-d*.5f,(h-d)*.5f,mid+d*.5f,(h+d)*.5f),p);
  p.setAlpha(255);
  p.setShader(new LinearGradient(0,0,w,0,Finish.alpha(neutral,.57f),Finish.alpha(neutral,.43f),Shader.TileMode.CLAMP));
  c.drawRect(r,p);c.restore();
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.2f+look.rim*.017f);
  p.setShader(new LinearGradient(0,0,w*.85f,h,new int[]{0xeeffffff,0x30ffffff,0x29ffffff,Finish.alpha(high,.94f),0xaaffffff},null,Shader.TileMode.CLAMP));
  c.drawPath(clip,p);
  cache.put(key,b);return b;
 }
}
