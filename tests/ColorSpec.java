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
@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ColorSpec {
 static void touch(View v,int code,float x,float y){
  MotionEvent e=MotionEvent.obtain(10,20,code,v.getWidth()*x,v.getHeight()*y,0);
  try{assertTrue(v.dispatchTouchEvent(e));}finally{e.recycle();}
 }
 static void drag(MainActivity a,String name,float x,float y){
  View v=StudioSpec.find(a.body,name);assertNotNull(name,v);assertTrue(v.getWidth()>0);
  touch(v,0,.2f,.35f);touch(v,2,.35f,.4f);touch(v,2,x,y);touch(v,1,x,y);
 }
 @Test public void colorHistoryAndRendering()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);
   StudioSpec.tap(a,"Xem bộ Lưu Ly");StudioSpec.tap(a,"Pha màu");ArcSpec.settle(a);assertEquals(1,a.studio.tab);
   String before=a.draft.encode();
   drag(a,"Bão hòa và độ sáng",.82f,.21f);
   String after=a.draft.encode();assertNotEquals(before,after);
   StudioSpec.tap(a,"Hoàn tác");assertEquals(before,a.draft.encode());
   StudioSpec.tap(a,"Làm lại");assertEquals(after,a.draft.encode());ArcSpec.settle(a);
   drag(a,"Dải sắc màu",.47f,.4f);
   StudioSpec.tap(a,"Chọn màu giữa");drag(a,"Bão hòa và độ sáng",.62f,.09f);
   drag(a,"Dải sắc màu",.61f,.5f);
   int middle=a.draft.middle;assertNotEquals(0,middle);
   drag(a,"Kéo điểm giữa",.68f,.5f);assertTrue(a.draft.stop>64);
   assertFalse(Lens.plate(a.draft).sameAs(Lens.plate(a.draft.stop(17))));
   assertEquals(a.draft.encode(),GlassStyle.decode(a.draft.encode()).encode());
   ArcSpec.page(a,"palette-drag");
   StudioSpec.tap(a,"Chọn màu logo");drag(a,"Bão hòa và độ sáng",.18f,.05f);
   assertNotEquals(Integer.valueOf(0xfff2f7ff),a.draft.tint);
   assertEquals(middle,a.draft.middle);String saved=a.draft.encode();
   View sv=StudioSpec.find(a.frame,"Bão hòa và độ sáng");touch(sv,0,.37f,.3f);touch(sv,3,.75f,.3f);
   assertEquals(saved,a.draft.encode());
   StudioSpec.tap(a,"Lưu vào chủ đề");assertEquals(saved,a.working().encode());
   StudioSpec.tap(a,"Dùng làm kiểu chung");assertEquals(saved,a.style.encode());
   ArcSpec.page(a,"custom-home");
   a.startEditor(a.pub.installed.get(6));StudioSpec.tap(a,"Hình");ArcSpec.settle(a);
   View preview=StudioSpec.pick(a.body.getChildAt(2),ImageView.class);
   assertNotNull(preview);
   touch(preview,0,.48f,.55f);touch(preview,2,.6f,.4f);touch(preview,1,.6f,.4f);
   assertEquals(16,a.draft.x);assertEquals(-16,a.draft.y);StudioSpec.tap(a,"Hoàn tác");
   assertEquals(0,a.draft.x);assertEquals(0,a.draft.y);ArcSpec.page(a,"shape");
  }
 }
 static void two(View v,int action,float x,float y){
  MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[2];
  MotionEvent.PointerCoords[] points=new MotionEvent.PointerCoords[2];
  for(int j=0;j<2;j++){
   props[j]=new MotionEvent.PointerProperties();props[j].id=j;props[j].toolType=MotionEvent.TOOL_TYPE_FINGER;
   points[j]=new MotionEvent.PointerCoords();points[j].x=v.getWidth()*(j==0?.3f:x);points[j].y=v.getHeight()*(j==0?.5f:y);
  }
  MotionEvent e=MotionEvent.obtain(10,20,action,2,props,points,0,0,1f,1f,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);
  try{assertTrue(v.dispatchTouchEvent(e));}finally{e.recycle();}
 }
 @Test public void pinchRotateAndCancel()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);a.startEditor(a.pub.installed.get(1));StudioSpec.tap(a,"Hình");ArcSpec.settle(a);
   View preview=StudioSpec.pick(a.body.getChildAt(2),ImageView.class);
   GlassStyle before=a.draft;
   for(int end:new int[]{MotionEvent.ACTION_CANCEL,MotionEvent.ACTION_UP}){
    touch(preview,0,.3f,.5f);
    two(preview,MotionEvent.ACTION_POINTER_DOWN|256,.6f,.5f);
    two(preview,MotionEvent.ACTION_MOVE,.72f,.28f);
    assertTrue(a.draft.rotation<before.rotation);assertTrue(a.draft.size>before.size);
    two(preview,MotionEvent.ACTION_POINTER_UP|256,.72f,.28f);
    touch(preview,end,.3f,.5f);
    if(end==MotionEvent.ACTION_UP){assertNotEquals(before.encode(),a.draft.encode());StudioSpec.tap(a,"Hoàn tác");}
    assertEquals(before.encode(),a.draft.encode());assertNull(a.studio.touching);
   }
  }
 }
 static View dialog(){
  return org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().getWindow().getDecorView();
 }
 static View item(View parent,String label){
  View v=StudioSpec.find(parent,label);assertNotNull(label,v);return v;
 }
 @Test public void widgetColorsCommitOnlyOnSave()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);
   String saved=a.style.encode();a.show(3);ArcSpec.settle(a);
   android.content.SharedPreferences p=a.getSharedPreferences("widget_options",0);
   for(boolean save:new boolean[]{false,true}){
    StudioSpec.tap(a,"Màu kính");item(dialog(),"Pha màu widget").performClick();
    View root=dialog();StudioSpec.idle();ArcSpec.measure(root,1137,1875);
    View color=item(root,"Sắc màu widget");touch(color,0,.86f,.5f);touch(color,1,.88f,.5f);
    item(root,"Màu cuối widget").performClick();touch(color,0,.67f,.5f);touch(color,1,.63f,.5f);
    ((SeekBar)item(root,"Độ đậm nền widget")).setProgress(59);StudioSpec.idle();
    assertFalse(p.contains("widget_one"));assertFalse(p.contains("widget_palette"));
    if(save)ArcSpec.snap(root,1137,1875,"widget-mix");
    item(root,save?"Lưu màu widget":"Hủy").performClick();
    assertEquals(save,p.contains("widget_one"));assertEquals(saved,a.style.encode());
   }
   assertEquals(59,p.getInt("widget_opacity",-1));assertEquals(-2,p.getInt("widget_palette",0));
   assertNotEquals(p.getInt("widget_one",0),p.getInt("widget_two",0));
  }
 }
 @Test public void compatibility(){
  GlassStyle old=GlassStyle.preset(9);
  String encoded=old.encode();String legacy=encoded.substring(0,encoded.lastIndexOf(','));
  assertEquals(47,GlassStyle.decode(legacy).stop);assertEquals(encoded,GlassStyle.decode(legacy).encode());
  GlassStyle g=old.stop(82).center(0xff2345bd).adjust(1,75).withTint(0xff123456);
  assertEquals(82,g.stop);assertEquals(47,Batch.merge(old,g,Batch.LAYOUT).stop);
  assertEquals(82,Batch.merge(old,g,Batch.GLASS).stop);
  for(int n=0;n<4;n++)assertEquals(82,ColorDesk.replace(g,n,0xff123456).stop);
 }
}
