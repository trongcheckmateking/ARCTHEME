package vn.luuly.arcplus;
import android.app.AlertDialog;
import android.view.View;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static vn.luuly.arcplus.StudioSpec.*;
import static vn.luuly.arcplus.GallerySpec.snap;
@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Hub50Spec {
 @Test public void rootNavigationAndProfile()throws Exception{
  try(ActivityController<MainActivity> b=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=b.get();waitFor(a);assertEquals(5,a.nav.getChildCount());
   tap(a,"Studio");assertEquals(6,a.tab);snap(a,"studio50");tap(a,"Cá nhân");assertEquals(5,a.tab);
   String original=a.style.encode();tap(a,"Lưu bản phối");snap(a,"profile50");a.saveGlobal(GlassStyle.preset(7));
   tap(a,"Khôi phục");ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick();idle();
   assertEquals(original,a.style.encode());assertEquals(6,a.tab);tap(a,"Widget");assertEquals(3,a.tab);
   tap(a,"Khám phá");assertEquals(0,a.tab);tap(a,"Mew");
   assertEquals("vn.luuly.arcwidgets.MewSettings",Shadows.shadowOf(a).getNextStartedActivity().getComponent().getClassName());
  }
 }
 @Test @Config(qualifiers="vi-rVN-w320dp-h640dp-xhdpi")
 public void compactStudio()throws Exception{
  try(ActivityController<MainActivity> b=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=b.get();waitFor(a);tap(a,"Studio");ArcSpec.snap(a.frame,640,1280,"studio50-small");
   assertTrue(a.nav.getBottom()<=1280);tap(a,"Chỉnh chủ đề hiện tại");assertTrue(a.gallery.inside());
   assertNotNull(find(a.nav,"Kho icon"));
  }
 }
}
