package vn.luuly.arcplus;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.widget.*;
import android.view.View;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static vn.luuly.arcplus.StudioSpec.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PetFlowSpec {
 @Test public void chooseCareAndRestore()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String original=a.style.encode();
   tap(a,"Lọc Đại dương");tap(a,"Xem bộ Sứa phát sáng");
   tap(a,"Widget");tap(a,"Widget Cá nhân");idle();
   assertNotNull(find(a.body,"Chọn nền Thú cưng"));
   tap(a,"Chọn bé");idle();
   AlertDialog picker=ShadowAlertDialog.getLatestAlertDialog();
   View root=picker.getWindow().getDecorView();
   assertTrue(find(root,"Thỏ sữa").performClick());
   ((EditText)pick(root,EditText.class)).setText("Mochi");
   picker.getButton(-1).performClick();idle();
   tap(a,"Vuốt ve Mochi");tap(a,"Cho ăn");tap(a,"Chơi");
   assertNotNull(find(a.body,"Đủ 3 việc hôm nay   ·   +20 XP"));
   assertNotNull(find(a.body,"Cấp 2   ·   5/60 XP"));
   GallerySpec.snap(a,"arc48-thu-cung");
   tap(a,"Chuyển động và widget khác");idle();
   AlertDialog settings=ShadowAlertDialog.getLatestAlertDialog();
   View controls=settings.getWindow().getDecorView();
   assertTrue(((CheckBox)find(controls,"Pin")).isChecked());
   CheckBox today=(CheckBox)find(controls,"Hôm nay");
   Switch moving=(Switch)find(controls,"Chuyển động tự động");
   assertFalse(today.isChecked());assertTrue(moving.isChecked());
   today.performClick();moving.performClick();
   assertTrue(today.isChecked());assertFalse(moving.isChecked());
   settings.getButton(-1).performClick();idle();
   tap(a,"Chuyển động và widget khác");idle();
   settings=ShadowAlertDialog.getLatestAlertDialog();controls=settings.getWindow().getDecorView();
   assertTrue(((CheckBox)find(controls,"Hôm nay")).isChecked());
   assertFalse(((Switch)find(controls,"Chuyển động tự động")).isChecked());
   settings.getButton(-2).performClick();idle();
   tap(a,"Ngủ");assertFalse(find(a.body,"Chơi").isEnabled());tap(a,"Dậy");
   assertTrue(find(a.body,"Chơi").isEnabled());
   tap(a,"Chọn bé");idle();
   picker=ShadowAlertDialog.getLatestAlertDialog();
   root=picker.getWindow().getDecorView();assertTrue(find(root,"Gấu trúc").performClick());
   picker.getButton(-2).performClick();idle();
   assertNotNull(find(a.body,"Vuốt ve Mochi"));
   assertEquals(original,a.style.encode());
  }
 }
}
