package vn.luuly.arcwidgets;

import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.service.notification.StatusBarNotification;
import java.time.*;
import java.util.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import org.robolectric.android.controller.ActivityController;
import vn.luuly.arcplus.MainActivity;
import vn.luuly.arcplus.R;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ArcAuditSpec {
 final Context c=RuntimeEnvironment.getApplication();
 final SharedPreferences prefs=GlassWidget.prefs(c);
 @Before public void before(){prefs.edit().clear().commit();}
 static final String MAIL="com.google.android.gm";
 static String label(View root,int id){return ((TextView)root.findViewById(id)).getText().toString();}
 View inflate(RemoteViews r){return r.apply(c,new FrameLayout(c));}
 @Test public void freeSpaceAfterRetry(){
  java.io.File file=Environment.getDataDirectory();StorageWidget w=new StorageWidget();
  ShadowStatFs.registerStats(file,0,0,0);
  View root=inflate(w.views(c,7));
  assertEquals("Mở cài đặt",label(root,R.id.value));assertEquals(View.INVISIBLE,root.findViewById(R.id.progress).getVisibility());
  ShadowStatFs.registerStats(file,62500000,20000000,20000000);
  RemoteViews valid=w.views(c,7);valid.reapply(c,root);
  ProgressBar bar=root.findViewById(R.id.progress);View fresh=inflate(valid);
  System.out.println("AUDIT storage: "+label(root,R.id.value)+" pct="+bar.getProgress()+" reused="+bar.getVisibility()+" fresh="+fresh.findViewById(R.id.progress).getVisibility());
  assertEquals(View.VISIBLE,fresh.findViewById(R.id.progress).getVisibility());assertEquals(68,bar.getProgress());
  assertEquals("Bar must become visible on reapply",View.VISIBLE,bar.getVisibility());
 }
 @Test public void normalYearInMail(){
  StatusBarNotification msg=WidgetSpec.message(c,1,"Nhà trường","Lịch thi năm 2027",8);
  MailListener.Snapshot x=MailListener.summarize(new StatusBarNotification[]{msg},MAIL,true,true);
  assertEquals(1,x.count);assertEquals(1,x.rows.size());assertEquals("Nhà trường",x.rows.get(0).title);
  System.out.println("AUDIT mail: test subject length="+x.rows.get(0).text.length());
  assertEquals("Lịch thi năm 2027",x.rows.get(0).text);
 }
 @Test public void mailTitleWithYear(){
  StatusBarNotification msg=WidgetSpec.message(c,1,"Tuyển sinh 2027","Đã có lịch",8);
  MailListener.Snapshot x=MailListener.summarize(new StatusBarNotification[]{msg},MAIL,true,true);
  System.out.println("AUDIT year: count="+x.count+" rows="+x.rows.size());
  assertEquals(1,x.count);assertEquals(1,x.rows.size());
 }
 @Test public void noDateOrSecretCrossTalk(){
  StatusBarNotification secret=WidgetSpec.message(c,1,"Thông báo riêng","Ví dụ riêng tư",3);
  secret.getNotification().visibility=Notification.VISIBILITY_SECRET;
  StatusBarNotification normal=WidgetSpec.message(c,2,"Nhà trường","Lịch thi tháng tới",6);
  StatusBarNotification[] input={secret,normal};
  assertTrue(MailListener.summarize(input,MAIL,false,true).rows.isEmpty());
  assertEquals("",MailListener.summarize(input,MAIL,true,false).rows.get(0).text);
  MailListener.Snapshot x=MailListener.summarize(input,MAIL,true,true);
  assertEquals(1,x.rows.size());assertEquals("Lịch thi tháng tới",x.rows.get(0).text);
  assertEquals("",MailListener.clean("Mã xác nhận 111111",120));
  assertEquals("",MailListener.clean("OTP 2027",120));
  assertEquals("",MailListener.clean("2027",120));
  assertEquals("",MailListener.clean("Tuyển sinh 2027 1234",120));
  assertEquals(0,MailListener.summarize(input,"test.invalid",true,true).count);
  System.out.println("AUDIT mail: private modes, hidden alert, unrelated app, normal body, verification redaction OK");
 }
 @Test public void agendaDateRange(){
  LocalDate d=LocalDate.of(2027,12,31);
  for(int days=-365;days<=365;days++){
   String exp=days<0?"Đã qua "+(-days)+" ngày":days==0?"Hôm nay":"Còn "+days+" ngày";
   assertEquals(exp,CountdownWidget.distance(d,d.plusDays(days)));
  }
  System.out.println("AUDIT date: 731 day offsets OK");
 }
 @Test public void checklistTwoCopies(){
  TasksWidget w=new TasksWidget();TasksWidget.store(c,new String[]{"Nộp bài","Đọc sách",""});
  View first=inflate(w.views(c,21)),second=inflate(w.views(c,22));
  assertTrue(label(first,R.id.label).endsWith("0/2"));assertTrue(label(second,R.id.label).endsWith("0/2"));
  w.onReceive(c,new Intent(TasksWidget.TOGGLE+0));
  w.views(c,21).reapply(c,first);w.views(c,22).reapply(c,second);
  assertTrue(label(first,R.id.label).endsWith("1/2"));assertTrue(label(second,R.id.label).endsWith("1/2"));
  TasksWidget.store(c,new String[]{"Nộp bài","Đọc sách","Đặt vé"});assertTrue(TasksWidget.done(c,0));
  System.out.println("AUDIT tasks: both copies share completion, unchanged task preserved");
 }
 @Test public void allClockPairs(){
  WorldWidget w=new WorldWidget();int count=0;
  for(int i=0;i<WorldWidget.CITY.length;i++)for(int j=0;j<WorldWidget.CITY.length;j++){
   prefs.edit().putInt("zone_0",i).putInt("zone_1",j).apply();
   View tile=inflate(w.views(c,9));
   assertEquals(WorldWidget.ZONE[i],((TextClock)tile.findViewById(R.id.value)).getTimeZone());
   assertEquals(WorldWidget.ZONE[j],((TextClock)tile.findViewById(R.id.time_two)).getTimeZone());
   count++;
  }
  System.out.println("AUDIT clock: "+count+" city pairs mapped");
 }
 EditText field(View a){
  if(a instanceof EditText)return (EditText)a;
  if(a instanceof ViewGroup){ViewGroup g=(ViewGroup)a;for(int n=0;n<g.getChildCount();n++){EditText v=field(g.getChildAt(n));if(v!=null)return v;}}
  return null;
 }
 @Test public void taskDraftRecreation(){
  Intent edit=new Intent(c,MainActivity.class).putExtra("widget","TASKS");
  try(ActivityController<MainActivity> ctrl=Robolectric.buildActivity(MainActivity.class,edit).setup()){
   AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();
   assertTrue("No editor on first launch",d!=null&&d.isShowing());
   EditText e=field(d.getWindow().getDecorView());assertNotNull(e);
   e.setText("Ôn bài giữa kỳ");assertEquals("",TasksWidget.task(c,0));
   ctrl.recreate();idle();
   AlertDialog next=ShadowAlertDialog.getLatestAlertDialog();
   boolean reopened=next!=null&&next.isShowing()&&next!=d;
   System.out.println("AUDIT recreate: reopened="+reopened+", persisted="+!TasksWidget.task(c,0).isEmpty());
   assertTrue("No restored editor after recreation",reopened);
   assertEquals("Ôn bài giữa kỳ",field(next.getWindow().getDecorView()).getText().toString());
  }
 }
 @Test public void taskSaveFromWidget(){
  Intent edit=new Intent(c,MainActivity.class).putExtra("widget","TASKS");
  try(ActivityController<MainActivity> ctrl=Robolectric.buildActivity(MainActivity.class,edit).setup()){
   AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertTrue(d.isShowing());
   field(d.getWindow().getDecorView()).setText("  Ôn bài giữa kỳ  ");d.getButton(-1).performClick();idle();
   assertEquals("Ôn bài giữa kỳ",TasksWidget.task(c,0));
   ctrl.recreate();idle();assertEquals("Ôn bài giữa kỳ",TasksWidget.task(c,0));
   System.out.println("AUDIT save: saved task retained after recreation");
  }
 }

 void idle(){Shadows.shadowOf(Looper.getMainLooper()).idleFor(350,java.util.concurrent.TimeUnit.MILLISECONDS);}
 @Test public void normalRotation(){
  Intent edit=new Intent(c,MainActivity.class).putExtra("widget","TASKS");
  try(ActivityController<MainActivity> ctrl=Robolectric.buildActivity(MainActivity.class,edit).setup()){
   idle();AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertTrue(d.isShowing());
   field(d.getWindow().getDecorView()).setText("Ôn bài giữa kỳ");
   android.content.res.Configuration cfg=new android.content.res.Configuration(ctrl.get().getResources().getConfiguration());
   cfg.orientation=android.content.res.Configuration.ORIENTATION_LANDSCAPE;
   cfg.screenWidthDp=895;cfg.screenHeightDp=411;
   ctrl.configurationChange(cfg);idle();
   AlertDialog next=ShadowAlertDialog.getLatestAlertDialog();
   System.out.println("AUDIT rotation: sameDialog="+(next==d)+" showing="+next.isShowing());
   assertTrue(next.isShowing());assertEquals("Ôn bài giữa kỳ",field(next.getWindow().getDecorView()).getText().toString());
  }
 }
 @Test public void cancelEdit(){
  TasksWidget.store(c,new String[]{"Việc cũ","",""});
  try(ActivityController<MainActivity> ctrl=Robolectric.buildActivity(MainActivity.class,new Intent(c,MainActivity.class).putExtra("widget","TASKS")).setup()){
   idle();AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertTrue(d.isShowing());
   field(d.getWindow().getDecorView()).setText("Việc mới");d.getButton(-2).performClick();idle();
   assertEquals("Việc cũ",TasksWidget.task(c,0));System.out.println("AUDIT cancel: original value retained");
  }
 }
 @Test public void countdownDateTarget(){
  prefs.edit().putString(CountdownWidget.DAY,"2028-02-29").apply(); 
  Intent request=new Intent(c,WidgetActionActivity.class).setAction("vn.luuly.arcwidgets.EVENTDATE");
  WidgetActionActivity act=Robolectric.buildActivity(WidgetActionActivity.class,request).create().get();
  Intent to=Shadows.shadowOf(act).getNextStartedActivity();assertNotNull(to);assertEquals(Intent.ACTION_VIEW,to.getAction());
  long ms=Long.parseLong(to.getData().getLastPathSegment());
  assertEquals(LocalDate.of(2028,2,29),Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate());
  System.out.println("AUDIT calendar: leap day intent OK");
 }
}
