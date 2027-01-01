package vn.luuly.arcwidgets;
import vn.luuly.arcplus.R;
import android.app.AlarmManager;
import android.content.*;
import android.os.BatteryManager;
import android.widget.RemoteViews;

public final class DayWidget extends GlassWidget {
 @Override int layout(){return R.layout.widget_day;}
 @Override boolean wide(){return true;}
 static String alarm(Context c){
  try{AlarmManager.AlarmClockInfo next=c.getSystemService(AlarmManager.class).getNextAlarmClock();
   if(next!=null)return "Báo thức  "+new java.text.SimpleDateFormat("EEE HH:mm",java.util.Locale.getDefault()).format(new java.util.Date(next.getTriggerTime()));
  }catch(RuntimeException denied){}
  return "Đồng hồ";
 }
 @Override RemoteViews views(Context c,int id){
  RemoteViews out=super.views(c,id);boolean light=light(c);
  int accent=light?0xff074a46:0xff9bf8da;
  Intent battery=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
  int pct=battery==null?-1:BatteryReading.percentage(battery.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),battery.getIntExtra(BatteryManager.EXTRA_SCALE,-1));
  boolean plugged=battery!=null&&battery.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)>0;
  out.setTextViewText(R.id.day_power,(plugged?"Sạc   ":"Pin   ")+(pct<0?"—":pct+"%"));
  out.setTextViewText(R.id.day_alarm,alarm(c));
  MailListener.Snapshot v=MailListener.now(c);
  out.setTextViewText(R.id.day_mail,v==null?"Mở Mail":"Mail   "+v.count);
  for(int ix:new int[]{R.id.day_power,R.id.day_mail,R.id.day_alarm})out.setTextColor(ix,accent);
  out.setOnClickPendingIntent(R.id.widget_root,WidgetActions.open(c,id,"CLOCK"));
  out.setOnClickPendingIntent(R.id.day_power,WidgetActions.open(c,id,"BATTERY"));
  out.setOnClickPendingIntent(R.id.day_mail,WidgetActions.open(c,id,"MAIL"));
  out.setOnClickPendingIntent(R.id.label,WidgetActions.open(c,id,"DATE"));
  return out;
 }
}
