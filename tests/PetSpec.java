package vn.luuly.arcwidgets;

import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import vn.luuly.arcplus.R;
import vn.luuly.arcplus.ArcSpec;
import static vn.luuly.arcwidgets.PetState.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PetSpec {
 final Context c=RuntimeEnvironment.getApplication();
 final SharedPreferences p=store(c);
 final long t=1798588800000L;
 @Before public void clean(){p.edit().clear().commit();}
 @Test public void timeAndSleepAreBounded(){
  PetState q=new PetState(p,1,t);
  q.act(PLAY,t);assertEquals(70,q.energy);assertEquals(54,q.food);
  q.act(REST,t);q.act(FEED,t);assertEquals(54,q.food);assertTrue(q.asleep);
  q.tick(t+4*STEP);assertEquals(100,q.energy);assertEquals(50,q.food);
  q.act(REST,t+4*STEP);assertEquals(WAKE,q.pose());
  q.tick(t+10000*STEP);assertEquals(0,q.energy);assertEquals(0,q.food);assertEquals(0,q.joy);
  q.act(PLAY,t);assertEquals(HUNGRY,q.pose());q.act(FEED,t);q.act(PLAY,t);
  assertEquals(TIRED,q.pose());assertEquals(0,q.energy);
 }
 @Test public void dailyBonusIsOnlyOncePerDay(){
  PetState q=new PetState(p,0,t);
  for(int i=0;i<3;i++)q.act(i,t);
  assertEquals(3,q.done());assertEquals(65,q.xp);assertEquals(2,q.level());assertEquals(1,q.gear());
  q.act(FEED,t);q.act(FEED,t);assertEquals(68,q.xp);q.save(p);
  q=new PetState(p,0,t);assertEquals(3,q.done());assertEquals(68,q.xp);
  q.tick(t+STEP*48);assertEquals(0,q.done());assertEquals(2,q.level());
  q.tick(t);assertEquals(0,q.done());q.act(0,t);q.tick(t+STEP*48);assertEquals(1,q.done());
 }
 @Test public void animalsHaveIndependentHistories(){
  choose(c,2,"    Thỏ   bé   ");PetWidget.care(c,0);assertEquals("Thỏ bé",current(c).name);
  choose(c,3,"");assertEquals(NAMES[3],current(c).name);assertEquals(0,current(c).xp);
  choose(c,2,"Mochi");assertEquals(15,current(c).xp);
  choose(c,-1,"bad");assertEquals("Mochi",current(c).name);
  assertTrue(WidgetPage.accepts(1,16));assertTrue(WidgetPage.accepts(3,16));
 }
 @Test public void nativeWidgetAndPrivateReceiver()throws Exception{
  PetWidget w=new PetWidget();
  assertFalse(c.getPackageManager().getReceiverInfo(new ComponentName(c,PetWidget.class),0).exported);
  assertTrue(w.wide()&&w.tall());
  w.onReceive(c,new Intent(PetWidget.ACTION+"77"));assertEquals(0,current(c).done());
  for(int k=0;k<5;k++){
   View root=w.views(c,97).apply(c,new FrameLayout(c));
   for(int i:PetWidget.IDS)assertTrue(root.findViewById(i).isClickable());
   if(k==4){assertFalse(root.findViewById(R.id.pet_play).isEnabled());assertTrue(root.findViewById(R.id.pet_rest).isEnabled());}
   ArcSpec.snap(root,924,645,"pet-"+k);
   if(k==0)ArcSpec.snap(root,675,510,"pet-narrow");
   w.onReceive(c,new Intent(PetWidget.ACTION+Math.min(3,k)));
  }
  assertEquals(3,current(c).done());assertFalse(current(c).asleep);
  GlassWidget.prefs(c).edit().putBoolean(GlassWidget.PREF_LIGHT,true).apply();
  ArcSpec.snap(w.views(c,98).apply(c,new FrameLayout(c)),924,645,"pet-light");
 }
 @Test public void spritesForPreview()throws Exception{
  File dir=new File("checks/web/img/pet");dir.mkdirs();
  Set<Integer> hashes=new HashSet<>();int[] pix=new int[288*288];
  for(int i=0;i<4;i++)for(int pose=0;pose<8;pose++)for(int gear=0;gear<3;gear++){
   Bitmap b=PetPortrait.get(i,pose,gear);b.getPixels(pix,0,288,0,0,288,288);
   assertEquals(0,pix[0]);assertTrue("unique "+i+" "+pose+" "+gear,hashes.add(Arrays.hashCode(pix)));
   try(FileOutputStream out=new FileOutputStream(new File(dir,i+"-"+pose+"-"+gear+".webp"))){
    assertTrue(b.compress(Bitmap.CompressFormat.WEBP_LOSSY,93,out));
   }
  }
 }
}
