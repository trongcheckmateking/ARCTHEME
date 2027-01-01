package vn.luuly.arcwidgets;
import android.app.*;
import android.content.*;
import android.provider.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

public final class WidgetActionActivity extends Activity {
 @Override public void onCreate(Bundle state){
  super.onCreate(state);String raw=getIntent().getAction();
  try{
   if(raw==null||!raw.startsWith("vn.luuly.arcwidgets."))return;
   String a=raw.substring(raw.lastIndexOf('.')+1);
   SharedPreferences options=GlassWidget.prefs(this);
   String chosen=options.getString(a.toLowerCase(java.util.Locale.ROOT)+"_app","");
   if(a.equals("BATTERY")||a.equals("DASH"))GlassWidget.update(this,new BatteryWidget(),new DayWidget());
   if(a.equals("AUDIO"))GlassWidget.update(this,new AudioWidget());
   if(!a.equals("QUICK")&&launch(chosen))return;
   switch(a){
    case "TASKS":case "WORLD":case "COUNTDOWN":choose(a);return;
    case "STORAGE":settings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS);return;
    case "WIFI":settings(Settings.ACTION_WIFI_SETTINGS);return;
    case "SOUND":settings(Settings.ACTION_SOUND_SETTINGS);return;
    case "SCREEN":settings(Settings.ACTION_DISPLAY_SETTINGS);return;
    case "EVENTDATE":{
     java.time.LocalDate d=CountdownWidget.date(this);
     if(d==null){choose("COUNTDOWN");return;}
     long date=d.atTime(12,0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
     if(!go(new Intent(Intent.ACTION_VIEW,ContentUris.withAppendedId(Uri.parse("content://com.android.calendar/time"),date))))choose("COUNTDOWN");
     return;
    }
    case "BATTERY":
     if(go(new Intent(Intent.ACTION_POWER_USAGE_SUMMARY))||go(new Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)))return;
     if(go(new Intent(Settings.ACTION_SETTINGS)))toast("Chọn Pin trong Cài đặt.");else toast("Không mở được Cài đặt.");return;
    case "CLOCK":
     if(go(new Intent(AlarmClock.ACTION_SHOW_ALARMS))||launch("com.coloros.alarmclock")||launch("com.oplus.alarmclock")||launch("com.android.deskclock")||launch("com.google.android.deskclock"))return;
     choose("CLOCK");return;
    case "DATE":
     if(go(new Intent(Intent.ACTION_VIEW,ContentUris.withAppendedId(Uri.parse("content://com.android.calendar/time"),System.currentTimeMillis())))||go(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_CALENDAR))||launch("com.android.calendar")||launch("com.google.android.calendar"))return;
     choose("DATE");return;
    case "BOX":
     if(!MailListener.pkg(this).isEmpty()&&go(new Intent(this,MailBoxActivity.class)))return;
     choose("MAIL");return;
    case "MAILSETUP":choose("MAIL");return;
    case "MAIL":
     if(go(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_EMAIL))||launch("com.google.android.gm")||launch("com.microsoft.office.outlook"))return;
     choose("MAIL");return;
    case "COMPOSE":
     Intent mail=new Intent(Intent.ACTION_SENDTO,Uri.parse("mailto:"));
     if(!MailListener.pkg(this).isEmpty()&&go(new Intent(mail).setPackage(MailListener.pkg(this))))return;
     if(!go(mail))toast("Chưa có ứng dụng soạn thư.");return;
    case "BLUETOOTH":case "AUDIO":
     if(!go(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)))toast("Không mở được Bluetooth.");return;
    case "LOCKET":
     if(!launch("com.locket.Locket"))toast("Chưa tìm thấy Locket.");return;
    case "GALLERY":
     if(launch("com.coloros.gallery3d")||launch("com.oplus.gallery")||launch("com.google.android.apps.photos")||go(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN,Intent.CATEGORY_APP_GALLERY)))return;
     choose("GALLERY");return;
    case "APP":if(!launch(options.getString("quick_app","")))choose("QUICK");return;
    case "NOTE":case "PHOTO":case "QUICK":case "EDITNOTE":choose(a);return;
   }
  }finally{finish();}
 }
 void settings(String action){
  if(!go(new Intent(action))&&!go(new Intent(Settings.ACTION_SETTINGS)))toast("Không mở được Cài đặt.");
 }
 void choose(String type){go(new Intent(this,vn.luuly.arcplus.MainActivity.class).putExtra("widget",type));}
 boolean launch(String pkg){
  if(pkg==null||pkg.isEmpty()||pkg.equals(getPackageName()))return false;
  try{Intent intent=getPackageManager().getLaunchIntentForPackage(pkg);
   if(intent!=null)intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
   return intent!=null&&go(intent);}catch(RuntimeException ex){return false;}
 }
 boolean go(Intent i){try{startActivity(i);return true;}catch(RuntimeException ex){return false;}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
