package vn.luuly.arcwidgets;
import android.app.*;
import android.content.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import java.util.concurrent.TimeUnit;
import java.lang.reflect.*;
import vn.luuly.arcplus.ArcSpec;
import vn.luuly.arcplus.R;
import static org.junit.Assert.*;
import static vn.luuly.arcwidgets.MewOptions.*;
import static vn.luuly.arcwidgets.PetState.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MewServiceSpec {
 Context c;
 @Before public void init(){
  c=RuntimeEnvironment.getApplication();prefs(c).edit().clear().commit();store(c).edit().clear().commit();
  MewService.active=false;ShadowSettings.setCanDrawOverlays(false);
 }
 @After public void end(){ShadowSettings.setCanDrawOverlays(false);MewService.active=false;}
 static Object field(MewService s,String name)throws Exception{
  Field f=MewService.class.getDeclaredField(name);f.setAccessible(true);return f.get(s);
 }
 static void idle(long ms){Shadows.shadowOf(Looper.getMainLooper()).idleFor(ms,TimeUnit.MILLISECONDS);}
 private ServiceController<MewService> start(int mode){
  MewOptions o=read(c);o.mode=mode;o.save(c);
  ServiceController<MewService> b=Robolectric.buildService(MewService.class).create();
  MewService s=b.get();assertEquals(android.app.Service.START_NOT_STICKY,s.onStartCommand(new Intent(c,MewService.class),0,1));return b;
 }
 @Test public void noGrantOrWidgetOnlyRefusesService(){
  ServiceController<MewService> b=start(WALK);assertFalse(MewService.active);b.destroy();
  ShadowSettings.setCanDrawOverlays(true);b=start(HOME);assertFalse(MewService.active);b.destroy();
 }
 @Test public void overlayCanBeStoppedByAction()throws Exception{
  ShadowSettings.setCanDrawOverlays(true);ServiceController<MewService> b=start(POWER);
  try{
   MewService s=b.get();assertTrue(MewService.active);assertTrue((boolean)field(s,"added"));
   WindowManager.LayoutParams lp=(WindowManager.LayoutParams)field(s,"params");
   assertEquals(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,lp.type);
   assertEquals(-2,lp.width);assertEquals(-2,lp.height);assertTrue((lp.flags&WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)!=0);
   assertTrue((boolean)field(s,"badge"));assertFalse((boolean)field(s,"moving"));
   s.onStartCommand(new Intent(MewService.STOP),0,2);
   assertFalse((boolean)field(s,"added"));assertFalse(MewService.active);
  }finally{b.destroy();}
 }
 @Test public void tapDragAndLongPress()throws Exception{
  ShadowSettings.setCanDrawOverlays(true);ServiceController<MewService> b=start(WALK);
  try{
   MewService s=b.get();assertTrue(MewService.active);
   MewFace v=(MewFace)field(s,"face");idle(130);
   assertTrue((boolean)field(s,"added"));assertTrue((boolean)field(s,"moving"));
   v.performClick();idle(80);assertEquals(LOVE,current(c).pose());assertFalse((boolean)field(s,"moving"));
   v.dispatchTouchEvent(MotionEvent.obtain(0,0,0,30,30,0));
   v.dispatchTouchEvent(MotionEvent.obtain(0,40,2,300,400,0));
   v.dispatchTouchEvent(MotionEvent.obtain(0,70,1,300,400,0));
   assertTrue(prefs(c).contains("walkX"));assertTrue(prefs(c).contains("walkY"));
   v.dispatchTouchEvent(MotionEvent.obtain(0,120,0,30,30,0));idle(780);
   assertFalse(MewService.active);assertFalse((boolean)field(s,"added"));
  }finally{b.destroy();}
 }
 @Test public void powerWatchAndLock()throws Exception{
  ShadowSettings.setCanDrawOverlays(true);ServiceController<MewService> b=start(AUTO);
  try{
   MewService s=b.get();assertTrue(MewService.active);
   BroadcastReceiver rx=(BroadcastReceiver)field(s,"events");
   Intent i=new Intent(Intent.ACTION_BATTERY_CHANGED).putExtra(BatteryManager.EXTRA_LEVEL,15).putExtra(BatteryManager.EXTRA_SCALE,100);
   rx.onReceive(c,i);idle(100);assertTrue((boolean)field(s,"badge"));
   rx.onReceive(c,i.putExtra(BatteryManager.EXTRA_LEVEL,16));idle(100);assertFalse((boolean)field(s,"badge"));
   rx.onReceive(c,i.putExtra(BatteryManager.EXTRA_STATUS,BatteryManager.BATTERY_STATUS_CHARGING));idle(100);assertTrue((boolean)field(s,"badge"));
   rx.onReceive(c,new Intent(Intent.ACTION_SCREEN_OFF));assertFalse((boolean)field(s,"added"));
   rx.onReceive(c,new Intent(Intent.ACTION_USER_PRESENT));idle(100);assertTrue((boolean)field(s,"added"));
   ShadowSettings.setCanDrawOverlays(false);rx.onReceive(c,i);idle(100);assertFalse(MewService.active);
  }finally{b.destroy();}
 }
}
