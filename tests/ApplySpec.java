package vn.luuly.arcplus;
import static org.junit.Assert.*;
import static android.content.pm.PackageInstaller.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import org.robolectric.util.ReflectionHelpers;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Bitmap;
import android.graphics.drawable.*;
import android.os.Looper;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ApplySpec {
 Context c;
 @Before public void before(){
  c=RuntimeEnvironment.getApplication();
  PackInstaller.clearPrompt();PackInstaller.foreground.clear();
 }
 static class Home implements LiveIcons.Home {
  List<ShortcutInfo> pins=new ArrayList<>(),sent=new ArrayList<>();
  int requests,calls,limitAfter=Integer.MAX_VALUE;
  boolean can=true;
  public List<ShortcutInfo> pinned(){return pins;}
  public boolean canPin(){return can;}
  public boolean request(ShortcutInfo s){requests++;pins.add(s);return true;}
  public boolean update(List<ShortcutInfo> batch){
   assertTrue(batch.size()<=LiveIcons.CHUNK);
   if(++calls>limitAfter)return false;
   sent.addAll(batch);return true;
  }
  public int size(){return 360;}
 }
 private static Bitmap bitmap(ShortcutInfo s,Context c){
  Icon icon=ReflectionHelpers.callInstanceMethod(s,"getIcon");
  return ((BitmapDrawable)icon.loadDrawable(c)).getBitmap();
 }
 @Test public void backwardsAndCustomPixels()throws Exception{
  Publisher p=new Publisher(c);ArcSpec.simulate(p);Home h=new Home();
  ResolveInfo app=p.installed.get(6);String k=Publisher.component(app);
  String oldId="arc_"+UUID.nameUUIDFromBytes(k.getBytes("UTF-8"));
  assertEquals(oldId,LiveIcons.id(app));
  GlassStyle base=GlassStyle.preset(9);Custom custom=new Custom("luuly_zalo",Palette.look(3,false).withSize(88));
  assertTrue(LiveIcons.pin(p,h,app,null,base).request);
  assertEquals(1,h.requests);ShortcutInfo first=h.pins.get(0);
  assertEquals(oldId,first.getId());assertEquals(app.activityInfo.name,first.getIntent().getComponent().getClassName());
  assertEquals(app.activityInfo.packageName,first.getIntent().getComponent().getPackageName());
  assertEquals(Intent.ACTION_MAIN,first.getIntent().getAction());assertTrue(first.getIntent().hasCategory(Intent.CATEGORY_LAUNCHER));
  assertEquals(1,LiveIcons.pin(p,h,app,custom,base).sent);assertEquals(1,h.requests);
  Bitmap expected=Bitmap.createScaledBitmap(p.icon(app,custom,base),160,160,true);
  assertTrue(expected.sameAs(bitmap(h.sent.get(0),c)));
  assertFalse(expected.sameAs(bitmap(first,c)));
  assertEquals(1,LiveIcons.sync(p,h,Collections.singletonMap(k,custom),GlassStyle.preset(5),false).skipped);
  assertEquals(1,LiveIcons.sync(p,h,Collections.emptyMap(),base,false).sent);
  h.can=false;
  try{LiveIcons.pin(p,h,p.installed.get(5),null,base);fail();}catch(IOException OK){}
  assertEquals(1,h.requests);
 }
 @Test public void limitRetryAndScope()throws Exception{
  Publisher p=new Publisher(c);ArcSpec.simulate(p);Home h=new Home();
  GlassStyle base=GlassStyle.preset(9);
  for(int i=0;i<12;i++)LiveIcons.pin(p,h,p.installed.get(i),null,base);
  h.pins.add(new ShortcutInfo.Builder(c,"arc_removed").setShortLabel("Removed").setIntent(new Intent("REMOVED")).build());
  h.pins.add(new ShortcutInfo.Builder(c,"other_feature").setShortLabel("Other").setIntent(new Intent("OTHER")).build());
  h.limitAfter=1;LiveIcons.Result first=LiveIcons.sync(p,h,Collections.emptyMap(),base,true);
  assertEquals(12,first.total);assertEquals(5,first.sent);assertTrue(first.limited);assertEquals(5,h.sent.size());
  h.limitAfter=50;LiveIcons.Result retry=LiveIcons.sync(p,h,Collections.emptyMap(),base,false);
  assertFalse(retry.limited);assertEquals(7,retry.sent);assertEquals(5,retry.skipped);assertEquals(12,h.sent.size());
  Set<String> ids=new HashSet<>();for(ShortcutInfo s:h.sent)assertTrue(ids.add(s.getId()));
  assertEquals(0,LiveIcons.sync(p,h,Collections.emptyMap(),base,false).sent);
  Map<String,Custom> edit=Collections.singletonMap(Publisher.component(p.installed.get(3)),new Custom("luuly_phone",null));
  assertEquals(1,LiveIcons.sync(p,h,edit,base,false).sent);
  assertEquals(12,h.requests);
 }
 @Test public void permissionAndStaleResult()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);a.show(4);
   Shadows.shadowOf(a.getPackageManager()).setCanRequestPackageInstalls(false);
   StudioSpec.tap(a,"Áp dụng nhanh");AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();
   assertTrue(d.isShowing());d.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
   Shadows.shadowOf(Looper.getMainLooper()).idle();
   Intent settings=Shadows.shadowOf(a).getNextStartedActivity();
   assertEquals(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,settings.getAction());
   assertEquals("package:"+a.getPackageName(),settings.getDataString());
   a.onActivityResult(ApplyScreen.SOURCES,Activity.RESULT_CANCELED,null);
   assertFalse(a.busy);assertTrue(a.phase.contains("Chưa cấp"));
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());
   int started=a.revision;a.busy=true;a.saveGlobal(GlassStyle.preset(6));
   a.actions.complete(new File("wrong.apk"),-1,true,started,"");
   assertFalse(a.busy);assertTrue(a.phase.contains("thay đổi"));assertNull(a.ready);
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());
  }
 }
 @Test public void sessionScopeAndCallbacks()throws Exception{
  PackageInstaller installer=c.getPackageManager().getPackageInstaller();
  assertFalse(c.getPackageManager().getReceiverInfo(new ComponentName(c,PackInstaller.class),0).exported);
  assertFalse(c.getPackageManager().getReceiverInfo(new ComponentName(c,PinReceipt.class),0).exported);
  File wrong=new File(c.getCacheDir(),"other.apk");try(FileOutputStream out=new FileOutputStream(wrong)){out.write(new byte[1200]);}
  try{PackInstaller.stage(c,wrong);fail();}catch(IOException expected){}
  int id=installer.createSession(PackInstaller.parameters(4000));
  assertEquals(PackInstaller.PACK,installer.getSessionInfo(id).getAppPackageName());
  assertEquals(SessionParams.USER_ACTION_REQUIRED,(int)ReflectionHelpers.getField(PackInstaller.parameters(4096),"requireUserAction"));
  SharedPreferences prefs=PackInstaller.state(c);
  prefs.edit().putInt(PackInstaller.ACTIVE,id).apply();
  Intent answer=new Intent(PackInstaller.ACTION+id).putExtra(EXTRA_STATUS,STATUS_PENDING_USER_ACTION)
   .putExtra(Intent.EXTRA_INTENT,new Intent("confirm")).putExtra(EXTRA_SESSION_ID,id+1);
  PackInstaller callback=new PackInstaller();callback.onReceive(c,answer);
  assertFalse(PackInstaller.pending(c));
  answer.putExtra(EXTRA_SESSION_ID,id).putExtra(EXTRA_PACKAGE_NAME,"different.app");
  callback.onReceive(c,answer);assertFalse(PackInstaller.pending(c));
  answer.putExtra(EXTRA_PACKAGE_NAME,PackInstaller.PACK);
  PackInstaller.receipt(c,id).send(c,0,answer);
  Shadows.shadowOf(Looper.getMainLooper()).idle();
  assertTrue(PackInstaller.pending(c));
  assertEquals("confirm",PackInstaller.confirmation.getAction());
  callback.onReceive(c,answer.putExtra(EXTRA_STATUS,STATUS_FAILURE_ABORTED));
  assertFalse(PackInstaller.pending(c));assertEquals(-1,prefs.getInt(PackInstaller.ACTIVE,-1));
  assertEquals(PackInstaller.message(STATUS_FAILURE_ABORTED),prefs.getString(PackInstaller.LAST,null));
  callback.onReceive(c,answer.putExtra(EXTRA_STATUS,STATUS_SUCCESS));
  assertEquals(PackInstaller.message(STATUS_FAILURE_ABORTED),prefs.getString(PackInstaller.LAST,null));
  PackInstaller.abandon(c,id);
 }
 @Test public void pickerAndShortcutManager()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);
   ShortcutManager sm=c.getSystemService(ShortcutManager.class);
   Shadows.shadowOf(sm).setIsRequestPinShortcutSupported(true);
   LiveIcons.Home home=LiveIcons.launcher(c);
   for(int slot:new int[]{6,16,30}){
    ResolveInfo r=a.pub.installed.get(slot);
    assertTrue(LiveIcons.pin(a.pub,home,r,null,a.style).request);
   }
   assertEquals(3,home.pinned().size());
   a.show(4);ArcSpec.page(a,"apply-live");
   assertNotNull(StudioSpec.find(a.body,"3 đã ghim"));
   ((Switch)StudioSpec.find(a.body,"Tự cập nhật khi lưu")).performClick();assertTrue(a.actions.automatic());
   a.saveGlobal(Palette.look(4,false));
   for(int j=0;j<36&&a.prefs.getBoolean("live_dirty",false);j++)StudioSpec.idle();
   assertFalse(a.prefs.getBoolean("live_dirty",false));
   assertEquals(3,c.getSharedPreferences(LiveIcons.CACHE,0).getAll().size());
   assertEquals(3,home.pinned().size());
   a.show(4);ArcSpec.page(a,"synced");
   StudioSpec.tap(a,"Ghim ứng dụng");
   AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertTrue(d.isShowing());
   View decor=d.getWindow().getDecorView();
   EditText query=(EditText)StudioSpec.pick(decor,EditText.class);
   ListView list=(ListView)StudioSpec.pick(decor,ListView.class);assertEquals(127,list.getCount());
   query.setText("dien thoai");assertEquals(3,list.getCount());
   assertEquals("Điện thoại",a.pub.label((ResolveInfo)list.getItemAtPosition(0)));
   query.setText("com.google.android.dialer");assertEquals(1,list.getCount());
   query.setText("ChatGPT");assertEquals(2,list.getCount());query.setText("");
   StudioSpec.find(decor,"Đã ghim").performClick();assertEquals(3,list.getCount());
   assertTrue(list.performItemClick(list,0,0));assertEquals(1,a.mode);
   assertEquals(3,home.pinned().size());assertNotNull(StudioSpec.find(a.body,"Live Icon"));
   ArcSpec.page(a,"live-editor");
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());
  }
 }
 @Test public void oneCellFallbackAndCleanup()throws Exception{
  Publisher p=new Publisher(c);ArcSpec.simulate(p);GlassStyle style=GlassStyle.preset(9);
  android.appwidget.AppWidgetManager wm=android.appwidget.AppWidgetManager.getInstance(c);
  ShadowAppWidgetManager shadow=Shadows.shadowOf(wm);
  int id=shadow.createWidget(LiveTile.class,R.layout.live_tile);
  assertTrue(LiveTile.owns(c,id));assertFalse(LiveTile.owns(c,id+900));
  View first=shadow.getViewFor(id);
  assertTrue(first.findViewById(R.id.live_frame).performClick());
  Intent pick=Shadows.shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
  assertEquals(LiveTile.CHOOSE,pick.getAction());assertEquals(id,pick.getIntExtra(LiveTile.SLOT,-1));
  ResolveInfo r=p.installed.get(6);String k=Publisher.component(r);
  LiveTile.bind(p,r,id,null,style);
  assertEquals(k,LiveTile.slots(c).getString(LiveTile.key(id),""));
  LiveIcons.Snapshot snapshot=new LiveIcons.Snapshot();LiveTile.merge(p,snapshot);
  assertEquals(1,snapshot.matches.size());assertTrue(snapshot.has(r));
  View cell=shadow.getViewFor(id);
  ImageView icon=cell.findViewById(R.id.live_symbol);
  Bitmap before=((BitmapDrawable)icon.getDrawable()).getBitmap();
  assertTrue(before.sameAs(p.icon(r,null,style)));
  assertTrue(cell.findViewById(R.id.live_frame).performClick());
  Intent open=Shadows.shadowOf(RuntimeEnvironment.getApplication()).getNextStartedActivity();
  assertEquals(r.activityInfo.packageName,open.getComponent().getPackageName());
  assertEquals(r.activityInfo.name,open.getComponent().getClassName());
  LiveIcons.Result result=new LiveIcons.Result();
  Custom custom=new Custom("luuly_zalo",Palette.look(4,false));
  LiveTile.update(p,Collections.singletonMap(k,custom),style,false,result,new int[]{id});
  assertEquals(1,result.sent);
  ImageView changed=shadow.getViewFor(id).findViewById(R.id.live_symbol);
  Bitmap current=((BitmapDrawable)changed.getDrawable()).getBitmap();
  assertFalse(before.sameAs(current));assertTrue(current.sameAs(p.icon(r,custom,style)));
  LiveTile.update(p,Collections.singletonMap(k,custom),style,false,result,new int[]{id});
  assertEquals(1,result.skipped);
  new LiveTile().onDeleted(c,new int[]{id});assertTrue(LiveTile.slots(c).getAll().isEmpty());
 }
 @Test @Config(qualifiers="vi-rVN-w320dp-h640dp-xhdpi") public void compactApply()throws Exception{
  RuntimeEnvironment.setFontScale(1.25f);
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);a.show(4);
   for(int j=0;j<7;j++)StudioSpec.idle();ArcSpec.snap(a.frame,640,1280,"apply-compact");
   assertTrue(a.nav.getBottom()<=1280);assertTrue(a.nav.getHeight()>0);
   for(String label:new String[]{"Áp dụng nhanh","Widget 1×1","Ghim ứng dụng","Cập nhật","Lưu APK"}){
    TextView view=(TextView)StudioSpec.find(a.frame,label);assertNotNull(view);
    assertTrue(view.getWidth()>0);assertEquals(label,0,view.getLayout().getEllipsisCount(0));
   }
  }finally{RuntimeEnvironment.setFontScale(1);}
 }
 @Test public void foregroundConsentAndCancel()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);a.show(4);
   Shadows.shadowOf(a.getPackageManager()).setCanRequestPackageInstalls(true);
   PackageInstaller manager=a.getPackageManager().getPackageInstaller();
   int id=manager.createSession(PackInstaller.parameters(4000));
   a.actions.complete(null,id,true,a.revision,"");Shadows.shadowOf(Looper.getMainLooper()).idle();
   assertEquals(id,PackInstaller.state(c).getInt(PackInstaller.ACTIVE,-1));
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());
   Intent system=new Intent("test.ANDROID_INSTALL_CONFIRMATION");
   Intent event=new Intent(PackInstaller.ACTION+id).putExtra(EXTRA_STATUS,STATUS_PENDING_USER_ACTION)
     .putExtra(EXTRA_SESSION_ID,id).putExtra(Intent.EXTRA_INTENT,system);
   new PackInstaller().onReceive(c,event);
   assertEquals(system.getAction(),Shadows.shadowOf(a).getNextStartedActivity().getAction());
   assertFalse(PackInstaller.pending(c));
   new PackInstaller().onReceive(c,event.putExtra(EXTRA_STATUS,STATUS_FAILURE_ABORTED));
   assertEquals(PackInstaller.message(STATUS_FAILURE_ABORTED),a.phase);
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());
   int next=manager.createSession(PackInstaller.parameters(4000));
   a.actions.complete(null,next,true,a.revision,"");Shadows.shadowOf(Looper.getMainLooper()).idle();
   a.actions.pause();
   new PackInstaller().onReceive(c,event.setAction(PackInstaller.ACTION+next)
    .putExtra(EXTRA_STATUS,STATUS_PENDING_USER_ACTION).putExtra(EXTRA_SESSION_ID,next));
   a.actions.resume();assertNull(Shadows.shadowOf(a).getNextStartedActivity());
   assertNotNull(StudioSpec.find(a.frame,"Xác nhận cài đặt"));
   a.saveGlobal(GlassStyle.preset(1));assertFalse(PackInstaller.pending(c));
  }
 }
}
