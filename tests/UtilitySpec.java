package vn.luuly.arcwidgets;

import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.provider.Settings;
import java.time.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import vn.luuly.arcplus.ArcSpec;
import vn.luuly.arcplus.R;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class UtilitySpec {
 final Context c=RuntimeEnvironment.getApplication();
 final SharedPreferences p=GlassWidget.prefs(c);
 @Before public void clear(){p.edit().clear().apply();}
 View view(GlassWidget item){return item.views(c,42).apply(c,new FrameLayout(c));}
 @Test public void tasks(){
  TasksWidget a=new TasksWidget();
  TasksWidget.store(c,new String[]{"  Nộp báo cáo  ","Mua sữa",""});
  assertEquals("Nộp báo cáo",TasksWidget.task(c,0));
  a.onReceive(c,new Intent(TasksWidget.TOGGLE+"0"));
  assertTrue(TasksWidget.done(c,0));assertFalse(TasksWidget.done(c,1));
  a.onReceive(c,new Intent(TasksWidget.TOGGLE+"2"));assertFalse(TasksWidget.done(c,2));
  assertTrue(((TextView)view(a).findViewById(R.id.label)).getText().toString().endsWith("1/2"));
  TasksWidget.store(c,new String[]{"Nộp báo cáo","Mua trà",""});
  assertTrue(TasksWidget.done(c,0));
  TasksWidget.store(c,new String[]{"Thay việc","Mua trà",""});assertFalse(TasksWidget.done(c,0));
 }
 @Test public void dateMath(){
  LocalDate d=LocalDate.of(2028,2,28);
  assertEquals("Còn 2 ngày",CountdownWidget.distance(d,d.plusDays(2)));
  assertEquals("Hôm nay",CountdownWidget.distance(d,d));
  assertEquals("Đã qua 1 ngày",CountdownWidget.distance(d,d.minusDays(1)));
  assertEquals("Chọn ngày",CountdownWidget.distance(d,null));
  p.edit().putString(CountdownWidget.DAY,"invalid").apply();assertNull(CountdownWidget.date(c));
 }
 @Test public void clocks(){
  for(String zone:WorldWidget.ZONE)assertNotNull(ZoneId.of(zone));
  p.edit().putInt("zone_0",9).putInt("zone_1",235).apply();
  View v=view(new WorldWidget());assertEquals("Europe/London",((TextClock)v.findViewById(R.id.value)).getTimeZone());
  assertEquals("Asia/Tokyo",((TextClock)v.findViewById(R.id.day_there)).getTimeZone());
  assertTrue(v.findViewById(R.id.time_two).isClickable());
 }
 @Test public void tiles()throws Exception{
  TasksWidget.store(c,new String[]{"Đọc 15 trang sách","Ôn từ vựng tiếng Anh","Gọi về nhà"});TasksWidget.toggle(c,0);
  p.edit().putString(CountdownWidget.DAY,LocalDate.now().plusDays(12).toString()).putString(CountdownWidget.TITLE,"Chuyến đi Đà Lạt").apply();
  java.io.File path=android.os.Environment.getDataDirectory();
  org.robolectric.shadows.ShadowStatFs.registerStats(path,0,0,0);
  assertEquals("Mở cài đặt",((TextView)view(new StorageWidget()).findViewById(R.id.value)).getText().toString());
  org.robolectric.shadows.ShadowStatFs.registerStats(path,62500000,20000000,20000000);
  assertEquals(68,((ProgressBar)view(new StorageWidget()).findViewById(R.id.progress)).getProgress());
  GlassWidget[] items={new TasksWidget(),new CountdownWidget(),new WorldWidget(),new StorageWidget(),new SwitchesWidget()};
  for(int i=0;i<items.length;i++){
   GlassWidget g=items[i];assertTrue(WidgetPage.accepts(1,i+11));
   for(int j=0;j<2;j++){
    p.edit().putBoolean("light_glass",j==1).apply();
    View v=view(g);assertNotNull(v.findViewById(R.id.label));
    ArcSpec.snap(v,924,g.tall()?645:390,"widget43-"+i+"-"+j);
    if(g instanceof SwitchesWidget)assertTrue(v.findViewById(R.id.sound).isClickable());
    if(g instanceof TasksWidget)assertTrue(v.findViewById(R.id.todo2).isClickable());
   }
  }
  assertFalse(WidgetPage.accepts(1,9));assertTrue(WidgetPage.accepts(5,9));
  assertEquals(60,StorageWidget.percent(40,100));assertEquals(0,StorageWidget.percent(0,0));
 }
 @Test public void independentSkins(){
  GlassWidget clock=new ClockWidget(),mail=new MailWidget();
  p.edit().putString(clock.overrideKey(),"-,5,100,100,88,0,0,353,80,66,135,0,0,-1,100,100,0,0,-1,47").apply();
  assertTrue(clock.light(c));assertFalse(mail.light(c));
  assertNotNull(view(clock));assertNotNull(view(mail));assertEquals("Kính sọc",clock.override(c).name());
  p.edit().remove(clock.overrideKey()).apply();assertFalse(clock.light(c));
 }
 @Test public void shortcuts(){
  String[][] paths={{"STORAGE",Settings.ACTION_INTERNAL_STORAGE_SETTINGS},{"WIFI",Settings.ACTION_WIFI_SETTINGS},{"SOUND",Settings.ACTION_SOUND_SETTINGS},{"SCREEN",Settings.ACTION_DISPLAY_SETTINGS},{"BLUETOOTH",Settings.ACTION_BLUETOOTH_SETTINGS}};
  for(String[] path:paths){
   Intent intent=new Intent(c,WidgetActionActivity.class).setAction("vn.luuly.arcwidgets."+path[0]);
   WidgetActionActivity a=Robolectric.buildActivity(WidgetActionActivity.class,intent).create().get();
   assertEquals(path[1],Shadows.shadowOf(a).getNextStartedActivity().getAction());
  }
 }
}
