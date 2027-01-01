package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static vn.luuly.arcplus.StudioSpec.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class GallerySpec {
 static void snap(MainActivity a,String title)throws Exception{
  ArcSpec.settle(a);ArcSpec.page(a,title);
 }
 @Test public void exploreAndTry()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);
   String saved=a.style.encode();
   for(Themes.Set s:Themes.all)assertNotNull(find(a.body,"Xem bộ "+s.name));
   snap(a,"arc4-home");
   ScrollView scroll=(ScrollView)pick(a.body,ScrollView.class);
   scroll.fullScroll(View.FOCUS_DOWN);snap(a,"arc4-more");
   tap(a,"Xem bộ Đất sét");assertEquals(4,a.mode);snap(a,"arc4-clay");
   tap(a,"Thử Bạc hà");tap(a,"Nền sáng");tap(a,"App trên máy");tap(a,"Tiếp  ›");snap(a,"arc4-real");
   assertEquals(saved,a.style.encode());a.back();assertEquals(saved,a.style.encode());
   tap(a,"Yêu thích Neon");tap(a,"Yêu thích");assertNotNull(find(a.body,"Xem bộ Neon"));assertNull(find(a.body,"Xem bộ Lưu Ly"));
   tap(a,"Xem bộ Neon");tap(a,"Thử Hồng tím");snap(a,"arc4-neon");
   tap(a,"Dùng làm kiểu chung");assertEquals(17,a.style.material);
   assertEquals(a.style.encode(),a.prefs.getString("look",""));
   tap(a,"Hoàn tác kiểu chung");assertEquals(saved,a.style.encode());a.back();
   tap(a,"Tất cả");tap(a,"Xem bộ Neon");tap(a,"Dùng làm kiểu chung");assertEquals(17,a.style.material);a.back();
   tap(a,"Tối");assertNotNull(find(a.body,"Xem bộ Neon"));
   tap(a,"Sáng");assertNull(find(a.body,"Xem bộ Neon"));
   tap(a,"Tất cả");tap(a,"Xem bộ Lưu Ly");tap(a,"Thử Trong sáng");tap(a,"Tùy chỉnh");
   assertEquals(8,a.draft.material);assertEquals(17,a.style.material);a.back();assertEquals(17,a.style.material);
  }
 }
 @Test public void customizeOverridesAndReopen()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String before=a.style.encode();
   a.startEditor(a.pub.installed.get(0));tap(a,"Pixel");assertEquals(Themes.PIXEL,Themes.family(a.draft));tap(a,"Chọn Kẹo đỏ");
   tap(a,"Hiệu ứng");assertNotNull(find(a.body,"Cỡ điểm ảnh"));snap(a,"arc4-editor");
   tap(a,"Màu");ArcSpec.settle(a);ColorSpec.drag(a,"Kéo điểm giữa",.69f,.5f);
   assertEquals(30,a.draft.material);assertTrue(a.draft.stop>60);tap(a,"Lưu cho app này");
   String key=Publisher.component(a.pub.installed.get(0));
   assertEquals(30,a.edits.get(key).own.material);assertEquals(before,a.style.encode());
   a.show(0);tap(a,"Xem bộ Lưu Ly");tap(a,"Chỉnh nhóm");a.batch.keys.addAll(new ArrayList<>(a.pub.labels.keySet()).subList(2,8));
   a.startBatch();tap(a,"Sticker");tap(a,"Chọn Chanh soda");snap(a,"arc4-batch");
   Set<String> apps=new LinkedHashSet<>(a.batch.keys);tap(a,"Áp dụng cho 6 app");
   for(String k:apps)assertEquals(38,a.edits.get(k).own.material);
   tap(a,"Hoàn tác nhóm");assertEquals(1,a.edits.size());
   a.show(0);a.back();tap(a,"Xem bộ Cắt giấy");tap(a,"Thử Rừng tre");
   ctl.recreate();a=ctl.get();for(int i=0;i<150&&a.pub==null;i++)idle();assertEquals(4,a.mode);
   tap(a,"Dùng làm kiểu chung");assertEquals(22,a.style.material);
   assertEquals(30,a.edits.get(key).own.material);
  }
 }
 @Test public void themesSearchAndRange(){
  assertEquals(164,Themes.all.length);assertEquals(976,Themes.TOTAL);
  for(int f=0;f<Themes.all.length;f++)for(int k=0;k<Themes.size(f);k++){
   int id=Themes.index(f,k);assertEquals(f,Themes.family(id));
   assertEquals(id,GlassStyle.decode(GlassStyle.preset(id).encode()).material);
  }
  assertEquals(Atlas.COTTON,ThemeFinder.results("bong gon").get(0).f);
  assertEquals(Atlas.IRON,ThemeFinder.results("sắt").get(0).f);
  assertEquals(Atlas.DOTS,ThemeFinder.results("nothing").get(0).f);
  assertEquals(Themes.index(Atlas.BEAR,2),ThemeFinder.results("gau truc").get(0).id);
  assertEquals(Themes.index(Atlas.BALL,1),ThemeFinder.results("bong ro").get(0).id);
  assertEquals(0,ThemeFinder.results("vo798QZz").size());
 }
 static void search(MainActivity a,String query)throws Exception{
  tap(a,"Tìm chủ đề");idle();
  android.app.AlertDialog pop=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
  assertTrue(pop.isShowing());
  EditText input=(EditText)pick(pop.getWindow().getDecorView(),EditText.class);assertNotNull(input);
  input.setText(query);idle();input.onEditorAction(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);idle();
  assertFalse(pop.isShowing());
 }
 @Test public void collectionToGroup()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String before=a.style.encode();
   snap(a,"arc41-onboard");
   ImageView first=(ImageView)pick(find(a.frame,"Xem bộ Mũ phi hành gia"),ImageView.class);
   assertNotNull(first.getDrawable());
   ImageView last=(ImageView)pick(find(a.frame,"Xem bộ Sticker"),ImageView.class);
   assertNull(last.getDrawable());
   tap(a,"Lọc Mềm mại");assertNotNull(find(a.body,"Xem bộ Mèo bông"));assertNull(find(a.body,"Xem bộ Bóng gương"));
   tap(a,"Xem bộ Thú nhồi bông");tap(a,"Thử Gấu trúc");snap(a,"arc41-toy");
   a.back();assertEquals(before,a.style.encode());
   search(a,"bong ro");assertEquals(4,a.mode);snap(a,"arc41-ball");
   tap(a,"Dùng làm kiểu chung");assertEquals(Themes.index(Atlas.BALL,1),a.style.material);
   tap(a,"Chỉnh nhóm");a.batch.keys.addAll(new ArrayList<>(a.pub.labels.keySet()).subList(0,4));a.startBatch();
   search(a,"bong gon");assertEquals(Atlas.COTTON,Themes.family(a.draft));
   tap(a,"Hiệu ứng");assertNotNull(find(a.body,"Độ tơi"));snap(a,"arc41-soft");
   tap(a,"Áp dụng cho 4 app");assertEquals(4,a.edits.size());
   tap(a,"Hoàn tác nhóm");assertTrue(a.edits.isEmpty());
  }
 }
}
