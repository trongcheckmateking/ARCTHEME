package vn.luuly.arcplus;

import android.graphics.*;
import android.util.LruCache;

/** The optical plate is independent of the logo, so all entries share the same raster. */
final class Lens {
 private static final LruCache<String,Bitmap> cache=new LruCache<>(24);
 static void trim(){cache.evictAll();}
 private static final Path[] contours=new Path[10];
 static synchronized Path shape(int round){
  if(contours[round]!=null)return contours[round];
  Path p=new Path();double k=round==9?1:2/(3.94-round*.222);
  for(int j=0;j<240;j++){double a=j*Math.PI/120,x=Math.cos(a),y=Math.sin(a);
    float dx=(float)(120+113*Math.copySign(Math.pow(Math.abs(x),k),x)),dy=(float)(120+113*Math.copySign(Math.pow(Math.abs(y),k),y));
    if(j==0)p.moveTo(dx,dy);else p.lineTo(dx,dy);
  }
  p.close();contours[round]=p;return p;
 }
 private static int alpha(int c,float k){return (c&0xffffff)|(GlassStyle.clamp(Math.round(k*255f),0,255)<<24);}
 static Bitmap plate(GlassStyle style){
  String key=style.curve+"."+style.material+"."+style.first+"."+style.last+"."+style.opacity+"."+style.light+"."+style.depth+"."+style.prism+"."+style.angle+"."+style.middle+"."+style.direction+"."+style.rim+"."+style.stop;
  Bitmap old=cache.get(key);if(old!=null)return old;
  Bitmap result=Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(result);
  Path path=shape(style.curve);Paint p=new Paint(3);float strength=style.light*.01f,depth=style.depth*.01f,spectrum=style.prism*.01f;
  float x=(float)Math.cos(Math.toRadians(style.angle-270)),y=(float)Math.sin(Math.toRadians(style.angle-270));
  // 135° produces a top-left key light.
  float x0=120+124*x,y0=120+124*y,x1=240-x0,y1=240-y0;
  float dx=124*x,dy=124*y;
  if(style.direction>=0){dx=(float)(124*Math.cos(Math.toRadians(style.direction-270)));dy=(float)(124*Math.sin(Math.toRadians(style.direction-270)));}
  p.setShader(new LinearGradient(120+dx,120+dy,120-dx,120-dy,style.colors(),new float[]{0,style.stop*.01f,1},Shader.TileMode.CLAMP));p.setAlpha(Math.round(style.opacity*2.55f));c.drawPath(path,p);
  c.save();c.clipPath(path);
  p.setShader(new RadialGradient(x0,y0,182,alpha(0xcdeeff,Math.min(.33f,(.06f+.16f*depth)*strength)),0x00ffffff,Shader.TileMode.CLAMP));p.setAlpha(255);c.drawPath(path,p);
  p.setShader(new RadialGradient(x1,y1,129,alpha(0x89dcff,.17f*depth*strength),0x00e5fcff,Shader.TileMode.CLAMP));c.drawPath(path,p);
  // A curved internal reflection, softer towards the optical center.
  c.save();c.rotate(style.angle-135,120,120);
  p.setShader(new LinearGradient(23,0,110,113,alpha(0xffffff,.20f*strength*depth),0x00ffffff,Shader.TileMode.CLAMP));
  c.drawOval(new RectF(-145,-191,276,90),p);c.restore();c.restore();
  p.setStyle(Paint.Style.STROKE);p.setStrokeJoin(Paint.Join.ROUND);
  float[] stops={0,.08f,.21f,.45f,.73f,.94f,1};
  int[] shine={0xfff8ffff,0xfffcffff,0xa3daeeff,0x21d0f4ff,0x47a0cfff,0xd1e7ffff,0xf3ffffff};
  Shader spec=new LinearGradient(x0,y0,x1,y1,shine,stops,Shader.TileMode.CLAMP);
  Shader prism=new SweepGradient(120,120,new int[]{0xaa78faff,0xcc7d9bff,0x88ffb7cb,0x68ffd087,0x88ffeaf3,0xd47afaf5,0xaa78faff},null);
  float rim=style.rim*.01f;
  if(rim>0){
  for(int i=8;i>=1;i--){
    float dist=3+i*(1.24f+depth*1.22f);
    ring(c,path,p,dist,4.8f*rim,null,0x100d20,.013f+.038f*depth);
    ring(c,path,p,dist,3.6f*rim,spec,Color.WHITE,(9-i)*.013f*depth*strength);
  }
  ring(c,path,p,7+depth*4,4.5f*rim,prism,Color.WHITE,.35f*spectrum);
  ring(c,path,p,5.8f,1.65f*rim,prism,Color.WHITE,.76f*spectrum);
  ring(c,path,p,3.55f,2.4f*rim,null,0x0b1627,.18f+.29f*depth);
  ring(c,path,p,1.56f,2.75f*rim,spec,Color.WHITE,.8f*strength);
  ring(c,path,p,.1f,1.34f*rim,null,0x102438,.45f);
  ring(c,path,p,2.05f,1.15f*rim,spec,Color.WHITE,.98f*strength);
  }
  cache.put(key,result);return result;
 }
 private static void ring(Canvas c,Path edge,Paint p,float dist,float width,Shader shader,int color,float percent){
  if(percent<.002f)return;
  c.save();float z=1-dist/113f;c.scale(z,z,120,120);p.setShader(shader);p.setStrokeWidth(width/z);p.setColor(alpha(color,percent));c.drawPath(edge,p);c.restore();
 }
 static void floatMark(Canvas c,Bitmap mark,RectF box,GlassStyle s){
  if(s.depth==0)return;
  Paint p=new Paint(3);float k=s.depth/100f;
  float x=(float)Math.cos(Math.toRadians(s.angle-270)),y=(float)Math.sin(Math.toRadians(s.angle-270));
  p.setColorFilter(new PorterDuffColorFilter(0xff061126,PorterDuff.Mode.SRC_IN));
  for(int i=1;i<=4;i++){
    float d=(1.5f+i*1.75f)*k;
    p.setAlpha(Math.round((57-8*i)*k*s.shadow*.01f));c.save();c.translate(-x*d,-y*d);c.drawBitmap(mark,null,box,p);c.restore();
  }
  p.setColorFilter(new PorterDuffColorFilter(0xfff5fcff,PorterDuff.Mode.SRC_IN));p.setAlpha(Math.min(150,Math.round(85*k*s.light/100f)));
  c.save();c.translate(x*1.85f*k,y*1.85f*k);c.drawBitmap(mark,null,box,p);c.restore();
 }
}
