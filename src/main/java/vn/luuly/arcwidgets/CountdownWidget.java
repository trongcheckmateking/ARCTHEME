package vn.luuly.arcwidgets;

import android.content.*;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import vn.luuly.arcplus.R;

public final class CountdownWidget extends GlassWidget {
 static final String TITLE="event_title",DAY="event_day";
 static LocalDate date(Context c){
  try{return LocalDate.parse(prefs(c).getString(DAY,""));}catch(java.time.DateTimeException ex){return null;}
 }
 static String distance(LocalDate today,LocalDate target){
  if(target==null)return "Chọn ngày";
  long n=ChronoUnit.DAYS.between(today,target);
  return n==0?"Hôm nay":n>0?"Còn "+n+" ngày":"Đã qua "+(-n)+" ngày";
 }
 static String display(LocalDate d){return d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy",java.util.Locale.ROOT));}
 @Override int layout(){return R.layout.widget_countdown;}
 @Override boolean wide(){return true;}
 @Override RemoteViews views(Context c,int id){
  RemoteViews v=super.views(c,id);LocalDate d=date(c);
  v.setTextViewText(R.id.label,prefs(c).getString(TITLE,"Đếm ngược"));
  v.setTextViewText(R.id.value,distance(LocalDate.now(),d));
  v.setTextViewText(R.id.detail,d==null?"Chạm để tạo mốc":display(d)+"   ·   Xem lịch");
  v.setTextColor(R.id.detail,light(c)?0xff18484a:0xffc7ffef);
  v.setTextColor(R.id.edit_date,light(c)?0xff122934:0xffeefffa);
  v.setOnClickPendingIntent(R.id.widget_root,WidgetActions.open(c,id,"COUNTDOWN"));
  v.setOnClickPendingIntent(R.id.detail,WidgetActions.open(c,id,d==null?"COUNTDOWN":"EVENTDATE"));
  return v;
 }
 @Override public void onReceive(Context c,Intent i){
  String a=i.getAction();
  if(Intent.ACTION_TIMEZONE_CHANGED.equals(a)||Intent.ACTION_TIME_CHANGED.equals(a)||Intent.ACTION_DATE_CHANGED.equals(a)){update(c,this);return;}
  super.onReceive(c,i);
 }
}
