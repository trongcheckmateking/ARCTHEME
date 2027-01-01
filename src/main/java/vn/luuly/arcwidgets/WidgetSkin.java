package vn.luuly.arcwidgets;

import android.graphics.*;
import android.util.LruCache;
import vn.luuly.arcplus.Palette;

final class WidgetSkin {
 static final String KEY="widget_palette",THEME="arc_widget_style";
 static final int MATERIAL=-3;
 static final LruCache<String,Bitmap> cache=new LruCache<>(6);
 static Bitmap of(int index,boolean light,boolean wide,boolean tall){
  return of(index,light,wide,tall,0,0);
 }
 static Bitmap of(int index,boolean light,boolean wide,boolean tall,int one,int two){
  return of(index,light,wide,tall,one,two,-1);
 }
 static final String OPACITY="widget_opacity";
 static Bitmap of(int index,boolean light,boolean wide,boolean tall,int one,int two,int opacity){
  boolean custom=index==-2;
  if(index<0||index>=Palette.names.length)index=18;
  String key=(index*8+(light?4:0)+(wide?2:0)+(tall?1:0))+(custom?"."+one+"."+two+"."+opacity:"");
  Bitmap b=cache.get(key);if(b!=null)return b;
  int w=wide?512:268,h=tall?337:wide?217:268;
  b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
  paint(new Canvas(b),w,h,index,custom,light,one,two,opacity);
  cache.put(key,b);return b;
 }
 static void paint(Canvas c,int w,int h,int index,boolean custom,boolean light,int one,int two,int opacity){
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  RectF r=new RectF(2,2,w-2,h-2);int[] pair=Palette.pair(index,light);
  if(custom){
   int target=light?0xffffffff:0xff081326;
   pair[0]=Palette.mix(one,target,light?.53f:.48f);
   pair[1]=Palette.mix(two,target,light?.49f:.65f);
  }
  p.setShader(new LinearGradient(0,0,w*.72f,h,new int[]{pair[0],Palette.mix(pair[0],pair[1],.71f),pair[1]},null,Shader.TileMode.CLAMP));
  p.setAlpha(custom&&opacity>=0?Math.max(85,Math.min(255,Math.round(2.55f*opacity))):light?222:210);c.drawRoundRect(r,42,42,p);p.setAlpha(255);
  p.setShader(new RadialGradient(w*.95f,h*1.45f,h*.88f,0x88ffffff&(custom?two:Palette.chip(index,1)),0,Shader.TileMode.CLAMP));
  c.drawRoundRect(r,42,42,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3.3f);
  p.setShader(new LinearGradient(0,0,w*.9f,h,new int[]{0xf3ffffff,0x41ccedff,0x18deffff,0x99e1fcff,0x64f6f8ff},null,Shader.TileMode.CLAMP));
  c.drawRoundRect(r,42,42,p);p.setShader(null);p.setStrokeWidth(2.3f);p.setColor(0x36091427);r.inset(2.4f,2.4f);c.drawRoundRect(r,40,40,p);
  p.setShader(new LinearGradient(0,0,w*.65f,h,new int[]{0xbde9ffff,0x21c6deff,0x0097dcff,0x5cadffff},null,Shader.TileMode.CLAMP));
  for(int k=0;k<9;k++){
   p.setAlpha(76-8*k);p.setStrokeWidth(3.2f);
   r.inset(1.1f,1.1f);c.drawRoundRect(r,39-k,39-k,p);
  }
 }
}
