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
public class MewSpec {
 Context c;
 @Before public void setup(){
  c=RuntimeEnvironment.getApplication();prefs(c).edit().clear().commit();store(c).edit().clear().commit();
  MewService.active=false;ShadowSettings.setCanDrawOverlays(false);
 }
 @After public void end(){MewService.active=false;ShadowSettings.setCanDrawOverlays(false);}
 static View find(View v,String title){
  if(v instanceof TextView&&title.contentEquals(((TextView)v).getText())||title.equals(v.getContentDescription()))return v;
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++){View r=find(g.getChildAt(i),title);if(r!=null)return r;}
  }return null;
 }
 static void click(MewSettings m,String text){
  View v=find(m.frame,text);assertNotNull(text,v);v.performClick();
 }
 @Test public void noAutomaticStartOrPermission(){
  assertEquals(HOME,read(c).mode);
  try(ActivityController<MewSettings> box=Robolectric.buildActivity(MewSettings.class).setup()){
   MewSettings m=box.get();assertNull(Shadows.shadowOf(m).getNextStartedActivity());
   click(m,"Đi dạo");click(m,"Mở quyền hiển thị nổi");
   assertEquals(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Shadows.shadowOf(m).getNextStartedActivity().getAction());
   assertEquals(HOME,read(m).mode);assertFalse(MewService.active);
   box.pause().resume();
   assertNotNull(find(m.frame,"Mở quyền hiển thị nổi"));assertFalse(MewService.active);
  }
 }
 @Test public void modeRemainsDraftUntilApply(){
  ShadowSettings.setCanDrawOverlays(true);
  try(ActivityController<MewSettings> box=Robolectric.buildActivity(MewSettings.class).setup()){
   MewSettings m=box.get();click(m,"Tự đổi");click(m,"Đào");click(m,"Phản ứng theo pin");
   ((SeekBar)((ViewGroup)find(m.frame,"Kích thước").getParent().getParent()).getChildAt(3)).setProgress(36);
   assertEquals(HOME,read(m).mode);
   box.recreate();m=box.get();assertEquals(AUTO,m.options.mode);assertEquals(84,m.options.size);
   assertEquals(1,m.options.tint);assertFalse(m.options.charge);
   click(m,"Bật Mew");
   assertEquals(AUTO,read(m).mode);assertEquals(84,read(m).size);
   Intent i=Shadows.shadowOf(RuntimeEnvironment.getApplication()).getNextStartedService();
   assertNotNull(i);assertEquals(MewService.class.getName(),i.getComponent().getClassName());
  }
 }
 @Test public void homeDoesNotRequireDrawing(){
  try(ActivityController<MewSettings> box=Robolectric.buildActivity(MewSettings.class).setup()){
   MewSettings m=box.get();click(m,"Chuyển động của bé");click(m,"Lưu cho widget đã ghim");
   assertFalse(read(c).move);assertFalse(MewService.active);assertNull(Shadows.shadowOf(m).getNextStartedActivity());
   click(m,"Ghim Mew ra màn hình");assertFalse(Settings.canDrawOverlays(c));
   assertEquals(HOME,read(c).mode);assertNull(Shadows.shadowOf(m).getNextStartedActivity());
  }
 }
 @Test public void tracksAndFallback()throws Exception{
  for(int i=0;i<4;i++){
   choose(c,i,NAMES[i]);View v=MewWidget.views(c,i).apply(c,new FrameLayout(c));
   ImageView icon=v.findViewById(R.id.mew_walk);
   assertTrue(icon.isClickable());assertTrue(icon.getDrawable() instanceof AnimatedImageDrawable);
   AnimatedImageDrawable a=(AnimatedImageDrawable)icon.getDrawable();
   assertEquals(4*a.getIntrinsicHeight(),a.getIntrinsicWidth());assertEquals(-1,a.getRepeatCount());a.stop();
   store(c).edit().putBoolean(PetMotion.MOVING,false).commit();
   MewWidget.views(c,i).reapply(c,v);assertTrue(icon.getDrawable() instanceof BitmapDrawable);
   store(c).edit().putBoolean(PetMotion.MOVING,true).commit();
  }
 }
 @Test public void switchingAndPower(){
  MewOptions o=read(c);o.mode=AUTO;
  assertFalse(o.badge(-1,false));assertFalse(o.badge(16,false));assertTrue(o.badge(15,false));assertTrue(o.badge(46,true));
  PetState p=current(c);assertEquals(TIRED,o.mood(p,15,false));assertEquals(FUN,o.mood(p,15,true));
  o.charge=false;assertEquals(NORMAL,o.mood(p,15,true));
  o.mode=POWER;assertTrue(o.badge(99,false));o.mode=WALK;assertFalse(o.badge(13,true));
  remember(c,false,-5f,2f);assertEquals(0f,position(c,false,true),0);assertEquals(1f,position(c,false,false),0);
  assertEquals(1f,position(c,true,true),0);resetPosition(c);assertEquals(.12f,position(c,false,true),.001f);
 }
 void inspect(int w,int h,String name)throws Exception{
  try(ActivityController<MewSettings> box=Robolectric.buildActivity(MewSettings.class).setup()){
   MewSettings m=box.get();ArcSpec.snap(m.frame,w,h,name+"-home");
   click(m,"Tự đổi");click(m,"Đang sạc");ArcSpec.snap(m.frame,w,h,name);
   assertTrue(find(m.frame,"Tự đổi").isSelected());assertTrue(find(m.frame,"Đang sạc").isSelected());
   assertTrue(find(m.frame,"Mở quyền hiển thị nổi").getWidth()>0);
   click(m,"Pin yếu");assertTrue(find(m.frame,"Pin yếu").isSelected());
   click(m,"Kèm pin");assertNull(find(m.frame,"Tốc độ"));
   click(m,"Đi dạo");assertNotNull(find(m.frame,"Tốc độ"));
  }
 }
 @Test public void phone()throws Exception{inspect(1233,2685,"mew-phone");}
 @Test @Config(qualifiers="vi-rVN-w320dp-h640dp-xhdpi") public void narrow()throws Exception{
  org.robolectric.RuntimeEnvironment.setFontScale(1.25f);
  try{inspect(640,1280,"mew-small");}finally{org.robolectric.RuntimeEnvironment.setFontScale(1f);}
 }
 @Test @Config(qualifiers="vi-rVN-w830dp-h398dp-land-xhdpi") public void landscape()throws Exception{inspect(1660,796,"mew-land");}
}
