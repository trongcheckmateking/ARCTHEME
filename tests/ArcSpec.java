package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.os.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.zip.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ArcSpec {
 public static String preset(int id){return GlassStyle.preset(id).encode();}
 static void measure(View root,int w,int h){root.measure(View.MeasureSpec.makeMeasureSpec(w,1073741824),View.MeasureSpec.makeMeasureSpec(h,1073741824));root.layout(0,0,w,h);}
 public static void snap(View root,int w,int h,String filename)throws Exception{
  measure(root,w,h);measure(root,w,h);root.getViewTreeObserver().dispatchOnPreDraw();
  Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);b.eraseColor(0xff11253d);root.draw(new Canvas(b));
  try(FileOutputStream out=new FileOutputStream("checks/"+filename+".png")){out.write(Art.png(b));}b.recycle();
 }
 static void settle(MainActivity a)throws Exception{
  measure(a.frame,1233,2685);
  for(int i=0;i<8;i++){Shadows.shadowOf(Looper.getMainLooper()).idleFor(140,TimeUnit.MILLISECONDS);Thread.sleep(55);}
 }
 static void page(MainActivity a,String name)throws Exception{
  View root=a.frame;
  root.dispatchApplyWindowInsets(new WindowInsets.Builder().setInsets(WindowInsets.Type.statusBars(),Insets.of(0,66,0,0)).setInsets(WindowInsets.Type.navigationBars(),Insets.of(0,0,0,30)).build());
  Shadows.shadowOf(Looper.getMainLooper()).idleFor(500,TimeUnit.MILLISECONDS);
  a.body.animate().cancel();a.body.setAlpha(1);a.body.setTranslationY(0);
  settle(a);snap(root,1233,2685,name);
 }
 static ResolveInfo entry(String p,String label,int n){
  ResolveInfo r=new ResolveInfo();ActivityInfo a=new ActivityInfo();a.applicationInfo=new ApplicationInfo();a.applicationInfo.packageName=p;a.packageName=p;a.name=p+".Home"+n;
  a.nonLocalizedLabel=label;r.nonLocalizedLabel=label;r.activityInfo=a;
  return r;
 }
 static void simulate(Publisher pub)throws Exception{
  int n=0;
  pub.installed.clear();
  for(String line:Files.readAllLines(Paths.get("device-review.tsv")).subList(1,128)){
   String[] fields=line.split("\t",-1);String label=fields[0],pkg=fields[2].isEmpty()?"unknown.example"+n:fields[2];if(label.endsWith(" 1"))pkg="org.clone.app"+n;
   if(label.matches("(Dịch|Tài liệu|Lịch|Ảnh) .*"))label=label.replace(" ColorOS","").replace(" Google","");
   ResolveInfo entry=entry(pkg,label,n++);String k=Publisher.component(entry),hit=pub.catalog.match(k,label);
   assertEquals(label+" "+pkg,fields[1],hit);pub.labels.put(k,label);pub.auto.put(k,hit);pub.installed.add(entry);
  }
  assertEquals(127,pub.known());assertNull(pub.catalog.match("org.missing.demo/.Home","App trống"));assertNull(pub.catalog.match("unknown/.Home","Dịch"));
  assertEquals("luuly_gamehelper",pub.catalog.match("com.oplus.games/.Home","Trợ lý trò chơi"));
  System.out.println("UI fixtures: "+n+" matched. Unknown app has no preset.");
 }
 @Test public void swatchGallery()throws Exception{
  Art art=new Art(RuntimeEnvironment.getApplication());
  Bitmap page=Bitmap.createBitmap(1560,2110,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(page);Paint p=new Paint(3);page.eraseColor(Panel.BG);
  p.setTypeface(Typeface.create("sans-serif-medium",0));p.setColor(Panel.MINT);p.setTextSize(27);p.setLetterSpacing(.1f);
  c.drawText("ARC STUDIO   /   4.8",60,70,p);p.setLetterSpacing(-.034f);p.setColor(Panel.TEXT);p.setTextSize(81);
  c.drawText("48 phối màu",57,164,p);
  p.setLetterSpacing(0f);p.setTextSize(32);p.setColor(Panel.SUB);c.drawText("Bản sáng ở bên trái, bản tối ở bên phải.",869,156,p);
  String[] names={"luuly_zalo","luuly_momo","luuly_gmail","luuly_chatgpt","luuly_youtube","luuly_phone","luuly_vneid","luuly_instagram"};
  for(int i=0;i<24;i++){
   int col=i%3,row=i/3,l=60+col*488,t=217+row*230;
   RectF r=new RectF(l,t,l+464,t+208);p.setColor(Panel.CARD);c.drawRoundRect(r,34,34,p);
   p.setColor(Panel.TEXT);p.setTextSize(32);c.drawText(Palette.names[i],l+25,t+46,p);
   p.setShader(new LinearGradient(l+346,t,l+437,t,Palette.chip(i,1),Palette.chip(i,0),Shader.TileMode.CLAMP));
   c.drawRoundRect(new RectF(l+352,t+24,l+439,t+46),11,11,p);p.setShader(null);
   for(int j=0;j<2;j++){
    boolean light=j==0;GlassStyle style=Palette.look(i,light);
    int x=l+13+j*221,y=t+66;
    int[] f=Palette.pair(i,light);
    p.setShader(new LinearGradient(x,y,x+217,y+127,Palette.mix(f[0],light?0xffffffff:Panel.BG,.5f),Palette.mix(f[1],light?0xffeaf4fe:Panel.CARD,.53f),Shader.TileMode.CLAMP));
    c.drawRoundRect(new RectF(x,y,x+217,y+128),24,24,p);p.setShader(null);
    for(int z=0;z<2;z++){
     int left=x+5+104*z;Bitmap icon=art.render(names[(row+z*3)%8],style);
     c.drawBitmap(icon,null,new RectF(left,y+12,left+104,y+116),p);icon.recycle();
    }
   }
  }
  try(FileOutputStream out=new FileOutputStream("checks/colors.png")){out.write(Art.png(page));}
  page.recycle();
 }
 @Test public void colors()throws Exception{
  assertEquals(24,Palette.names.length);
  Set<String> values=new HashSet<>();Set<Integer> plates=new HashSet<>();
  for(int i=0;i<24;i++)for(boolean light:new boolean[]{false,true}){
   GlassStyle g=Palette.look(i,light);values.add(g.encode());
   assertEquals(g.encode(),GlassStyle.decode(g.encode()).encode());
   Bitmap b=Lens.plate(g);
   assertEquals(0,Color.alpha(b.getPixel(0,0)));plates.add(b.getPixel(119,110));
  }
  assertEquals(48,values.size());assertEquals(48,plates.size());
  GlassStyle old=GlassStyle.decode("-,4,100,100,100,0,0,0");
  assertEquals(0,old.material);assertFalse(old.custom());assertEquals(GlassStyle.standard().encode(),old.encode());
  Bitmap photo=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888);photo.eraseColor(0xffdb6dfa);photo.setPixel(7,17,0xff0aabb8);
  int[] extracted=ColorLab.fromPhoto(photo);assertEquals("#DB6DFA",ColorLab.code(extracted[0]));assertEquals("#0AABB8",ColorLab.code(extracted[1]));
  System.out.println("48 distinct palette renders and roundtrips, legacy + photo ok");
 }
 @Test public void profileAndUI()throws Exception{
  SystemClock.setCurrentTimeMillis(java.time.Instant.parse("2026-12-25T02:41:00Z").toEpochMilli());TimeZone.setDefault(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"));
  Intent charge=new Intent(Intent.ACTION_BATTERY_CHANGED).putExtra(BatteryManager.EXTRA_LEVEL,87).putExtra(BatteryManager.EXTRA_SCALE,100).putExtra(BatteryManager.EXTRA_STATUS,BatteryManager.BATTERY_STATUS_DISCHARGING);
  RuntimeEnvironment.getApplication().sendStickyBroadcast(charge);
  try(ActivityController<MainActivity> ctr=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctr.get();
   for(int i=0;i<200&&a.pub==null;i++){Thread.sleep(40);Shadows.shadowOf(Looper.getMainLooper()).idle();}
   assertNotNull(a.pub);assertEquals(1431,a.pub.catalog.names.size());
   simulate(a.pub);a.show(0);page(a,"themes");
   a.saveGlobal(Palette.look(4,false));a.show(0);page(a,"palette");a.saveGlobal(GlassStyle.preset(9));a.show(0);a.startEditor(null);page(a,"style");a.startEditor(a.pub.installed.get(6));page(a,"edit");
   a.draft=GlassStyle.preset(1);a.edit();page(a,"changed");
   a.back();a.show(1);page(a,"apps-first");Thread.sleep(1250);page(a,"apps");
   a.show(2);page(a,"library");a.show(3);page(a,"widgets");vn.luuly.arcwidgets.WidgetSpec.demoInbox(a);page(a,"mail-demo");a.show(4);page(a,"apply");
   for(int i=0;i<12;i++){
    GlassStyle s=GlassStyle.preset(i);assertEquals(s.encode(),GlassStyle.decode(s.encode()).encode());
    assertEquals(s.encode(),Custom.read(new Custom("luuly_momo",s).json()).own.encode());
   }
   a.saveOne(a.pub.installed.get(2),new Custom("luuly_zalo",GlassStyle.preset(5)));
   a.saveGlobal(GlassStyle.preset(2));assertEquals(5,a.edits.get(Publisher.component(a.pub.installed.get(2))).own.material);
   a.saveOne(a.pub.installed.get(2),Custom.auto());assertTrue(a.edits.isEmpty());
   a.show(0);page(a,"porcelain");measure(a.frame,960,2090);snap(a.frame,960,2090,"narrow");
  }
 }
}
