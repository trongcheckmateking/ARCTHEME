package vn.luuly.arcwidgets;

import android.content.*;
import android.graphics.*;
import android.os.Environment;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.time.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowStatFs;
import vn.luuly.arcplus.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WidgetSheetSpec {
 private static final int W=1080,LEFT=60;
 Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 void line(Canvas c,String val,int x,int y,int size,int color){
  pen.setColor(color);pen.setTextSize(size);pen.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  c.drawText(val,x,y,pen);
 }
 @Test public void preview()throws Exception{
  Context c=RuntimeEnvironment.getApplication();
  SharedPreferences p=GlassWidget.prefs(c);p.edit().clear().apply();
  TasksWidget.store(c,new String[]{"Ôn từ vựng","Đọc 15 trang sách","Gọi về nhà"});TasksWidget.toggle(c,0);
  p.edit().putString(CountdownWidget.DAY,LocalDate.now().plusDays(12).toString())
   .putString(CountdownWidget.TITLE,"Chuyến đi Đà Lạt").apply();
  ShadowStatFs.registerStats(Environment.getDataDirectory(),62500000,20000000,20000000);
  GlassWidget[] views={new TasksWidget(),new CountdownWidget(),new WorldWidget(),new StorageWidget(),new SwitchesWidget()};
  int[] theme={358,371,394,353,388};
  Bitmap b=Bitmap.createBitmap(W,2960,Bitmap.Config.ARGB_8888);Canvas sheet=new Canvas(b);
  sheet.drawColor(0xff090a10);line(sheet,"ARC STUDIO    /    4.4",LEFT,74,32,0xff82eadb);
  line(sheet,"5 widget mới",LEFT,162,74,0xfff7f9fe);
  int y=182;
  for(int n=0;n<views.length;n++){
   GlassWidget w=views[n];String id=ArcSpec.preset(theme[n]);WidgetTheme bg=new WidgetTheme(id);
   p.edit().putString(w.overrideKey(),id).apply();assertEquals(id,w.override(c).id());
   View view=w.views(c,20+n).apply(c,new FrameLayout(c));
   if(w instanceof WorldWidget){
    long now=Instant.parse("2026-12-29T03:09:00Z").toEpochMilli();
    android.os.SystemClock.setCurrentTimeMillis(now);
    for(int clock:new int[]{R.id.value,R.id.time_two,R.id.day_here,R.id.day_there}){
     TextClock text=view.findViewById(clock);text.setTimeZone(text.getTimeZone());
    }
   }
   int h=w.tall()?642:395;
   line(sheet,"0"+(n+1)+"     "+bg.name()+"   ·   "+bg.variant(),LEFT,y+55,32,0xffcdd1e0);
   y+=80;
   for(int rep=0;rep<2;rep++){
    view.measure(View.MeasureSpec.makeMeasureSpec(W-LEFT*2,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
    view.layout(0,0,W-LEFT*2,h);
   }
   view.getViewTreeObserver().dispatchOnPreDraw();sheet.save();sheet.translate(LEFT,y);view.draw(sheet);sheet.restore();y+=h+12;
  }
  assertTrue(y<2900);
  line(sheet,"Ảnh dựng từ widget Android với dữ liệu mẫu",LEFT,2910,32,0xffa6acbe);
  try(OutputStream out=new FileOutputStream("checks/arc43-widgets.png")){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}
  b.recycle();
 }
}
