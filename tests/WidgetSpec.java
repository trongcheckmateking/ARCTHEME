package vn.luuly.arcwidgets;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.widget.*;
import android.view.*;
import android.service.notification.*;
import java.util.*;
import android.provider.*;
import vn.luuly.arcplus.R;
import vn.luuly.arcplus.ArcSpec;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WidgetSpec {
 final Context app=RuntimeEnvironment.getApplication();
 static final String MAIL="com.google.android.gm";
 StatusBarNotification sample(String pkg,int id,String text,boolean summary,int flag){
  Notification n=new Notification.Builder(app,"mail").setGroup("mail").setCategory(Notification.CATEGORY_EMAIL).build();
  n.extras=new Bundle();n.extras.putCharSequence(Notification.EXTRA_TITLE,text);
  n.flags=flag|(summary?Notification.FLAG_GROUP_SUMMARY:0);n.visibility=Notification.VISIBILITY_PRIVATE;
  return new StatusBarNotification(pkg,pkg,id,"",456,34,0,n,android.os.Process.myUserHandle(),1000L*id);
 }
 @Test public void alerts(){
  assertFalse(MailListener.enabled(app));assertNull(MailListener.now(app));
  StatusBarNotification[] active={sample("org.example.unrelated",9,"Outside",false,0),sample(MAIL,1,"Summary",true,0),sample(MAIL,2,"First",false,0),sample(MAIL,3,"Last",false,0),sample(MAIL,5,"Sync",false,Notification.FLAG_ONGOING_EVENT)};
  MailListener.Snapshot a=MailListener.summarize(active,MAIL,false);assertEquals(2,a.count);assertEquals(3000L,a.latest);assertEquals("",a.title);
  assertEquals("Last",MailListener.summarize(active,MAIL,true).title);
  assertEquals(1,MailListener.summarize(new StatusBarNotification[]{active[1]},MAIL,true).count);
  assertEquals(0,MailListener.summarize(new StatusBarNotification[0],MAIL,false).count);
  assertEquals("",MailListener.summarize(new StatusBarNotification[]{sample(MAIL,1,"Code 234585",false,0)},MAIL,true).title);
  active[3].getNotification().visibility=Notification.VISIBILITY_SECRET;
  assertEquals("",MailListener.summarize(active,MAIL,true).title);
  assertEquals(79,BatteryReading.percentage(790,1000));assertEquals(-1,BatteryReading.percentage(30,0));
 }
 static StatusBarNotification message(Context c,int id,String who,String body,int minutes){
  Notification n=new Notification.Builder(c,"email").setGroup("m").setCategory(Notification.CATEGORY_EMAIL).build();
  n.extras=new Bundle();n.extras.putCharSequence(Notification.EXTRA_TITLE,who);n.extras.putCharSequence(Notification.EXTRA_TEXT,body);
  n.visibility=Notification.VISIBILITY_PRIVATE;
  return new StatusBarNotification(MAIL,MAIL,id,"",456,34,0,n,android.os.Process.myUserHandle(),java.time.Instant.parse("2026-12-25T02:41:00Z").toEpochMilli()-60000L*minutes);
 }
 static StatusBarNotification[] fixture(Context c){
  return new StatusBarNotification[]{
   message(c,1,"Nhóm dự án","Lịch họp chiều nay lúc 14 giờ",74),
   message(c,2,"ELIT TDTU","Lịch học tuần tới đã được cập nhật",3),
   message(c,3,"Minh Anh","Mình gửi lại bản thiết kế đã chỉnh màu",28),
   message(c,4,"Thư viện","Xác nhận gia hạn sách",109)};
 }
 public static void demoInbox(vn.luuly.arcplus.Panel a){
  View old=a.frame.findViewById(R.id.mrow0);assertNotNull(old);
  while(old.getId()!=R.id.widget_root)old=(View)old.getParent();
  FrameLayout parent=(FrameLayout)old.getParent();
  ViewGroup.LayoutParams size=old.getLayoutParams();
  GlassWidget.prefs(a).edit().putString("mail_name","Gmail · Mẫu").putString("mail_app",MAIL).putInt(WidgetSkin.KEY,1).apply();
  MailListener.Snapshot example=MailListener.summarize(fixture(a),MAIL,true,true);
  View demo=new InboxWidget().render(a,10010,example,0).apply(a,parent);parent.removeView(old);parent.addView(demo,size);
  assertTrue(((TextView)demo.findViewById(R.id.msender0)).getText().toString().contains("ELIT"));
 }
 @Test public void privacyAndPaging() throws Exception{
  StatusBarNotification[] entries=fixture(app);
  assertTrue(MailListener.summarize(entries,MAIL,false,true).rows.isEmpty());
  assertTrue(MailListener.summarize(entries,MAIL,true,false).rows.get(0).text.isEmpty());
  MailListener.Snapshot shown=MailListener.summarize(entries,MAIL,true,true);
  assertEquals(4,shown.rows.size());assertEquals("ELIT TDTU",shown.rows.get(0).title);
  assertTrue(shown.rows.get(0).text.contains("Lịch học"));assertNull(shown.rows.get(0).open);
  FrameLayout parent=new FrameLayout(app);InboxWidget inbox=new InboxWidget();
  View v=inbox.render(app,48,shown,1).apply(app,parent);
  assertEquals("Thư viện",((TextView)v.findViewById(R.id.msender0)).getText().toString());
  assertTrue(v.findViewById(R.id.mrow0).isClickable());
  assertTrue(v.findViewById(R.id.mbox).isClickable());
  assertEquals(View.INVISIBLE,v.findViewById(R.id.mrow1).getVisibility());
  inbox.render(app,48,null,0).reapply(app,v);
  assertEquals(View.GONE,v.findViewById(R.id.mrow0).getVisibility());
  assertEquals("",((TextView)v.findViewById(R.id.msender0)).getText().toString());
  entries[1].getNotification().visibility=Notification.VISIBILITY_SECRET;
  entries[2].getNotification().extras.putCharSequence(Notification.EXTRA_TEXT,"OTP 54 65 67");
  shown=MailListener.summarize(entries,MAIL,true,true);assertEquals(3,shown.rows.size());assertTrue(shown.rows.get(0).text.isEmpty());
  StatusBarNotification sum=sample(MAIL,2,"Hộp thư",true,0);
  sum.getNotification().extras.putCharSequenceArray(Notification.EXTRA_TEXT_LINES,new CharSequence[]{"Thiết kế","Lịch thi","Lịch thi","Mã xác minh"});
  assertEquals(2,MailListener.summarize(new StatusBarNotification[]{sum},MAIL,true,true).rows.size());
  assertTrue(MailListener.summarize(new StatusBarNotification[]{sum},MAIL,true,false).rows.get(0).text.isEmpty());
 }
 @Test public void nativeBoxWithoutProvider(){
  GlassWidget.prefs(app).edit().putString("mail_name","Gmail").putString("mail_app",MAIL).apply();
  try(org.robolectric.android.controller.ActivityController<MailBoxActivity> ctl=Robolectric.buildActivity(MailBoxActivity.class).setup()){
   MailBoxActivity a=ctl.get();assertNotNull(a.body);
   assertTrue((a.getWindow().getAttributes().flags&WindowManager.LayoutParams.FLAG_SECURE)!=0);
   assertTrue(a.body.getChildCount()>1);
  }
 }
 @Test public void skins(){
  Bitmap custom=WidgetSkin.of(-2,true,true,false,0xffff8000,0xff00cbff);
  Bitmap reversed=WidgetSkin.of(-2,true,true,false,0xff00cbff,0xffff8000);
  assertNotEquals(custom.getPixel(90,100),reversed.getPixel(90,100));
  for(int i=0;i<24;i++)for(boolean light:new boolean[]{false,true}){
   Bitmap plate=WidgetSkin.of(i,light,true,true);
   assertEquals(0,Color.alpha(plate.getPixel(0,0)));
   assertTrue(Color.alpha(plate.getPixel(200,140))>=200);
  }
 }
 @Test public void widgets()throws Exception{
  GlassWidget[] cards={new DayWidget(),new ClockWidget(),new DateWidget(),new NoteWidget(),new QuickWidget(),new BatteryWidget(),new PhotoWidget(),new MailWidget(),new AudioWidget(),new MonthWidget(),new InboxWidget()};
  int i=0;for(boolean light:new boolean[]{false,true}){
   GlassWidget.prefs(app).edit().putBoolean("light_glass",light).apply();
   for(GlassWidget item:cards){
    FrameLayout holder=new FrameLayout(app);
    View v=item.views(app,100+i++).apply(app,holder);
    assertTrue(item.getClass().getSimpleName(),v.isClickable());
    assertTrue(v.findViewById(R.id.value)!=null);
    ArcSpec.snap(v, item.wide()?900:411,item instanceof MonthWidget||item instanceof InboxWidget?655:360,item.getClass().getSimpleName()+(light?"2":""));
    if(item instanceof DayWidget){assertTrue(v.findViewById(R.id.day_mail).isClickable());assertTrue(v.findViewById(R.id.day_power).isClickable());}
    if(item instanceof MailWidget||item instanceof AudioWidget||item instanceof QuickWidget||item instanceof PhotoWidget)assertTrue(v.findViewById(R.id.action_button).isClickable());
   }
  }
  assertEquals(22,i);System.out.println("22 RemoteViews inflated, measured and rendered");
 }
 @Test public void routes(){
  GlassWidget.prefs(app).edit().putString("quick_app","demo.music").apply();
  String[][] list={{"CLOCK",AlarmClock.ACTION_SHOW_ALARMS},{"BATTERY",Intent.ACTION_POWER_USAGE_SUMMARY},{"AUDIO",Settings.ACTION_BLUETOOTH_SETTINGS},{"DATE",Intent.ACTION_VIEW},{"COMPOSE",Intent.ACTION_SENDTO},{"MAIL",Intent.ACTION_MAIN},{"MAILSETUP",null},{"NOTE",null},{"QUICK",null}};
  for(String[] q:list){
   Intent intent=new Intent(app,WidgetActionActivity.class).setAction("vn.luuly.arcwidgets."+q[0]);
   WidgetActionActivity a=Robolectric.buildActivity(WidgetActionActivity.class,intent).create().get();Intent launched=Shadows.shadowOf(a).getNextStartedActivity();
   assertNotNull(q[0],launched);assertEquals(q[0],q[1],launched.getAction());
  }
 }
}
