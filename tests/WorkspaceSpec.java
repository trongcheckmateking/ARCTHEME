package vn.luuly.arcplus;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.view.*;
import android.widget.*;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static vn.luuly.arcplus.StudioSpec.*;
import static vn.luuly.arcplus.GallerySpec.snap;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WorkspaceSpec {
 private static void answer(int response)throws Exception{
  AlertDialog d=ShadowAlertDialog.getLatestAlertDialog();
  assertTrue(d.isShowing());d.getButton(response).performClick();idle();
 }
 private static void ready(MainActivity a)throws Exception{
  for(int i=0;i<155&&a.pub==null;i++)idle();
  assertNotNull(a.pub);
 }
 @Test public void homeToPersonalStudio()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String saved=a.style.encode();
   assertEquals(View.VISIBLE,a.nav.getVisibility());assertNull(find(a.frame,"Chỉnh nhóm"));
   for(String root:ArcShelf.LABELS)assertNotNull(find(a.nav,root));
   snap(a,"arc42-home");
   tap(a,"Xem bộ Lưu Ly");assertEquals(Themes.GLASS,Themes.family(a.working()));
   for(String title:new String[]{"Kiểu","Ứng dụng","Kho icon","Widget","Áp dụng"})assertNotNull(find(a.nav,title));
   snap(a,"arc42-luuly");
   tap(a,"Thử Trong sáng");tap(a,"Pha màu");assertEquals(8,a.draft.material);tap(a,"Hủy");
   assertEquals(8,a.working().material);a.back();assertFalse(a.gallery.inside());
   tap(a,"Xem bộ Thú nhồi bông");tap(a,"Thử Thỏ kem");snap(a,"arc42-plush");
   tap(a,"So sánh");snap(a,"arc42-compare");
   ctl.recreate();a=ctl.get();ready(a);
   assertEquals(4,a.mode);assertNotNull(find(a.body,"Xem đủ"));
   assertEquals(Themes.index(Atlas.BEAR,1),a.working().material);
   tap(a,"Tùy chỉnh");tap(a,"Hiệu ứng");a.draft=a.draft.adjust(7,43);
   String customized=a.draft.encode();tap(a,"Lưu vào chủ đề");
   assertEquals(saved,a.style.encode());assertEquals(customized,a.working().encode());
   a.back();tap(a,"Xem bộ Lưu Ly");assertEquals(saved,a.working().encode());
   a.back();tap(a,"Xem bộ Thú nhồi bông");assertEquals(customized,a.working().encode());
   tap(a,"Kho icon");assertEquals(2,a.tab);assertNotNull(find(a.frame,"Về chủ đề Thú nhồi bông"));
   a.back();tap(a,"Ứng dụng");assertEquals(1,a.tab);tap(a,"Kiểu");
   tap(a,"Áp dụng");answer(-2);assertEquals(4,a.mode);assertEquals(saved,a.style.encode());
   tap(a,"Áp dụng");answer(-3);assertEquals(4,a.tab);assertEquals(saved,a.style.encode());
   a.back();tap(a,"Áp dụng");answer(-1);assertEquals(customized,a.style.encode());
   assertEquals(4,a.tab);a.back();tap(a,"Hoàn tác kiểu chung");assertEquals(saved,a.style.encode());
  }
 }
 @Test public void groupOnly()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String saved=a.style.encode();
   String key=Publisher.component(a.pub.installed.get(0));
   GlassStyle local=a.style.withSize(76).adjust(4,-8).adjust(5,5).adjust(12,-14);
   a.saveOne(a.pub.installed.get(0),new Custom("luuly_phone",local));
   tap(a,"Xem bộ Bông gòn");tap(a,"Thử Khoai môn");
   tap(a,"Chỉnh nhóm");tap(a,"Hủy");assertEquals(4,a.mode);
   tap(a,"Chỉnh nhóm");a.batch.keys.add(key);
   a.batch.keys.add(Publisher.component(a.pub.installed.get(1)));a.startBatch();
   int chosen=Themes.index(Atlas.COTTON,3);assertEquals(chosen,a.draft.material);
   tap(a,"Áp dụng cho 2 app");assertEquals(2,a.edits.size());assertEquals(saved,a.style.encode());
   Custom changed=a.edits.get(key);assertEquals("luuly_phone",changed.source);
   assertEquals(76,changed.own.size);assertEquals(-8,changed.own.x);assertEquals(5,changed.own.y);assertEquals(-14,changed.own.rotation);
   assertEquals(chosen,changed.own.material);tap(a,"Hoàn tác nhóm");
   assertEquals(1,a.edits.size());assertEquals(local.encode(),a.edits.get(key).own.encode());
   a.back();assertEquals(4,a.mode);assertEquals(chosen,a.working().material);
   a.back();assertFalse(a.gallery.inside());
  }
 }
 @Test public void newWidgetPicker()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);
   SharedPreferences options=a.getSharedPreferences("widget_options",0);
   tap(a,"Xem bộ Sen Việt");String material=a.working().encode();
   tap(a,"Widget");tap(a,"Widget Mới");idle();
   assertNull(find(a.body,"Chọn nền Hộp thư"));
   for(String w:new String[]{"Việc cần làm","Đếm ngược","Giờ thế giới","Bộ nhớ máy","Cài đặt nhanh"})
    assertNotNull(w,find(a.body,"Chọn nền "+w));
   snap(a,"arc43-widget");
   for(int index=0;index<2;index++){
    tap(a,"Chọn nền Đếm ngược");idle();
    ListView list=ShadowAlertDialog.getLatestAlertDialog().getListView();
    list.performItemClick(list.getAdapter().getView(index,null,list),index,index);idle();
    assertEquals(index==0?material:null,options.getString("skin_for_CountdownWidget",null));
    assertFalse(options.contains("arc_widget_style"));assertFalse(options.contains("skin_for_TasksWidget"));
   }
   tap(a,"Widget Thư");idle();
   assertNotNull(find(a.body,"Chọn nền Hộp thư"));assertNull(find(a.body,"Chọn nền Đếm ngược"));
  }
 }
 @Test public void widgetPreviewAndConsent()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String saved=a.style.encode();
   SharedPreferences options=a.getSharedPreferences("widget_options",0);
   tap(a,"Xem bộ Bông gòn");String material=a.working().encode();
   tap(a,"Widget");assertEquals(3,a.tab);snap(a,"arc42-widget");
   assertFalse(options.contains("arc_widget_style"));tap(a,"Dùng nền Bông gòn");answer(-2);
   assertFalse(options.contains("arc_widget_style"));
   tap(a,"Dùng nền Bông gòn");answer(-1);
   assertEquals(material,options.getString("arc_widget_style",""));assertEquals(-3,options.getInt("widget_palette",0));
   snap(a,"arc42-widget-saved");assertNotNull(find(a.body,"✓  Đang dùng"));
   ctl.recreate();a=ctl.get();ready(a);assertEquals(material,a.working().encode());
   a.back();a.back();tap(a,"Xem bộ Lưu Ly");tap(a,"Widget");
   assertNotNull(find(a.body,"Dùng nền Lưu Ly"));
   assertEquals(material,options.getString("arc_widget_style",""));assertEquals(saved,a.style.encode());
  }
 }
 @Test public void featuredAndLocal()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String saved=a.style.encode();
   tap(a,"Lọc Mới");int found=0;
   for(Themes.Set theme:Themes.all)if(find(a.body,"Xem bộ "+theme.name)!=null)found++;
   assertEquals(24,found);assertNotNull(find(a.body,"Xem bộ Tên lửa"));
   assertNull(find(a.body,"Xem bộ Đèn lồng"));snap(a,"arc43-new-page");
   tap(a,"Lọc Mới");
   tap(a,"Xem bộ Đèn lồng");tap(a,"Thử Tím Huế");
   int id=Themes.index(Atlas.LANTERN,5);assertEquals(id,a.working().material);
   tap(a,"Tùy chỉnh");tap(a,"Hiệu ứng");assertNotNull(find(a.body,"Số nan lồng"));
   a.draft=a.draft.adjust(8,93);
   ctl.recreate();a=ctl.get();ready(a);
   assertEquals(1,a.mode);assertEquals(93,a.draft.prism);assertEquals(id,a.working().material);
   tap(a,"Lưu vào chủ đề");assertEquals(93,a.working().prism);a.back();
   tap(a,"Lọc Việt Nam");assertNull(find(a.body,"Xem bộ Đĩa than"));
   assertNotNull(find(a.body,"Xem bộ Trống đồng"));assertNotNull(find(a.body,"Xem bộ Khảm trai"));
   GallerySpec.search(a,"den long");assertEquals(93,a.working().prism);
   a.back();GallerySpec.search(a,"dia than");assertEquals(Atlas.VINYL,Themes.family(a.working()));
   assertEquals(saved,a.style.encode());assertFalse(a.prefs.contains("look"));
  }
 }
 @Test public void renderEveryFamily(){
  for(int k=0;k<Themes.all.length;k++){
   GlassStyle g=GlassStyle.preset(Themes.first(k));WidgetTheme t=new WidgetTheme(g.encode());
   assertEquals(Themes.name(g),t.name());assertEquals(337,t.plate(t.light(),true,true).getHeight());
   assertSame(t.plate(t.light(),true,true),t.plate(t.light(),true,true));
   assertEquals(268,t.plate(!t.light(),false,false).getWidth());
  }
 }
 @Test @Config(qualifiers="vi-rVN-w895dp-h411dp-land-xhdpi")
 public void wideScreen()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);tap(a,"Xem bộ Sắt rèn");tap(a,"So sánh");
   for(int j=0;j<6;j++)idle();ArcSpec.snap(a.frame,1790,822,"arc42-wide");
   assertTrue(a.nav.getBottom()<=822);assertTrue(find(a.body,"Thử Thép lạnh").getWidth()>0);
  }
 }
}
