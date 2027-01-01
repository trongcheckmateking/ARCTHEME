package vn.luuly.arcplus;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.widget.RemoteViews;
import java.util.*;

/** An optional one-cell home widget for launchers that reject shortcut pins. */
public final class LiveTile extends AppWidgetProvider {
 static final String CHOOSE="vn.luuly.arcplus.CHOOSE_LIVE_WIDGET", SLOT="live_slot";
 static SharedPreferences slots(Context c){return c.getSharedPreferences("live_widgets",0);}
 static ComponentName provider(Context c){return new ComponentName(c,LiveTile.class);}
 static int[] ids(Context c){
  try{return AppWidgetManager.getInstance(c).getAppWidgetIds(provider(c));}
  catch(RuntimeException blocked){return new int[0];}
 }
 static boolean owns(Context c,int id){for(int slot:ids(c))if(id==slot)return true;return false;}
 static String key(int id){return "slot:"+id;}
 static boolean request(Context c){
  try{
   AppWidgetManager wm=AppWidgetManager.getInstance(c);
   return wm.isRequestPinAppWidgetSupported()&&wm.requestPinAppWidget(provider(c),null,null);
  }catch(RuntimeException ignored){return false;}
 }
 static RemoteViews views(Context c,int id,ResolveInfo target,String label,Bitmap icon){
  RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.live_tile);
  Intent open;
  if(target==null){
   open=new Intent(c,MainActivity.class).setAction(CHOOSE).putExtra(SLOT,id);
   v.setImageViewResource(R.id.live_symbol,R.drawable.app_icon);
  }else{
   open=Intent.makeMainActivity(new ComponentName(target.activityInfo.packageName,target.activityInfo.name))
     .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
   v.setImageViewBitmap(R.id.live_symbol,icon);
  }
  v.setContentDescription(R.id.live_symbol,label);
  v.setOnClickPendingIntent(R.id.live_frame,PendingIntent.getActivity(c,id,open,
    PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  return v;
 }
 static void empty(Context c,int id){
  AppWidgetManager.getInstance(c).updateAppWidget(id,views(c,id,null,"Chọn ứng dụng",null));
 }
 static void bind(Publisher p,ResolveInfo r,int id,Custom local,GlassStyle style)throws Exception{
  if(!owns(p.c,id))throw new IllegalArgumentException("Widget đã gỡ");
  paint(p,r,id,local,style);
  slots(p.c).edit().putString(key(id),Publisher.component(r)).apply();
 }
 static void paint(Publisher p,ResolveInfo r,int id,Custom local,GlassStyle style)throws Exception{
  Bitmap icon=p.icon(r,local,style);
  AppWidgetManager.getInstance(p.c).updateAppWidget(id,views(p.c,id,r,p.label(r),icon));
  slots(p.c).edit().putString("stamp:"+id,LiveIcons.stamp(p,r,local,style,240)).apply();
 }
 static void merge(Publisher p,LiveIcons.Snapshot s){
  Set<String> configured=new HashSet<>();
  for(int id:ids(p.c))configured.add(slots(p.c).getString(key(id),""));
  for(ResolveInfo r:p.installed)if(configured.contains(Publisher.component(r))&&!s.has(r)){
   s.matches.add(r);s.widgets.add(LiveIcons.id(r));
  }
 }
 static void update(Publisher p,Map<String,Custom> edits,GlassStyle style,boolean force,LiveIcons.Result res,int[] ids){
  if(ids.length==0)return;
  Map<String,ResolveInfo> apps=new HashMap<>();
  for(ResolveInfo r:p.installed)apps.put(Publisher.component(r),r);
  SharedPreferences prefs=slots(p.c);
  for(int id:ids){
   String k=prefs.getString(key(id),"");ResolveInfo r=apps.get(k);
   try{
    if(r==null){if(force||!k.isEmpty())empty(p.c,id);continue;}
    res.total++;Custom local=edits.get(k);
    if(!force&&LiveIcons.stamp(p,r,local,style,240).equals(prefs.getString("stamp:"+id,null))){
     res.skipped++;continue;
    }
    paint(p,r,id,local,style);res.sent++;
   }catch(Exception ex){res.failed++;}
  }
 }
 @Override public void onUpdate(Context context,AppWidgetManager manager,int[] ids){
  Context c=context.getApplicationContext();boolean configured=false;
  for(int id:ids){
   if(slots(c).contains(key(id)))configured=true;else empty(c,id);
  }
  if(!configured)return;
  PendingResult ticket=goAsync();
  new Thread(()->{
   try{
    SharedPreferences local=c.getSharedPreferences("local",0);
    GlassStyle style=local.contains("look")?GlassStyle.decode(local.getString("look","")):GlassStyle.preset(9);
    update(new Publisher(c),Batch.read(local.getString("edits","{}")),style,true,new LiveIcons.Result(),ids);
   }catch(Exception ignored){}finally{if(ticket!=null)ticket.finish();}
  },"Live Icon widget").start();
 }
 @Override public void onDeleted(Context c,int[] ids){
  SharedPreferences.Editor e=slots(c).edit();
  for(int id:ids)e.remove(key(id)).remove("stamp:"+id);
  e.apply();
 }
}
