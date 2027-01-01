package vn.luuly.arcwidgets;

import android.app.*;
import android.content.*;
import android.os.*;
import android.service.notification.*;
import java.util.*;
import java.text.SimpleDateFormat;

/** Opt-in. Only reads active alerts from one explicitly selected mail handler. No message database. */
public final class MailListener extends NotificationListenerService {
 static final class Row {
  final String title,text; final long time; final PendingIntent open;
  Row(String t,String s,long n,PendingIntent p){title=t;text=s;time=n;open=p;}
 }
 static final class Snapshot {
  final int count;final long latest;final String title;
  final List<Row> rows;
  Snapshot(int n,long time,String t,List<Row> entries){count=n;latest=time;title=t;rows=Collections.unmodifiableList(entries);}
  String time(){return at(latest);}
 }
 static String at(long when){return new SimpleDateFormat(android.text.format.DateUtils.isToday(when)?"HH:mm":"dd/MM HH:mm",Locale.getDefault()).format(new Date(when));}
 private static MailListener live;
 private static volatile Snapshot value;
 private static volatile String bound="";
 private final Handler main=new Handler(Looper.getMainLooper());
 private final Runnable read=()->scan();
 static boolean granted(Context c){
  try{return c.getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(c,MailListener.class));}
  catch(RuntimeException ex){return false;}
 }
 static String pkg(Context c){return GlassWidget.prefs(c).getString("mail_app","");}
 static boolean enabled(Context c){return !pkg(c).isEmpty()&&GlassWidget.prefs(c).getBoolean("alerts",false);}
 static Snapshot now(Context c){
  return enabled(c)&&pkg(c).equals(bound)&&granted(c)?value:null;
 }
 static String clean(CharSequence seq,int max){
  if(seq==null)return "";
  String s=seq.toString().replaceAll("[\\p{Cntrl}\\p{Cf}\\s]+"," ").trim();
  // Only allow a stand-alone academic year with explicit context. Keep other numeric strings private.
  boolean academic=s.matches("(?iu)^(?:tuyển sinh|lịch thi năm|năm học) (?:19|20)[0-9]{2}$");
  if(!academic&&s.matches("(?iu).*(?:\\p{Nd}{4,}|\\bOTP\\b|one.time (?:password|code)|verification code|mã (?:xác|đăng|bảo|dùng)|mật khẩu|passcode|验证码).*"))return "";
  int end=Math.min(s.length(),max);if(end>0&&Character.isHighSurrogate(s.charAt(end-1)))end--;
  return s.substring(0,end);
 }
 static Snapshot summarize(StatusBarNotification[] alerts,String pkg,boolean showTitle){
  return summarize(alerts,pkg,showTitle,false);
 }
 static Snapshot summarize(StatusBarNotification[] alerts,String pkg,boolean showTitle,boolean showBody){
  if(alerts==null||pkg.isEmpty())return null;
  HashSet<String> groupKeys=new HashSet<>(),ids=new HashSet<>();
  ArrayList<StatusBarNotification> kept=new ArrayList<>();
  for(int pass=0;pass<2;pass++)for(StatusBarNotification e:alerts){
   if(e==null||!pkg.equals(e.getPackageName())||!android.os.Process.myUserHandle().equals(e.getUser())||e.isOngoing())continue;
   Notification a=e.getNotification();if(a==null||(a.flags&Notification.FLAG_FOREGROUND_SERVICE)!=0)continue;
   String category=a.category;
   if(Notification.CATEGORY_PROGRESS.equals(category)||Notification.CATEGORY_SERVICE.equals(category)||Notification.CATEGORY_TRANSPORT.equals(category)||Notification.CATEGORY_SYSTEM.equals(category))continue;
   boolean summary=(a.flags&Notification.FLAG_GROUP_SUMMARY)!=0;
   if(summary!=(pass==1)||!ids.add(e.getKey()))continue;
   if(!summary){if(e.isGroup())groupKeys.add(e.getGroupKey());}
   else if(!groupKeys.add(e.getGroupKey()))continue;
   kept.add(e);
  }
  kept.sort((a,b)->Long.compare(b.getPostTime(),a.getPostTime()));
  ArrayList<Row> rows=new ArrayList<>();String title="";
  if(showTitle)for(StatusBarNotification e:kept){
   if(rows.size()>=36)break;
   Notification n=e.getNotification();long time=e.getPostTime();
   if(n.visibility==Notification.VISIBILITY_SECRET||n.extras==null)continue;
   try{
    String sender=clean(n.extras.getCharSequence(Notification.EXTRA_TITLE),72);
    if(kept.get(0)==e)title=sender;
    PendingIntent p=n.contentIntent;
    if(p!=null&&(Build.VERSION.SDK_INT<31||!p.isActivity()||!pkg.equals(p.getCreatorPackage())||!android.os.Process.myUserHandle().equals(p.getCreatorUserHandle())))p=null;
    if(showBody){
     CharSequence[] lines=n.extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);
     if(lines!=null&&lines.length>1){
      Set<String> seen=new HashSet<>();
      for(CharSequence line:lines){
       if(rows.size()==36)break;
       String s=clean(line,170);
       if(!s.isEmpty()&&seen.add(s))rows.add(new Row(sender.isEmpty()?"Thư mới":sender,s,time,p));
      }
      continue;
     }
    }
    if(sender.isEmpty())continue;
    String body="";
    if(showBody){
     String subject=clean(n.extras.getCharSequence(Notification.EXTRA_TEXT),150);
     String big=clean(n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT),180);
     body=subject.isEmpty()||big.startsWith(subject)?big:subject;
     if(body.equals(sender))body="";
    }
    rows.add(new Row(sender,body,time,p));
   }catch(RuntimeException invalidExtras){/* One malformed alert must not hide the others. */}
  }
  return new Snapshot(kept.size(),kept.isEmpty()?0:kept.get(0).getPostTime(),title,rows);
 }
 private void scan(){
  if(live!=this)return;
  value=null;bound="";
  if(enabled(this)&&granted(this))try{
   String id=pkg(this);value=summarize(getActiveNotifications(),id,GlassWidget.prefs(this).getBoolean("mail_title",false),GlassWidget.prefs(this).getBoolean("mail_body",false));bound=id;
  }catch(RuntimeException unavailable){value=null;}
  update(this);
 }
 static void update(Context c){
  GlassWidget.update(c,new MailWidget(),new DayWidget(),new InboxWidget());
  if(WidgetPage.mailChange!=null)WidgetPage.mailChange.run();
 }
 public static void sync(Context c,boolean bind){
  value=null;bound="";
  if(live!=null){live.main.removeCallbacks(live.read);live.scan();return;}
  if(enabled(c)&&bind&&granted(c))try{requestRebind(new ComponentName(c,MailListener.class));}catch(RuntimeException ignored){}
  update(c);
 }
 @Override public void onListenerConnected(){super.onListenerConnected();live=this;scan();}
 private void clear(){
  main.removeCallbacks(read);if(live==this){live=null;value=null;bound="";update(this);}
 }
 @Override public void onListenerDisconnected(){clear();super.onListenerDisconnected();}
 @Override public void onDestroy(){clear();super.onDestroy();}
 private void changed(StatusBarNotification n){
  if(live==this&&enabled(this)&&n!=null&&n.getPackageName().equals(pkg(this))){main.removeCallbacks(read);main.postDelayed(read,220);}
 }
 @Override public void onNotificationPosted(StatusBarNotification sbn){changed(sbn);}
 @Override public void onNotificationRemoved(StatusBarNotification sbn){changed(sbn);}
}
