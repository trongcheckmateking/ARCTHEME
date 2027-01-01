package vn.luuly.arcplus;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.os.*;
import android.view.View;
import android.widget.RemoteViews;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

/** Transparent launcher widget. One confirmation, independently clickable icons. */
public final class LiveGroup extends AppWidgetProvider {
 static final String CHOOSE="vn.luuly.arcplus.CHOOSE_GROUP", SLOT="group_slot";
 static final String BIND="vn.luuly.arcplus.BIND_GROUP.", PREV="vn.luuly.arcplus.PREV_GROUP", NEXT="vn.luuly.arcplus.NEXT_GROUP";
 static final int PAGE=8;
 private static final ExecutorService queue=Executors.newSingleThreadExecutor();
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("live_groups",0);}
 static ComponentName provider(Context c){return new ComponentName(c,LiveGroup.class);}
 static int[] ids(Context c){
  try{int[] ids=AppWidgetManager.getInstance(c).getAppWidgetIds(provider(c));return ids==null?new int[0]:ids;}
  catch(RuntimeException blocked){return new int[0];}
 }
 static boolean owns(Context c,int slot){for(int n:ids(c))if(slot==n)return true;return false;}
 static final class Layout {
  final List<String> apps;
  final boolean labels;
  Layout(Collection<String> keys,boolean names){apps=new ArrayList<>(new LinkedHashSet<>(keys));labels=names;}
  String encode(){return (labels?"1":"0")+new JSONArray(apps).toString();}
  static Layout decode(String value){
   ArrayList<String> items=new ArrayList<>();
   if(value!=null&&value.length()>1)try{
    JSONArray j=new JSONArray(value.substring(1));
    for(int i=0;i<j.length();i++){String k=j.getString(i);if(!k.isEmpty())items.add(k);}
   }catch(JSONException invalid){items.clear();}
   return new Layout(items,value==null||!value.startsWith("0"));
  }
  int pages(){return Math.max(1,(apps.size()+PAGE-1)/PAGE);}
 }
 static Layout get(Context c,int id){return Layout.decode(prefs(c).getString("layout"+id,null));}
 static void assign(Context c,int id,Layout layout){
  prefs(c).edit().putString("layout"+id,layout.encode()).putInt("page"+id,0).apply();
 }
 static Set<String> grouped(Context c,int exclude){
  Set<String> keys=new HashSet<>();
  for(int id:ids(c))if(id!=exclude)keys.addAll(get(c,id).apps);
  return keys;
 }
 static void merge(Publisher p,LiveIcons.Snapshot snapshot){
  Set<String> keys=grouped(p.c,-1);
  for(ResolveInfo r:p.installed)if(keys.contains(Publisher.component(r))&&!snapshot.has(r)){
   snapshot.widgets.add(LiveIcons.id(r));snapshot.matches.add(r);
  }
 }
 static Layout eligible(Publisher p,LiveIcons.Home home,Layout requested,int exclude){
  Set<String> taken=grouped(p.c,exclude);
  for(int id:LiveTile.ids(p.c))taken.add(LiveTile.slots(p.c).getString(LiveTile.key(id),""));
  if(home!=null){
   LiveIcons.Snapshot s=LiveIcons.scan(p,home);
   for(ResolveInfo r:p.installed)if(s.owned.contains(LiveIcons.id(r)))taken.add(Publisher.component(r));
  }
  List<String> remaining=new ArrayList<>();
  for(String key:requested.apps)if(!taken.contains(key)&&p.labels.containsKey(key))remaining.add(key);
  return new Layout(remaining,requested.labels);
 }
 static int position(Context c,int id,Layout layout){
  return Math.floorMod(prefs(c).getInt("page"+id,0),layout.pages());
 }
 static void turn(Context c,int id,int step){
  Layout data=get(c,id);int page=Math.floorMod(position(c,id,data)+step,data.pages());
  prefs(c).edit().putInt("page"+id,page).apply();
 }
 private static PendingIntent flip(Context c,int id,String action){
  return PendingIntent.getBroadcast(c,id,new Intent(c,LiveGroup.class).setAction(action).putExtra(SLOT,id),
   PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 }
 static RemoteViews empty(Context c,int id){
  RemoteViews views=new RemoteViews(c.getPackageName(),R.layout.live_group);
  Intent intent=new Intent(c,MainActivity.class).setAction(CHOOSE).putExtra(SLOT,id);
  views.setViewVisibility(R.id.g_setup,View.VISIBLE);
  views.removeAllViews(R.id.g_row1);views.removeAllViews(R.id.g_row2);
  views.setViewVisibility(R.id.g_footer,View.GONE);
  views.setOnClickPendingIntent(R.id.g_setup,PendingIntent.getActivity(c,id,intent,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  return views;
 }
 static RemoteViews draw(Publisher p,Map<String,Custom> edits,GlassStyle style,int slot,Layout data,int page){
  Context c=p.c;
  if(data.apps.isEmpty())return empty(c,slot);
  RemoteViews root=new RemoteViews(c.getPackageName(),R.layout.live_group);
  root.setViewVisibility(R.id.g_setup,View.GONE);
  root.removeAllViews(R.id.g_row1);root.removeAllViews(R.id.g_row2);
  Map<String,ResolveInfo> apps=new HashMap<>();
  for(ResolveInfo r:p.installed)apps.put(Publisher.component(r),r);
  int rows=data.apps.size()>4?2:1;
  root.setViewVisibility(R.id.g_row2,rows==2?View.VISIBLE:View.GONE);
  for(int i=0;i<rows*4;i++){
   int at=page*PAGE+i;
   String k=at<data.apps.size()?data.apps.get(at):"";
   ResolveInfo r=apps.get(k);
   RemoteViews cell=new RemoteViews(c.getPackageName(),R.layout.group_cell);
   if(r==null){cell.setViewVisibility(R.id.g_cell,View.INVISIBLE);}
   else{
    try{
     Bitmap raw=p.icon(r,edits.get(k),style);
     Bitmap small=Bitmap.createScaledBitmap(raw,144,144,true);
     if(raw!=small)raw.recycle();
     cell.setImageViewBitmap(R.id.g_icon,small);
    }catch(Exception missing){cell.setImageViewResource(R.id.g_icon,R.drawable.app_icon);}
    cell.setContentDescription(R.id.g_cell,p.label(r));
    cell.setTextViewText(R.id.g_label,p.label(r));
    cell.setViewVisibility(R.id.g_label,data.labels?View.VISIBLE:View.GONE);
    Intent open=Intent.makeMainActivity(new ComponentName(r.activityInfo.packageName,r.activityInfo.name))
     .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
    cell.setOnClickPendingIntent(R.id.g_cell,PendingIntent.getActivity(c,slot,open,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
   }
   root.addView(i<4?R.id.g_row1:R.id.g_row2,cell);
  }
  root.setViewVisibility(R.id.g_footer,data.pages()>1?View.VISIBLE:View.GONE);
  if(data.pages()>1){
   root.setTextViewText(R.id.g_page,(page+1)+" / "+data.pages());
   root.setOnClickPendingIntent(R.id.g_previous,flip(c,slot,PREV));root.setOnClickPendingIntent(R.id.g_next,flip(c,slot,NEXT));
  }
  return root;
 }
 static synchronized void update(Publisher p,Map<String,Custom> edits,GlassStyle g,LiveIcons.Result result,int[] ids){
  AppWidgetManager wm=AppWidgetManager.getInstance(p.c);
  for(int id:ids){
   Layout data=get(p.c,id);int page=position(p.c,id,data);
   if(result!=null)result.total+=data.apps.size();
   try{
    wm.updateAppWidget(id,draw(p,edits,g,id,data,page));
    if(result!=null)result.sent+=data.apps.size();
   }catch(RuntimeException e){if(result!=null)result.failed+=data.apps.size();}
  }
 }
 static boolean request(Context c,Layout layout,RemoteViews preview){
  if(layout.apps.isEmpty())return false;
  AppWidgetManager manager=AppWidgetManager.getInstance(c);
  try{
   if(!manager.isRequestPinAppWidgetSupported())return false;
   String token=UUID.randomUUID().toString();
   int flags=PendingIntent.FLAG_ONE_SHOT;
   if(Build.VERSION.SDK_INT>=31)flags|=PendingIntent.FLAG_MUTABLE;
   Intent receipt=new Intent(c,LiveGroup.class).setAction(BIND+token).putExtra("contents",layout.encode());
   PendingIntent callback=PendingIntent.getBroadcast(c,0,receipt,flags);
   Bundle extras=new Bundle();if(preview!=null)extras.putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW,preview);
   return manager.requestPinAppWidget(provider(c),extras,callback);
  }catch(RuntimeException blocked){return false;}
 }
 private void repaint(Context c,int[] ids){
  PendingResult result=goAsync();
  queue.execute(()->{
   try{
    SharedPreferences prefs=c.getSharedPreferences("local",0);
    GlassStyle style=prefs.contains("look")?GlassStyle.decode(prefs.getString("look","")):GlassStyle.preset(9);
    Publisher p=new Publisher(c);
    update(p,Batch.read(prefs.getString("edits","{}")),style,null,ids);
   }catch(Exception ignored){}finally{if(result!=null)result.finish();}
  });
 }
 @Override public void onReceive(Context context,Intent intent){
  String action=intent.getAction();Context c=context.getApplicationContext();
  if(action!=null&&action.startsWith(BIND)){
   int id=intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,-1);
   if(!owns(c,id)||!get(c,id).apps.isEmpty())return;
   Layout choice=Layout.decode(intent.getStringExtra("contents"));
   choice.apps.removeAll(grouped(c,id));assign(c,id,choice);
   repaint(c,new int[]{id});
   ApplyScreen a=PackInstaller.foreground.get();if(a!=null)a.pinned();
  }else if(PREV.equals(action)||NEXT.equals(action)){
   int id=intent.getIntExtra(SLOT,-1);if(!owns(c,id))return;
   turn(c,id,NEXT.equals(action)?1:-1);repaint(c,new int[]{id});
  }else super.onReceive(context,intent);
 }
 @Override public void onUpdate(Context c,AppWidgetManager wm,int[] ids){
  boolean bound=false;
  for(int id:ids)if(get(c,id).apps.isEmpty())wm.updateAppWidget(id,empty(c,id));else bound=true;
  if(bound)repaint(c.getApplicationContext(),ids);
 }
 @Override public void onDeleted(Context c,int[] ids){
  SharedPreferences.Editor e=prefs(c).edit();for(int id:ids)e.remove("layout"+id).remove("page"+id);e.apply();
 }
}
