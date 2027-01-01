package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class StudioSpec {
 static final String PHOTO="photo_01234567890123456789012345678901";
 @Test public void allFieldCombinations()throws Exception{
  GlassStyle old=GlassStyle.preset(1).withSize(81).adjust(4,9).adjust(5,-8).adjust(12,23);
  GlassStyle newStyle=Palette.look(16,false).adjust(9,263).adjust(10,58).adjust(11,27).adjust(12,-24).adjust(13,13).center(0xff2299ff);
  assertEquals(newStyle.encode(),GlassStyle.decode(newStyle.encode()).encode());
  assertEquals(GlassStyle.preset(9).encode(),GlassStyle.decode("-854017,4,93,121,94,0,0,9,76,26,139,0,0,-1").withTint(0xfff2f7ff).encode());
  Batch b=new Batch(RuntimeEnvironment.getApplication());b.enter();b.keys.add("photo");b.keys.add("gmail");b.keys.add("absent");b.keys.add("weather");
  Map<String,Custom> previous=new HashMap<>();
  previous.put("photo",new Custom(PHOTO,old));previous.put("gmail",new Custom("luuly_zalo",old));previous.put("ignored",new Custom("luuly_phone",old));
  Set<String> available=new HashSet<>(Arrays.asList("photo","gmail","weather","ignored"));
  for(int fields=0;fields<=31;fields++){
   b.mask=fields;
   Map<String,Custom> results=b.changes(previous,GlassStyle.standard(),newStyle,available);
   assertEquals(PHOTO,results.get("photo").source);assertEquals("luuly_zalo",results.get("gmail").source);
   assertSame(results.get("ignored"),previous.get("ignored"));assertFalse(results.containsKey("absent"));
   GlassStyle out=results.get("gmail").own;
   assertEquals((fields&Batch.GLASS)==0?old.middle:newStyle.middle,out.middle);
   assertEquals((fields&Batch.GLASS)==0?old.direction:newStyle.direction,out.direction);
   assertEquals((fields&Batch.TINT)==0?old.tint:newStyle.tint,out.tint);
   assertEquals((fields&Batch.SHAPE)==0?old.curve:newStyle.curve,out.curve);
   assertEquals((fields&Batch.LIGHT)==0?old.rim:newStyle.rim,out.rim);
   assertEquals((fields&Batch.LAYOUT)==0?old.rotation:newStyle.rotation,out.rotation);
   assertEquals((fields&Batch.LAYOUT)==0?old.x:newStyle.x,out.x);
   assertEquals((fields&Batch.LAYOUT)==0?old.size:newStyle.size,out.size);
   assertEquals(out.encode(),Batch.read(Batch.serialize(results)).get("photo").own.encode());
  }
  b.save("Nhóm thử");b.clear();assertEquals(1,b.recall("Nhóm thử",available));assertEquals(3,b.keys.size());
  b.remove("Nhóm thử");assertTrue(b.names().isEmpty());
 }
 @Test public void history(){
  EditLog h=new EditLog();
  for(int i=0;i<80;i++)h.accept("",GlassStyle.preset(9).adjust(7,i),23);
  assertEquals(40,h.log.size());assertEquals(78,h.move(-1).style.depth);assertTrue(h.forward());
  assertEquals(79,h.move(1).style.depth);h.move(-1);h.accept("luuly_camera",GlassStyle.preset(2),17);
  assertFalse(h.forward());assertEquals(78,h.move(-1).style.depth);
 }
 @Test public void optics()throws Exception{
  Art art=new Art(RuntimeEnvironment.getApplication());GlassStyle g=GlassStyle.preset(9);
  Bitmap one=art.render("luuly_gmail",g);
  for(GlassStyle x:new GlassStyle[]{g.adjust(0,9),g.adjust(10,0),g.adjust(11,0),g.adjust(12,-17),g.center(0xff74dafe),g.adjust(13,210)}){
   Bitmap b=art.render("luuly_gmail",x);assertFalse(one.sameAs(b));assertEquals(0,Color.alpha(b.getPixel(0,0)));b.recycle();
  }
  Bitmap plate=Lens.plate(g);int density=plate.getDensity();plate.setDensity(160);
  try{assertTrue("Cached lens must remain at 240px on other densities",one.sameAs(art.render("luuly_gmail",g)));}
  finally{plate.setDensity(density);}
  assertEquals("dien thoai".replace(" ",""),Catalog.fold("Điện thoại"));
 }
 static View find(View v,String s){
  if(v instanceof TextView&&((TextView)v).getText().toString().equals(s))return v;
  if(s.contentEquals(v.getContentDescription()==null?"":v.getContentDescription()))return v;
  if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=find(((ViewGroup)v).getChildAt(i),s);if(f!=null)return f;}
  return null;
 }
 static View pick(View v,Class<?> type){
  if(type.isInstance(v))return v;
  if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){View f=pick(((ViewGroup)v).getChildAt(i),type);if(f!=null)return f;}
  return null;
 }
 static void tap(MainActivity a,String s){View v=find(a.frame,s);assertNotNull(s,v);assertTrue(s,v.performClick());}
 static void idle()throws Exception{Shadows.shadowOf(Looper.getMainLooper()).idleFor(250,TimeUnit.MILLISECONDS);Thread.sleep(75);}
 static void waitFor(MainActivity a)throws Exception{
  for(int i=0;i<155&&a.pub==null;i++)idle();
  assertNotNull(a.pub);ArcSpec.simulate(a.pub);a.show(0);
 }

 @Test public void groupedFlow()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);
   ResolveInfo item=a.pub.installed.get(6);String key=Publisher.component(item);
   GlassStyle original=GlassStyle.preset(9).withSize(82).adjust(4,-5).adjust(12,-12);
   a.saveOne(item,new Custom("luuly_chatgpt",original));
   tap(a,"Xem bộ Lưu Ly");tap(a,"Chỉnh nhóm");ArcSpec.settle(a);assertTrue(a.batch.selecting);
   GridView g=(GridView)pick(a.body,GridView.class);assertEquals(127,g.getCount());
   EditText input=(EditText)pick(a.body,EditText.class);input.setText("ChatGPT");idle();assertEquals(2,g.getCount());
   tap(a,"Tất cả");assertEquals(2,a.batch.keys.size());input.setText("");idle();
   for(int i:new int[]{7,9,16,18,20,14}){
    View v=g.getChildAt(i-g.getFirstVisiblePosition());if(v==null)v=g;
    assertTrue(g.performItemClick(v,i,i));
   }
   assertEquals(6,a.batch.keys.size());a.batch.save("Học tập");
   ArcSpec.page(a,"selected");tap(a,"Chỉnh 6 app");
   assertTrue(a.batch.editing);
   a.draft=Palette.look(4,false);a.edit();tap(a,"Màu");
   ArcSpec.page(a,"batch-colors");
   a.draft=a.draft.center(0xff175a82);a.edit();tap(a,"Hoàn tác");assertEquals(0,a.draft.middle);
   tap(a,"Làm lại");assertEquals(0xff175a82,a.draft.middle);
   tap(a,"Kính");ArcSpec.page(a,"batch-glass");
   tap(a,"Áp dụng cho 6 app");assertEquals(6,a.edits.size());
   assertEquals(82,a.edits.get(key).own.size);assertEquals(-5,a.edits.get(key).own.x);
   assertEquals(-12,a.edits.get(key).own.rotation);assertEquals("luuly_chatgpt",a.edits.get(key).source);
   assertEquals(0xff175a82,a.edits.get(key).own.middle);
   tap(a,"Hoàn tác nhóm");assertEquals(1,a.edits.size());assertEquals(original.encode(),a.edits.get(key).own.encode());
   assertEquals(0,a.batch.recall("Học tập",a.pub.labels.keySet()));assertEquals(6,a.batch.keys.size());
   a.startBatch();a.draft=Palette.look(17,false);a.saveBatch();
   a.startEditor(item);assertEquals(82,a.draft.size);a.draft=a.draft.withSize(105);a.edit();tap(a,"Lưu cho app này");
   assertEquals(105,a.edits.get(key).own.size);assertFalse(a.prefs.contains("before_group"));
   a.prefs.edit().putBoolean("still",true).apply();assertFalse(Motion.rich(a));
  }
 }
 @Config(qualifiers="vi-rVN-w320dp-h640dp-xhdpi")
 @Test public void narrowScreen()throws Exception{
  RuntimeEnvironment.setFontScale(1.25f);
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);a.show(0);
   for(int j=0;j<6;j++)idle();ArcSpec.snap(a.frame,640,1280,"small-home");
   tap(a,"Xem bộ Lưu Ly");idle();ArcSpec.snap(a.frame,640,1280,"small-luuly");
   for(String text:new String[]{"Chỉnh nhóm","Tùy chỉnh","Pha màu"}){
    TextView control=(TextView)find(a.body,text);
    assertNotNull(control);assertEquals(text,0,control.getLayout().getEllipsisCount(0));
   }
   tap(a,"Chỉnh nhóm");for(int j=0;j<7;j++)idle();ArcSpec.snap(a.frame,640,1280,"small-apps");
   TextView pin=(TextView)find(a.nav,"Ghim nhóm");assertEquals(0,pin.getLayout().getEllipsisCount(0));
   GridView grid=(GridView)pick(a.body,GridView.class);
   ImageView logo=(ImageView)pick(grid.getChildAt(0),ImageView.class);
   assertNotNull("First recycled tile",logo.getDrawable());
   assertNotNull(((android.graphics.drawable.BitmapDrawable)logo.getDrawable()).getBitmap());
   a.batch.keys.add(Publisher.component(a.pub.installed.get(1)));a.startBatch();tap(a,"Hình");
   for(int j=0;j<4;j++)idle();ArcSpec.snap(a.frame,640,1280,"small-editor");
   assertTrue(a.nav.getHeight()>0);assertTrue(a.nav.getBottom()<=1280);
  }finally{RuntimeEnvironment.setFontScale(1);}
 }
 @Config(qualifiers="vi-rVN-w895dp-h411dp-land-xhdpi")
 @Test public void landscape()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);a.startEditor(null);tap(a,"Màu");
   for(int j=0;j<6;j++)idle();ArcSpec.snap(a.frame,1790,822,"landscape");
   assertTrue(a.split());assertTrue(a.nav.getHeight()>0);assertTrue(a.nav.getBottom()<=822);
  }
 }
}
