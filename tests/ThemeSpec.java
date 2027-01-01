package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.content.*;
import android.graphics.*;
import java.util.*;
import java.io.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ThemeSpec {
 final Context context=RuntimeEnvironment.getApplication();
 static String[] logos={"luuly_zalo","luuly_chatgpt","luuly_momo","luuly_youtube","luuly_gmail","luuly_phone","luuly_telegram","luuly_shopee"};
 @Test public void allRecipesAreDistinctAndEditable()throws Exception{
  Art art=new Art(context);Set<String> imageIds=new HashSet<>();
  for(int id=0;id<Themes.TOTAL;id++){
   GlassStyle g=GlassStyle.preset(id);assertEquals(id,g.material);
   assertEquals(g.encode(),GlassStyle.decode(g.encode()).encode());
   assertEquals(id,Custom.read(new Custom("luuly_zalo",g).json()).own.material);
   assertNotNull(g.title());assertNotNull(g.colors());
   Bitmap b=art.render("luuly_chatgpt",g);assertEquals(240,b.getWidth());
   int[] data=new int[240*240];b.getPixels(data,0,240,0,0,240,240);
   assertTrue("duplicate "+id,imageIds.add(""+Arrays.hashCode(data)));
   assertEquals("corner "+id,0,Color.alpha(data[0]));int opaque=0;
   for(int c:data)if(Color.alpha(c)>28)opaque++;
   assertTrue("empty "+id,opaque>2900);
   for(boolean light:new boolean[]{true,false}){
    GlassStyle c=Themes.palette(g,3,light);
    assertEquals(Themes.family(g),Themes.family(c));
    Bitmap next=art.render("luuly_chatgpt",c);assertFalse(next.sameAs(b));next.recycle();
   }
   Bitmap adjusted=art.render("luuly_chatgpt",g.adjust(12,37).withSize(74));
   assertFalse(adjusted.sameAs(b));b.recycle();adjusted.recycle();
  }
  assertEquals(1048,imageIds.size());
 }
 @Test public void stableCoversAfterRedraw(){
  for(int f=1;f<Themes.all.length;f++)for(boolean light:new boolean[]{false,true}){
   android.graphics.drawable.Drawable cover=Cover.of(GlassStyle.preset(Themes.first(f)),20,light);
   cover.setBounds(0,0,400,210);
   Bitmap one=Bitmap.createBitmap(400,210,Bitmap.Config.ARGB_8888);
   Bitmap two=Bitmap.createBitmap(400,210,Bitmap.Config.ARGB_8888);
   cover.draw(new Canvas(one));cover.draw(new Canvas(two));
   assertTrue(one.sameAs(two));assertEquals(255,Color.alpha(two.getPixel(200,100)));
   if(light)assertTrue(Color.luminance(two.getPixel(30,30))>.3);
   one.recycle();two.recycle();
  }
 }
 @Test public void solidTintsRetainDetailAndOpacity(){
  Bitmap logo=Bitmap.createBitmap(3,1,Bitmap.Config.ARGB_8888);
  logo.setPixel(0,0,Color.WHITE);logo.setPixel(1,0,Color.BLACK);
  for(int ink:new int[]{0xff173151,0xfff2c75a}){
   Bitmap b=Art.tone(logo,ink,true);
   assertEquals(0,Color.alpha(b.getPixel(2,0)));
   assertEquals(255,Color.alpha(b.getPixel(0,0)));
   assertEquals(255,Color.alpha(b.getPixel(1,0)));
   assertTrue(Color.luminance(b.getPixel(0,0))>Color.luminance(b.getPixel(1,0))+.1);
   b.recycle();
  }
  logo.recycle();
 }
 @Test public void deviceThemeCoverage()throws Exception{
  Publisher pub=new Publisher(context);ArcSpec.simulate(pub);
  int n=0;int[] pixels=new int[240*240];
  android.content.pm.ResolveInfo unknown=ArcSpec.entry("vn.example.no.icon","Mới",900);
  for(int f=0;f<Themes.all.length;f++){
   GlassStyle g=GlassStyle.preset(Themes.first(f));
   for(android.content.pm.ResolveInfo app:pub.installed){
    Bitmap b=pub.icon(app,null,g);
    assertEquals(240,b.getWidth());assertEquals(240,b.getHeight());
    b.getPixels(pixels,0,240,0,0,240,240);
    int filled=0;for(int c:pixels)if(Color.alpha(c)>35)filled++;
    assertTrue(app.activityInfo.packageName+" / "+g.title(),filled>200);
    b.recycle();n++;
   }
   Bitmap automatic=pub.icon(unknown,null,g);
   assertEquals(240,automatic.getWidth());assertFalse(automatic.sameAs(pub.art.background(g)));
   automatic.recycle();
  }
  System.out.println(n+" device icon renders plus "+Themes.all.length+" fallbacks");
  assertEquals(127*Themes.all.length,n);
 }
 @Test public void editsRespectScopeAndOldSavedStyles(){
  for(int i=0;i<Themes.TOTAL;i++){
   GlassStyle g=GlassStyle.preset(i),legacy=GlassStyle.preset(9).withSize(74).adjust(4,9).adjust(12,-14);
   String encoded=g.encode();assertEquals(g.material,GlassStyle.decode(encoded.substring(0,encoded.lastIndexOf(','))).material);
   GlassStyle merged=Batch.merge(legacy,g,Batch.DEFAULT);
   assertEquals(g.material,merged.material);assertEquals(9,merged.x);assertEquals(74,merged.size);assertEquals(-14,merged.rotation);
   assertEquals(9,Batch.merge(legacy,g,Batch.SHAPE|Batch.TINT).material);
  }
 }
}
