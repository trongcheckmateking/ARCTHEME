package vn.luuly.arcplus;

import static org.junit.Assert.*;
import static vn.luuly.arcplus.StudioSpec.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowAlertDialog;
import android.app.AlertDialog;
import android.view.*;
import android.widget.*;
import java.util.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SamplerSpec {
 private static View dialog(){
  AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();assertNotNull(d);assertTrue(d.isShowing());
  return d.getWindow().getDecorView();
 }
 private static void click(String label)throws Exception{
  View t=find(dialog(),label);assertNotNull(label,t);assertTrue(t.performClick());idle();
 }
 private static void select(String q,String answer)throws Exception{
  View d=dialog();EditText e=(EditText)pick(d,EditText.class);
  e.setText(q);idle();ListView list=(ListView)pick(d,ListView.class);
  assertEquals(q,answer,list.getAdapter().getItem(0));list.performItemClick(list.getChildAt(0),0,0);idle();
 }
 private static void snapDialog(String name)throws Exception{
  for(int i=0;i<4;i++)idle();
  View box=dialog();ListView list=(ListView)pick(box,ListView.class);
  int w=box.getWidth(),h=box.getHeight();
  assertTrue(w>0&&h>0);
  ArcSpec.snap(box,w,h,name);
  int minimum=box.getWidth()>box.getHeight()?255:130;
  assertTrue(list.getHeight()+" available px",list.getHeight()>minimum);
  for(String title:new String[]{"Xong","Mặc định","Hủy"}){
   View v=find(box,title);assertNotNull(v);assertTrue(title,v.getWidth()>0&&v.getHeight()>0&&v.isEnabled());
  }
 }
 @Test public void threeLogosAndUndo()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String style=a.style.encode();
   Set<Integer> order=new HashSet<>();for(int k:Gallery.ORDER)assertTrue(order.add(k));
   assertEquals(Themes.all.length,order.size());
   String[] recovered=LogoSampler.normalized(a.pub.catalog,new String[]{"missing","luuly_zalo","luuly_zalo"});
   assertEquals(8,new HashSet<>(Arrays.asList(recovered)).size());
   tap(a,"Lọc Thú cưng");assertNotNull(find(a.frame,"8 bộ  ·  48 kiểu"));
   tap(a,"Thử logo");idle();snapDialog("sampler");
   select("dien thoai","luuly_phone");select("momo","luuly_momo");select("gmail","luuly_gmail");
   assertNotNull(find(dialog(),"Vị trí 1 · Điện thoại"));click("Xong");
   assertEquals("luuly_phone,luuly_momo,luuly_gmail",a.prefs.getString(LogoSampler.PREF,""));
   GallerySpec.snap(a,"sampled");
   assertNotNull(find(find(a.frame,"Xem bộ Cún Shiba"),"Điện thoại"));
   assertEquals(style,a.style.encode());assertTrue(a.edits.isEmpty());
   tap(a,"Xem bộ Cún Shiba");assertNotNull(find(a.frame,"Điện thoại"));
   tap(a,"So sánh");assertNotNull(find(a.frame,"MoMo"));
   tap(a,"Tạo APK riêng");assertEquals("vn.luuly.arcplus.theme101",a.actions.target().pkg);
   a.back();a.back();tap(a,"Thử logo");idle();
   select("momo","luuly_momo");assertNotNull(find(dialog(),"Vị trí 2 · Điện thoại"));
   click("Hủy");assertEquals(Catalog.PHONE,a.gallery.sampler.key(0));
   tap(a,"Thử logo");idle();click("Mặc định");click("Xong");assertFalse(a.prefs.contains(LogoSampler.PREF));
   assertEquals("luuly_zalo",a.gallery.sampler.key(0));assertEquals(style,a.style.encode());
  }
 }
 @Test @Config(qualifiers="vi-rVN-w320dp-h640dp-xhdpi") public void narrowAndRotate()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);a.getResources().getConfiguration().fontScale=1.25f;
   tap(a,"Thử logo");idle();select("windy","luuly_windywx");snapDialog("sampler320");
   EditText field=(EditText)pick(dialog(),EditText.class);field.setText("merlin");idle();
   ctl.recreate();a=ctl.get();for(int i=0;i<155&&a.pub==null;i++)idle();assertNotNull(a.pub);
   for(int i=0;i<5;i++)idle();
   assertEquals("merlin",((EditText)pick(dialog(),EditText.class)).getText().toString());
   select("merlin","luuly_merlinai");click("Xong");
   assertEquals("luuly_windywx",a.gallery.sampler.key(0));assertEquals("luuly_merlinai",a.gallery.sampler.key(1));
  }
 }
 @Test @Config(qualifiers="vi-rVN-w790dp-h370dp-land-xhdpi") public void horizontal()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);tap(a,"Thử logo");idle();snapDialog("sampler-wide");
   ((EditText)pick(dialog(),EditText.class)).setText("no-results-zz987");idle();
   assertEquals(0,((ListView)pick(dialog(),ListView.class)).getAdapter().getCount());
   click("Hủy");assertFalse(a.prefs.contains(LogoSampler.PREF));
  }
 }
}
