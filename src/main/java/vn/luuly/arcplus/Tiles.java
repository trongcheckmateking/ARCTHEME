package vn.luuly.arcplus;

import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.util.LruCache;
import android.widget.ImageView;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.*;

/** Work follows recycled cells. The queue contains at most one request per visible cell. */
final class Tiles {
 private final LruCache<String,Bitmap> cache;
 private final ThreadPoolExecutor executor;
 private final Map<ImageView,Task> requests=new WeakHashMap<>();
 private final MainActivity a;
 private int generation;
 Tiles(MainActivity owner){
  a=owner;int memory=(int)Math.min(16384,Math.max(3072,Runtime.getRuntime().maxMemory()/1024/22));
  cache=new LruCache<String,Bitmap>(memory){protected int sizeOf(String key,Bitmap b){return Math.max(1,b.getAllocationByteCount()/1024);}};
  int threads=Runtime.getRuntime().availableProcessors()>3?2:1;
  executor=new ThreadPoolExecutor(threads,threads,5,TimeUnit.SECONDS,new LinkedBlockingQueue<>(),r->new Thread(()->{
    android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);r.run();},"Arc thumbnails"));
  executor.allowCoreThreadTimeOut(true);
 }
 void bind(ImageView v,String key,ResolveInfo app,Custom local,GlassStyle global,boolean library){
  GlassStyle look=local!=null&&local.own!=null?local.own:global;
  String name=library?key:a.pub.source(app,local);
  String id=(name==null?"app/"+key:name)+"|"+look.encode();
  Task previous=requests.get(v);
  if(id.equals(v.getTag())&&(previous!=null||v.getDrawable()!=null))return;
  cancel(v);v.setTag(id);Bitmap b=cache.get(id);if(b==null)v.setImageDrawable(null);else v.setImageBitmap(b);
  if(b!=null)return;
  Task task=new Task(v,id,a.pub,app,name,look);requests.put(v,task);executor.execute(task);
 }
 void cancel(ImageView v){
  Task old=requests.remove(v);if(old!=null){v.setTag(null);old.cancelled=true;executor.remove(old);}
 }
 void leave(){generation++;for(Task t:requests.values())t.cancelled=true;requests.clear();executor.getQueue().clear();}
 void trim(){cache.evictAll();}
 void close(){leave();executor.shutdownNow();trim();}
 private final class Task implements Runnable{
  final WeakReference<ImageView> view;final String id,name;final Publisher pub;
  final ResolveInfo app;final GlassStyle look;final int tick=generation;volatile boolean cancelled;
  Task(ImageView v,String id,Publisher pub,ResolveInfo app,String name,GlassStyle look){
   view=new WeakReference<>(v);this.id=id;this.pub=pub;this.app=app;this.name=name;this.look=look;
  }
  public void run(){
   if(cancelled||view.get()==null)return;
   Bitmap b=cache.get(id);
   if(b==null)try{
    Bitmap raw=name!=null?pub.art.render(name,look):pub.art.fallback(app,look);
    b=Bitmap.createScaledBitmap(raw,162,162,true);if(raw!=b)raw.recycle();
    if(!cancelled)cache.put(id,b);
   }catch(Exception unavailable){try{b=pub.art.background(look);}catch(Exception ignored){}}
   if(cancelled)return;
   Bitmap ready=b;
   a.runOnUiThread(()->{
    ImageView cell=view.get();
    if(cell==null||cancelled||generation!=tick||a.isDestroyed()||requests.get(cell)!=this||!id.equals(cell.getTag()))return;
    requests.remove(cell);cell.setImageBitmap(ready);
   });
  }
 }
}
