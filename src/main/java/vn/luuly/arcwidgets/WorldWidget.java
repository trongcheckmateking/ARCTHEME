package vn.luuly.arcwidgets;

import android.content.Context;
import android.widget.RemoteViews;
import vn.luuly.arcplus.R;

public final class WorldWidget extends GlassWidget {
 static final String[] CITY={"Việt Nam","Tokyo","Seoul","Bắc Kinh","Singapore","Bangkok","Đài Bắc","Dubai","Paris","London","Berlin","New York","Los Angeles","Sydney","Toronto","New Delhi","UTC"};
 static final String[] ZONE={"Asia/Ho_Chi_Minh","Asia/Tokyo","Asia/Seoul","Asia/Shanghai","Asia/Singapore","Asia/Bangkok","Asia/Taipei","Asia/Dubai","Europe/Paris","Europe/London","Europe/Berlin","America/New_York","America/Los_Angeles","Australia/Sydney","America/Toronto","Asia/Kolkata","UTC"};
 static int city(Context c,int index){
  int pos=prefs(c).getInt("zone_"+index,index);return pos>=0&&pos<CITY.length?pos:index;
 }
 @Override int layout(){return R.layout.widget_world;}
 @Override boolean wide(){return true;}
 @Override RemoteViews views(Context c,int id){
  RemoteViews v=super.views(c,id);
  int a=city(c,0),b=city(c,1);
  v.setTextViewText(R.id.label,CITY[a]);v.setTextViewText(R.id.city_two,CITY[b]);
  for(int key:new int[]{R.id.value,R.id.day_here})v.setString(key,"setTimeZone",ZONE[a]);
  for(int key:new int[]{R.id.time_two,R.id.day_there})v.setString(key,"setTimeZone",ZONE[b]);
  for(int key:new int[]{R.id.day_here,R.id.day_there,R.id.city_two})
   v.setTextColor(key,light(c)?0xff153c41:0xffcbe9ff);
  v.setTextColor(R.id.time_two,light(c)?0xff075546:0xffa7ffe5);
  v.setOnClickPendingIntent(R.id.widget_root,WidgetActions.open(c,id,"WORLD"));
  for(int key:new int[]{R.id.value,R.id.time_two})v.setOnClickPendingIntent(key,WidgetActions.open(c,id,"CLOCK"));
  return v;
 }
}
