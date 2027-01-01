package vn.luuly.arcwidgets;

import android.app.PendingIntent;
import android.content.*;
import android.widget.RemoteViews;
import vn.luuly.arcplus.R;

/** An intentionally shared checklist. No text goes into a PendingIntent. */
public final class TasksWidget extends GlassWidget {
 static final int[] ROWS={R.id.todo0,R.id.todo1,R.id.todo2};
 static final String TOGGLE="vn.luuly.arcwidgets.TOGGLE_TASK.";
 static String task(Context c,int i){return prefs(c).getString("todo_"+i,"");}
 static boolean done(Context c,int i){return prefs(c).getBoolean("done_"+i,false);}
 static void store(Context c,String[] tasks){
  SharedPreferences.Editor e=prefs(c).edit();
  for(int i=0;i<3;i++){
   String v=tasks[i].trim();
   if(!v.equals(task(c,i))||v.isEmpty())e.putBoolean("done_"+i,false);
   e.putString("todo_"+i,v);
  }
  e.apply();
 }
 static void toggle(Context c,int i){
  if(i>=0&&i<3&&!task(c,i).isEmpty()){
   prefs(c).edit().putBoolean("done_"+i,!done(c,i)).apply();
   update(c,new TasksWidget());
  }
 }
 @Override int layout(){return R.layout.widget_tasks;}
 @Override boolean wide(){return true;}
 @Override RemoteViews views(Context c,int id){
  RemoteViews v=super.views(c,id);
  PendingIntent edit=WidgetActions.open(c,id,"TASKS");
  v.setOnClickPendingIntent(R.id.value,edit);v.setOnClickPendingIntent(R.id.label,edit);
  int total=0,checked=0;boolean light=light(c);
  for(int i=0;i<3;i++){
   String t=task(c,i);boolean empty=t.isEmpty(),ok=!empty&&done(c,i);if(!empty)total++;if(ok)checked++;
   v.setTextViewText(ROWS[i],empty?"＋   Thêm việc":(ok?"✓   ":"○   ")+t);
   v.setTextColor(ROWS[i],ok?(light?0xff00654b:0xff9bffe0):(light?0xff142539:0xfff4faff));
   v.setContentDescription(ROWS[i],empty?"Thêm việc "+(i+1):(ok?"Hoàn thành, chạm để bỏ đánh dấu. ":"Đánh dấu xong. ")+t);
   Intent intent=new Intent(c,TasksWidget.class).setAction(TOGGLE+i);
   v.setOnClickPendingIntent(ROWS[i],empty?edit:PendingIntent.getBroadcast(c,id,intent,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  }
  v.setTextViewText(R.id.label,"Việc cần làm"+(total>0?"   "+checked+"/"+total:""));return v;
 }
 @Override public void onReceive(Context c,Intent i){
  for(int k=0;k<3;k++)if((TOGGLE+k).equals(i.getAction())){toggle(c,k);return;}
  super.onReceive(c,i);
 }
}
