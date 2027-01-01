package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import android.appwidget.*;
import android.content.*;
import android.content.pm.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import android.os.Looper;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class GroupSpec {
 Context c;Publisher pub;
 @Before public void setup(){c=RuntimeEnvironment.getApplication();}
 void init()throws Exception{pub=new Publisher(c);ArcSpec.simulate(pub);}
 List<String> keys(int n){
  ArrayList<String> out=new ArrayList<>();for(int i=0;i<n;i++)out.add(Publisher.component(pub.installed.get(i)));return out;
 }
 static void waitFor(MainActivity a,String title)throws Exception{
  for(int i=0;i<120&&StudioSpec.find(a.frame,title)==null;i++)StudioSpec.idle();
  assertNotNull(title,StudioSpec.find(a.frame,title));
 }
 @Test public void uniqueAcrossGroupsTilesAndShortcuts()throws Exception{
  init();List<String> keys=keys(12);
  ShadowAppWidgetManager wm=Shadows.shadowOf(AppWidgetManager.getInstance(c));
  int slot=wm.createWidget(LiveGroup.class,R.layout.live_group);
  int tile=wm.createWidget(LiveTile.class,R.layout.live_tile);
  LiveGroup.assign(c,slot,new LiveGroup.Layout(keys.subList(0,2),false));
  LiveTile.bind(pub,pub.installed.get(2),tile,null,GlassStyle.preset(7));
  ApplySpec.Home home=new ApplySpec.Home();
  LiveIcons.pin(pub,home,pub.installed.get(3),null,GlassStyle.preset(8));
  ArrayList<String> duplicate=new ArrayList<>(keys);duplicate.addAll(keys);duplicate.add("no/longer/here");
  LiveGroup.Layout group=new LiveGroup.Layout(duplicate,true);
  assertEquals(keys.subList(4,12),LiveGroup.eligible(pub,home,group,-1).apps);
  assertEquals(10,LiveGroup.eligible(pub,home,group,slot).apps.size());
  assertFalse(LiveGroup.get(c,slot).labels);
  LiveIcons.Snapshot snapshot=LiveIcons.scan(pub,home);
  LiveTile.merge(pub,snapshot);LiveGroup.merge(pub,snapshot);
  assertEquals(4,snapshot.matches.size());
  new LiveGroup().onDeleted(c,new int[]{slot});assertTrue(LiveGroup.get(c,slot).apps.isEmpty());
 }
 @Test public void oneWidgetPagingAndLaunch()throws Exception{
  init();List<String> keys=keys(18);
  LiveGroup.Layout layout=new LiveGroup.Layout(keys,true);
  assertEquals(3,layout.pages());assertEquals(keys,LiveGroup.Layout.decode(layout.encode()).apps);
  ShadowAppWidgetManager wm=Shadows.shadowOf(AppWidgetManager.getInstance(c));
  int slot=wm.createWidget(LiveGroup.class,R.layout.live_group);
  LiveGroup.assign(c,slot,layout);
  LiveIcons.Result r=new LiveIcons.Result();
  LiveGroup.update(pub,Collections.emptyMap(),GlassStyle.preset(9),r,new int[]{slot});
  assertEquals(0,r.failed);assertEquals(18,r.sent);
  for(int page=0;page<3;page++){
   View root=wm.getViewFor(slot);
   ArcSpec.snap(root,1008,590,"board-"+page);
   LinearLayout row=root.findViewById(R.id.g_row1);
   assertEquals(4,row.getChildCount());assertTrue(row.getChildAt(0).getWidth()>0);
   int end=Math.min(8,18-page*8);
   for(int index=0;index<end;index++){
    LinearLayout target=root.findViewById(index<4?R.id.g_row1:R.id.g_row2);
    assertTrue(target.getChildAt(index%4).performClick());
    Intent opened=Shadows.shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
    ResolveInfo app=pub.installed.get(page*8+index);
    assertEquals(app.activityInfo.packageName,opened.getComponent().getPackageName());
    assertEquals(app.activityInfo.name,opened.getComponent().getClassName());
   }
   LiveGroup.turn(c,slot,1);
   LiveGroup.update(pub,Collections.emptyMap(),GlassStyle.preset(9),r,new int[]{slot});
  }
  assertEquals(0,LiveGroup.position(c,slot,layout));
  LiveGroup.turn(c,slot,-1);assertEquals(2,LiveGroup.position(c,slot,layout));
 }
 @Test public void launcherRequestOnlyOnce()throws Exception{
  init();List<String> keys=keys(14);LiveGroup.Layout layout=new LiveGroup.Layout(keys,false);
  ShadowAppWidgetManager wm=Shadows.shadowOf(AppWidgetManager.getInstance(c));
  wm.setRequestPinAppWidgetSupported(false);assertFalse(LiveGroup.request(c,layout,null));
  wm.setRequestPinAppWidgetSupported(true);assertTrue(LiveGroup.request(c,layout,null));
  Shadows.shadowOf(Looper.getMainLooper()).idle();assertEquals(1,LiveGroup.ids(c).length);
  int id=LiveGroup.ids(c)[0];
  assertEquals(keys,LiveGroup.get(c,id).apps);
  new LiveGroup().onReceive(c,new Intent(LiveGroup.BIND+"stale").putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id)
     .putExtra("contents",new LiveGroup.Layout(keys.subList(0,1),true).encode()));
  assertEquals(keys,LiveGroup.get(c,id).apps);
 }
 @Test public void reviewAndApplyToSelected()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);pub=a.pub;
   Shadows.shadowOf(a.getPackageManager()).setCanRequestPackageInstalls(false);
   a.show(4);StudioSpec.tap(a,"Ghim nhóm");assertTrue(a.batch.selecting);
   for(int i:new int[]{6,8,9,14,20,29,36,38,44,45})a.batch.keys.add(Publisher.component(pub.installed.get(i)));
   a.show(1);ArcSpec.page(a,"group-select");
   StudioSpec.tap(a,"Ghim nhóm");waitFor(a,"Ghim 1 widget");
   ArcSpec.page(a,"group-review");
   StudioSpec.tap(a,"Trang sau");assertNotNull(StudioSpec.find(a.body,"2 / 2"));
   StudioSpec.tap(a,"Icon gốc");ArcSpec.page(a,"group-original");
   Set<String> set=new LinkedHashSet<>(a.batch.keys);
   StudioSpec.tap(a,"Áp dụng qua Art+");assertEquals(set,a.actions.scope);assertEquals(4,a.tab);
   ShadowAlertDialog.getLatestAlertDialog().dismiss();StudioSpec.tap(a,"Dùng toàn bộ");assertNull(a.actions.scope);
  }
 }
 @Test public void editAndReuseExistingWidget()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);pub=a.pub;
   ShadowAppWidgetManager wm=Shadows.shadowOf(AppWidgetManager.getInstance(c));
   int slot=wm.createWidget(LiveGroup.class,R.layout.live_group);
   LiveGroup.assign(c,slot,new LiveGroup.Layout(keys(3),false));
   a.groups.select(slot);a.batch.keys.addAll(keys(7));a.startBatch();
   a.draft=Palette.look(6,false).stop(75);a.saveBatch();
   ArcSpec.page(a,"group-saved");
   StudioSpec.tap(a,"Ghim nhóm");waitFor(a,"Cập nhật widget");
   assertEquals(keys(7),new ArrayList<>(a.batch.keys));
   StudioSpec.tap(a,"Cập nhật widget");
   for(int i=0;i<90&&a.tab!=4;i++)StudioSpec.idle();
   assertEquals(4,a.tab);assertArrayEquals(new int[]{slot},LiveGroup.ids(c));
   assertEquals(keys(7),LiveGroup.get(c,slot).apps);assertFalse(LiveGroup.get(c,slot).labels);
  }
 }
 @Test public void separatePinsAdvanceOneAtATime()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);pub=a.pub;
   ShortcutManager sm=c.getSystemService(ShortcutManager.class);
   Shadows.shadowOf(sm).setIsRequestPinShortcutSupported(true);
   a.groups.select(-1);
   a.batch.keys.addAll(keys(3));a.groups.review();waitFor(a,"Ghim rời");
   StudioSpec.tap(a,"Ghim rời");StudioSpec.tap(a,"Bắt đầu ghim");
   waitFor(a,"Xong");assertEquals(3,sm.getPinnedShortcuts().size());
   StudioSpec.tap(a,"Xong");assertTrue(a.batch.selecting);
   a.groups.review();waitFor(a,"Áp dụng qua Art+");StudioSpec.tap(a,"Widget");
   assertFalse(StudioSpec.find(a.nav,"Ghim 1 widget").isEnabled());assertEquals(3,sm.getPinnedShortcuts().size());
  }
 }
}
