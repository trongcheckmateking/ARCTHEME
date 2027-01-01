package vn.luuly.arcwidgets;

import android.content.*;
import android.graphics.drawable.*;
import android.os.PowerManager;
import android.os.BatteryManager;
import android.view.ViewGroup;
import android.view.View;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
import static vn.luuly.arcwidgets.PetState.*;
import vn.luuly.arcplus.R;
import vn.luuly.arcplus.ArcSpec;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MotionSpec {
 private Context c;
 @Before public void init(){c=RuntimeEnvironment.getApplication();store(c).edit().clear().commit();}
 @Test public void defaultsAndPowerSaving(){
  for(int k=-1;k<=6;k++)assertEquals(k==0||k==1,PetMotion.enabled(c,k));
  store(c).edit().putInt(PetMotion.FLAGS,42).apply();
  for(int k=0;k<6;k++)assertEquals(k%2==1,PetMotion.enabled(c,k));
  PowerManager pm=c.getSystemService(PowerManager.class);
  Shadows.shadowOf(pm).setIsPowerSaveMode(true);
  assertFalse(PetMotion.motionAllowed(c));
  Shadows.shadowOf(pm).setIsPowerSaveMode(false);
  assertTrue(PetMotion.motionAllowed(c));
  store(c).edit().putBoolean(PetMotion.MOVING,false).apply();
  assertFalse(PetMotion.motionAllowed(c));
 }
 @Test public void reactionExpiresAndSleepPersists(){
  PetState p=current(c);long t=System.currentTimeMillis();
  p.act(STROKE,t);p.tick(t+REPLY_MS-1);assertEquals(LOVE,p.pose());
  p.tick(t+REPLY_MS);assertEquals(NORMAL,p.pose());assertEquals(15,p.xp);
  assertEquals(TIRED,PetMotion.status(p,15,false));assertEquals(FUN,PetMotion.status(p,15,true));
  p.act(REST,t+REPLY_MS);p.tick(t+2*REPLY_MS);assertEquals(SLEEP,p.pose());
 }
 @Test public void batteryAndTouchPriority(){
  PetState p=current(c);
  assertEquals(TIRED,PetMotion.status(p,15,false));assertEquals(NORMAL,PetMotion.status(p,16,false));
  assertEquals(FUN,PetMotion.status(p,10,true));assertEquals(NORMAL,PetMotion.status(p,-1,false));
  PetWidget w=new PetWidget();w.onReceive(c,new Intent(PetMotion.TAP));p=current(c);
  assertEquals(LOVE,PetMotion.status(p,10,true));assertEquals(15,p.xp);
  PetWidget.care(c,REST);assertEquals(SLEEP,PetMotion.status(current(c),4,true));
  w.onReceive(c,new Intent(PetMotion.TAP));assertFalse(current(c).asleep);
 }
 private Context battery(int level,boolean charging){
  return new ContextWrapper(c){
   @Override public Intent registerReceiver(BroadcastReceiver r,IntentFilter f){
    if(r!=null||!f.hasAction(Intent.ACTION_BATTERY_CHANGED))return super.registerReceiver(r,f);
    return new Intent(Intent.ACTION_BATTERY_CHANGED)
     .putExtra(BatteryManager.EXTRA_LEVEL,level)
     .putExtra(BatteryManager.EXTRA_SCALE,100)
     .putExtra(BatteryManager.EXTRA_PLUGGED,charging?BatteryManager.BATTERY_PLUGGED_USB:0)
     .putExtra(BatteryManager.EXTRA_STATUS,charging?BatteryManager.BATTERY_STATUS_CHARGING:BatteryManager.BATTERY_STATUS_DISCHARGING);
   }
  };
 }
 private void updateTime(View view){
  if(view instanceof TextClock)((TextClock)view).refreshTime();
  if(view instanceof ViewGroup){
   ViewGroup group=(ViewGroup)view;
   for(int i=0;i<group.getChildCount();i++)updateTime(group.getChildAt(i));
  }
 }
 @Test public void reapplyBatteryToSameWidget()throws Exception{
  BatteryWidget provider=new BatteryWidget();
  View v=provider.views(battery(73,true),42).apply(c,new FrameLayout(c));
  TextView value=v.findViewById(R.id.value);
  TextView label=v.findViewById(R.id.label);
  ImageView pet=v.findViewById(R.id.mini_pet);
  assertEquals("73%",value.getText().toString());assertEquals("ĐANG SẠC",label.getText().toString());
  assertTrue(pet.getDrawable() instanceof AnimatedImageDrawable);
  provider.views(battery(15,false),42).reapply(c,v);
  assertEquals("15%",value.getText().toString());assertEquals("PIN THIẾT BỊ",label.getText().toString());
  assertTrue(pet.getDrawable() instanceof BitmapDrawable);
  ArcSpec.snap(v,432,426,"buddy-low");
  provider.views(battery(16,false),42).reapply(c,v);
  assertEquals("16%",value.getText().toString());assertTrue(pet.getDrawable() instanceof AnimatedImageDrawable);
  assertTrue(v.findViewById(R.id.detail).isClickable());
 }
 @Test public void sixIndependentWidgets()throws Exception{
  store(c).edit().putInt(PetMotion.FLAGS,63).putBoolean(PetMotion.MOVING,false).apply();
  int k=0;
  for(GlassWidget g:PetMotion.mini()){
   assertEquals(k,PetMotion.code(g));
   View view=g.views(battery(73,false),20+k).apply(c,new FrameLayout(c));
   updateTime(view);
   ImageView pet=view.findViewById(R.id.mini_pet);
   if(k==1||k==2)assertTrue(((TextView)view.findViewById(R.id.value)).length()>0);
   assertEquals(View.VISIBLE,pet.getVisibility());assertTrue(pet.getDrawable() instanceof BitmapDrawable);
   assertTrue(pet.isClickable());assertTrue(view.isClickable()||view.findViewById(R.id.value).isClickable());
   ArcSpec.snap(view,g.wide()?930:432,g.wide()?396:426,"buddy-"+k);
   assertTrue(pet.getWidth()>0&&pet.getHeight()>0);assertTrue(view.findViewById(R.id.value).getWidth()>0);
   store(c).edit().putInt(PetMotion.FLAGS,0).apply();
   g.views(c,k+20).reapply(c,view);assertEquals(View.GONE,pet.getVisibility());
   store(c).edit().putInt(PetMotion.FLAGS,63).apply();k++;
  }
  assertEquals(6,k);
 }
 @Test public void allAnimatedResources(){
  java.util.Set<Integer> clips=new java.util.HashSet<>();
  for(int i=0;i<4;i++){
   PetState p=new PetState(store(c),i,System.currentTimeMillis());
   for(int xp:new int[]{0,60,180}){
    p.xp=xp;
    for(int scene=0;scene<5;scene++){
     int res=PetMotion.clip(p,scene);assertTrue(res!=0);clips.add(res);
     Drawable d=c.getDrawable(res);assertTrue(d instanceof AnimatedImageDrawable);
     AnimatedImageDrawable a=(AnimatedImageDrawable)d;
     assertTrue(a.getIntrinsicWidth()>0);assertEquals(-1,a.getRepeatCount());
     assertTrue(a.isRunning());a.stop();
    }
   }
  }
  assertEquals(60,clips.size());
 }
}
