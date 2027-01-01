package vn.luuly.arcwidgets;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import vn.luuly.arcplus.ArcSpec;
import vn.luuly.arcplus.R;
import static org.junit.Assert.*;
import static vn.luuly.arcwidgets.MewOptions.*;
import static vn.luuly.arcwidgets.PetState.*;
import static vn.luuly.arcwidgets.MewSpec.click;
import static vn.luuly.arcwidgets.MewSpec.find;
import static vn.luuly.arcwidgets.MewServiceSpec.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Companion50Spec {
 Context c;
 @Before public void fresh(){
  c=RuntimeEnvironment.getApplication();prefs(c).edit().clear().commit();store(c).edit().clear().commit();
  MewService.active=false;ShadowSettings.setCanDrawOverlays(false);
 }
 @After public void cleanup(){ShadowSettings.setCanDrawOverlays(false);MewService.active=false;}
 @Test public void allMetersAndFill(){
  java.util.Set<Integer> ids=new java.util.HashSet<>();
  int[] px=new int[144*144];
  for(int i=0;i<SKINS.length;i++){
   Bitmap b=ArcGauge.picture(i,67,false,0xffaaffee,144);
   b.getPixels(px,0,144,0,0,144,144);assertTrue(ids.add(java.util.Arrays.hashCode(px)));
   assertFalse(b.sameAs(ArcGauge.picture(i,3,false,0xffaaffee,144)));
   assertFalse(b.sameAs(ArcGauge.picture(i,67,true,0xffaaffee,144)));
   assertFalse(ArcGauge.picture(i,0,false,0xffaaffee,144).sameAs(ArcGauge.picture(i,100,false,0xffaaffee,144)));
  }
 }
 @Test public void everyStyleMoves(){
  for(int i=0;i<SKINS.length;i++){
   ArcGauge.Art renderer=new ArcGauge.Art();Bitmap b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888),d=b.copy(b.getConfig(),true);
   renderer.draw(new Canvas(b),128,128,i,48,true,0xff9affde,.1,80);
   renderer.draw(new Canvas(d),128,128,i,48,true,0xff9affde,1.3,80);
   assertFalse(SKINS[i],b.sameAs(d));
  }
 }
 @Test public void validateNightAndThreshold(){
  MewOptions o=read(c);o.mode=AUTO;o.set(LOW,28);o.set(NIGHT,1);
  assertTrue(o.badge(28,false));assertFalse(o.badge(29,false));assertFalse(o.badge(-1,false));assertTrue(o.badge(98,true));
  assertFalse(o.night(22));assertTrue(o.night(23));assertTrue(o.night(0));assertFalse(o.night(7));
  o.set(FROM,7);assertFalse(o.night(17));o.set(UNTIL,15);assertTrue(o.night(12));assertFalse(o.night(15));
  o.set(LOW,-9);o.set(GEAR,999);o.set(FRIENDS,999);o.save(c);
  assertEquals(5,read(c).get(LOW));assertEquals(3,read(c).get(GEAR));assertEquals(15,read(c).get(FRIENDS));
 }
 @Test public void petWardrobeAndFriends(){
  MewOptions o=read(c);o.set(GEAR,3);o.set(EXTRA,1);o.set(FRIENDS,15);PetState p=current(c);
  MewFace f=new MewFace(c);f.show(o,p,55,false,false,NORMAL,false);
  assertEquals(4,f.crew.total);assertEquals(2,o.gear(p));assertEquals(0,p.gear());
  for(ImageView child:f.crew.views)assertNotNull(child.getDrawable());
  o.set(PET,0);o.set(DIGITS,0);f.show(o,p,30,false,true,NORMAL,true);
  assertEquals(View.GONE,f.crew.getVisibility());assertEquals(View.GONE,f.value.getVisibility());assertEquals(View.VISIBLE,f.gauge.getVisibility());
  assertTrue(f.getContentDescription().toString().contains("30%"));
 }
 @Test public void bounceSettlesInsideBounds(){
  MewMovement m=new MewMovement();Rect r=new Rect(10,25,350,750);MewOptions o=read(c);m.home(r,90,110,o);m.drop();
  boolean rebound=false;for(int i=0;i<270&&m.falling;i++){
   m.step(r,2,.025f,o);assertTrue(m.y<=r.bottom&&m.y>=r.top);if(m.vy<0)rebound=true;
  }
  assertTrue(rebound);assertFalse(m.falling);assertEquals(750f,m.y,.1);
 }
 @Test public void climbsBothEdgesAndStops(){
  MewMovement m=new MewMovement();MewOptions o=read(c);o.set(PATH,1);Rect r=new Rect(2,4,210,700);m.home(r,100,220,o);
  boolean up=false,turn=false;
  for(int i=0;i<560;i++){
   m.step(r,2,.033f,o);if(m.phase==1&&m.y<150)up=true;if(m.dir==-1)turn=true;
   assertTrue(m.x>=r.left&&m.x<=r.right&&m.y>=r.top&&m.y<=r.bottom);
  }
  assertTrue(up&&turn);o.speed=0;float old=m.x;m.step(r,2,.08f,o);assertEquals(old,m.x,0);
 }
 @Test public void strokeNeedsTwoReversals(){
  MewMovement.Stroke s=new MewMovement.Stroke();s.start(100);s.move(131,10);s.move(125,10);s.move(100,10);assertFalse(s.soothing());
  s.move(126,10);assertTrue(s.soothing());s.start(7);assertFalse(s.soothing());
 }
 @Test public void restoreNeverEnablesOverlay(){
  MewOptions o=read(c);o.mode=POWER;o.set(SKIN,6);o.set(HUE,217);o.save(c);String saved=CompanionPreview.save(c);
  choose(c,1,"Test");new MewOptions().save(c);assertFalse(CompanionPreview.restore(c,"[2,3]"));
  assertEquals(HOME,read(c).mode);assertTrue(CompanionPreview.restore(c,saved));
  assertEquals(6,read(c).get(SKIN));assertEquals(217,read(c).get(HUE));assertEquals(0,current(c).specie);assertFalse(MewService.active);
 }
 @Test public void editorRotatesAndSaves()throws Exception{
  try(ActivityController<MewSettings> b=Robolectric.buildActivity(MewSettings.class).setup()){
   MewSettings m=b.get();click(m,"Thử pin động");click(m,"Hồ cá");
   click(m,"Tự đổi");click(m,"Leo mép");click(m,"Kính tròn");click(m,"Đi cùng Thỏ sữa");click(m,"Ngủ theo giờ");
   assertEquals(0,read(c).get(SKIN));b.recreate();m=b.get();
   assertEquals(1,m.options.get(PATH));assertEquals(4,m.options.get(FRIENDS));assertEquals(2,m.options.get(SKIN));
   assertTrue(m.options.on(NIGHT));click(m,"Đang sạc");ArcSpec.snap(m.frame,1233,2685,"mew50-charge");
   ShadowSettings.setCanDrawOverlays(true);b.pause().resume();click(m,"Bật Mew");assertEquals(AUTO,read(c).mode);assertEquals(2,read(c).get(SKIN));
  }
 }
 @Test public void grumpyThenSoothed()throws Exception{
  MewOptions o=read(c);o.mode=WALK;o.save(c);ShadowSettings.setCanDrawOverlays(true);
  ServiceController<MewService> ctl=Robolectric.buildService(MewService.class).create();
  try{
   MewService s=ctl.get();s.onStartCommand(new Intent(c,MewService.class),0,1);
   MewFace f=(MewFace)field(s,"face");for(int i=0;i<4;i++)f.performClick();assertEquals(1,f.crew.expression);
   int[] values={50,97,52,112,90};for(int i=0;i<values.length;i++){
    MotionEvent e=MotionEvent.obtain(0,25*i,i==0?0:i==4?1:2,values[i],35,0);f.dispatchTouchEvent(e);e.recycle();
   }
   assertEquals(0,f.crew.expression);assertFalse(prefs(c).contains("walkX"));
  }finally{ctl.destroy();}
 }
 @Test public void widgetSnapshotOptIn(){
  MewOptions o=read(c);o.set(WIDGET,1);o.set(SKIN,5);o.save(c);
  Intent i=new Intent(Intent.ACTION_BATTERY_CHANGED).putExtra(BatteryManager.EXTRA_LEVEL,36).putExtra(BatteryManager.EXTRA_SCALE,100);
  c.sendStickyBroadcast(i);
  View v=new BatteryWidget().views(c,651).apply(c,new FrameLayout(c));ImageView meter=v.findViewById(R.id.mew_meter);
  assertEquals(View.VISIBLE,meter.getVisibility());assertNotNull(meter.getDrawable());
  o.set(WIDGET,0);o.save(c);new BatteryWidget().views(c,651).reapply(c,v);assertEquals(View.GONE,meter.getVisibility());
 }
}
