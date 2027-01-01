package vn.luuly.arcwidgets;

import android.content.Context;
import android.widget.RemoteViews;
import vn.luuly.arcplus.R;

/** Open the system controls. The user chooses any setting changes. */
public final class SwitchesWidget extends GlassWidget {
 @Override int layout(){return R.layout.widget_switches;}
 @Override boolean wide(){return true;}
 @Override RemoteViews views(Context c,int id){
  RemoteViews v=super.views(c,id);
  int[] keys={R.id.label,R.id.value,R.id.sound,R.id.screen};
  String[] actions={"WIFI","BLUETOOTH","SOUND","SCREEN"};
  for(int k=0;k<keys.length;k++){
   v.setTextColor(keys[k],light(c)?0xff102735:0xffecfffb);
   v.setOnClickPendingIntent(keys[k],WidgetActions.open(c,id,actions[k]));
  }
  return v;
 }
}
