package vn.luuly.arcwidgets;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import vn.luuly.arcplus.R;
import static vn.luuly.arcwidgets.PetState.*;

/** Home only. The host plays a transparent strip without a floating service. */
public final class MewWidget extends AppWidgetProvider {
 static final int[] TRACKS={R.drawable.stroll_0,R.drawable.stroll_1,R.drawable.stroll_2,R.drawable.stroll_3};
 static RemoteViews views(Context c,int id){
  RemoteViews out=new RemoteViews(c.getPackageName(),R.layout.widget_mew);
  PetState p=current(c);
  if(!p.asleep&&p.reaction==NORMAL&&PetMotion.motionAllowed(c)&&MewOptions.animations(c))
   out.setImageViewResource(R.id.mew_walk,TRACKS[p.specie]);
  else if(MewOptions.animations(c))PetMotion.render(c,out,R.id.mew_walk,p,p.pose());
  else out.setImageViewBitmap(R.id.mew_walk,PetPortrait.get(p.specie,p.pose(),p.gear()));
  out.setContentDescription(R.id.mew_walk,(p.asleep?"Đánh thức ":"Vuốt ve ")+p.name);
  out.setOnClickPendingIntent(R.id.mew_walk,PendingIntent.getBroadcast(c,id,
    new Intent(c,PetWidget.class).setAction(PetMotion.TAP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
  return out;
 }
 public void onUpdate(Context c,AppWidgetManager m,int[] ids){
  for(int id:ids)m.updateAppWidget(id,views(c,id));
 }
 static void update(Context c){
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  if(m!=null)new MewWidget().onUpdate(c,m,m.getAppWidgetIds(new ComponentName(c,MewWidget.class)));
 }
}
