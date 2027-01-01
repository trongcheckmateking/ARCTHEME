package vn.luuly.arcplus;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.*;
import android.view.*;
import android.widget.SeekBar;
import java.nio.file.*;
import java.util.ArrayList;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;
import static vn.luuly.arcplus.StudioSpec.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Studio51Spec {
 @Test public void compareGroupDoesNotSaveOrChangeSource() throws Exception {
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);
   ArrayList<String> group=new ArrayList<>(a.pub.labels.keySet());
   a.batch.keys.addAll(group.subList(0,3));a.startBatch();
   a.draft=GlassStyle.preset(982);a.edit();String before=a.draft.encode();
   tap(a,"So sánh");idle();
   AlertDialog dialog=ShadowAlertDialog.getLatestAlertDialog();assertTrue(dialog.isShowing());
   View root=dialog.getWindow().getDecorView();
   CompareSheet.Split split=(CompareSheet.Split)pick(root,CompareSheet.Split.class);
   SeekBar slider=(SeekBar)pick(root,SeekBar.class);assertEquals(50,slider.getProgress());
   CharSequence first=split.getContentDescription();
   find(root,"Icon trước").performClick();assertNotEquals(first,split.getContentDescription());
   find(root,"Icon tiếp theo").performClick();assertEquals(first,split.getContentDescription());
   find(root,"Nền sáng").performClick();assertNotNull(find(root,"Nền tối"));assertFalse(a.bright);
   find(root,"Đang dùng").performClick();assertEquals(100,slider.getProgress());
   find(root,"Bản chỉnh").performClick();assertEquals(0,slider.getProgress());
   ArcSpec.measure(split,500,500);
   for(int event:new int[]{MotionEvent.ACTION_DOWN,MotionEvent.ACTION_MOVE,MotionEvent.ACTION_UP}){
    MotionEvent motion=MotionEvent.obtain(0,1,event,165,100,0);split.onTouchEvent(motion);motion.recycle();
   }
   assertEquals(33,slider.getProgress());find(root,"Đóng").performClick();idle();
   assertFalse(dialog.isShowing());assertTrue(a.edits.isEmpty());assertEquals(before,a.draft.encode());
   assertEquals(3,a.batch.keys.size());assertTrue(a.batch.editing);
  }
 }
 @Test public void splitIsPixelAccurate()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);CompareSheet.Split v=new CompareSheet.Split(a);ArcSpec.measure(v,300,300);
   Bitmap left=Bitmap.createBitmap(40,40,Bitmap.Config.ARGB_8888),right=left.copy(Bitmap.Config.ARGB_8888,true);
   left.eraseColor(Color.RED);right.eraseColor(Color.BLUE);v.pair(left,right);
   Bitmap b=Bitmap.createBitmap(300,300,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);
   for(int i:new int[]{0,50,100}){
    v.split(i);v.draw(c);
    assertEquals(i==0?Color.BLUE:Color.RED,b.getPixel(80,150));
    assertEquals(i==100?Color.RED:Color.BLUE,b.getPixel(220,150));
   }
  }
 }
 @Test public void releaseIsOnlyOpenedOnTap()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);tap(a,"Cá nhân");
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());tap(a,"Bản cập nhật");
   Intent i=Shadows.shadowOf(a).getNextStartedActivity();assertEquals(Intent.ACTION_VIEW,i.getAction());
   assertEquals("https://github.com/trongcheckmateking/ARCTHEME/releases/latest",i.getDataString());
  }
 }
 @Test public void releaseArt()throws Exception{
  assertEquals(176,Themes.all.length);assertEquals(1048,Themes.TOTAL);
  Art art=new Art(RuntimeEnvironment.getApplication());
  Bitmap out=Bitmap.createBitmap(1400,1510,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(out);
  Paint p=new Paint(7);out.eraseColor(0xff070a0e);p.setTypeface(Typeface.create("sans-serif-medium",0));
  p.setTextSize(26);p.setColor(Panel.MINT);p.setLetterSpacing(.11f);c.drawText("ARC STUDIO   /   5.1",68,76,p);
  p.setTextSize(72);p.setColor(Panel.TEXT);p.setLetterSpacing(-.035f);c.drawText("12 chủ đề mới",64,170,p);
  p.setLetterSpacing(0f);
  String[] names={"luuly_zalo","luuly_gmail","luuly_phone","luuly_youtube","luuly_chatgpt","luuly_momo","luuly_telegram","luuly_instagram","luuly_phone","luuly_zalo","luuly_youtube","luuly_chatgpt"};
  for(int i=0;i<12;i++){
   int row=i/4,x=219+i%4*320,y=253+row*413,id=976+i*6;
   assertEquals(id,Themes.first(164+i));
   if(i%4==0){
    p.setTextAlign(Paint.Align.LEFT);p.setColor(new int[]{0xfffbc887,0xffffbdda,Panel.MINT}[row]);p.setTextSize(37);
    c.drawText(Atlas.sections[27+row],68,y,p);p.setColor(0xff27303a);c.drawRect(293,y-13,1328,y-11,p);
   }
   GlassStyle g=GlassStyle.preset(id);Bitmap icon=art.render(names[i],g);
   c.drawBitmap(icon,null,new Rect(x-121,y+32,x+121,y+274),p);
   p.setTextAlign(Paint.Align.CENTER);p.setColor(Panel.TEXT);p.setTextSize(31);c.drawText(Themes.name(g),x,y+321,p);
  }
  Files.write(Paths.get("checks/Arc-5.1.png"),Art.png(out));out.recycle();
 }
}
