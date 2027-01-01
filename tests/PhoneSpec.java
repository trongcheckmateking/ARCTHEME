package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import java.io.*;
import java.util.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PhoneSpec {
 @Test public void phoneResources()throws Exception {
  Context c=RuntimeEnvironment.getApplication();Art art=new Art(c);
  Bitmap stock=art.render(Catalog.PHONE,GlassStyle.standard());
  try(FileOutputStream fo=new FileOutputStream("checks/stock.png")){fo.write(Art.png(stock));}
  assertTrue(Color.green(stock.getPixel(120,61))>165);
  GlassStyle mono=GlassStyle.standard().withTint(0xffdcecff);
  Bitmap handset=art.render(Catalog.PHONE,mono), people=art.render(Catalog.CONTACTS,mono);
  Bitmap comparison=Bitmap.createBitmap(990,382,Bitmap.Config.ARGB_8888);
  Canvas preview=new Canvas(comparison);Paint p=new Paint(3);
  p.setShader(new LinearGradient(0,0,990,382,0xff54223b,0xff1a0711,Shader.TileMode.CLAMP));preview.drawRect(0,0,990,382,p);p.setShader(null);
  p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(29);p.setColor(0xfff8eeff);
  Bitmap[] icons={stock,handset,people};String[] labels={"Điện thoại · Gốc","Điện thoại · Kính","Danh bạ"};
  for(int i=0;i<3;i++){
    preview.drawBitmap(icons[i],45+330*i,36,null);preview.drawText(labels[i],165+330*i,323,p);
  }
  try(FileOutputStream fo=new FileOutputStream("checks/phone-preview.png")){fo.write(Art.png(comparison));}
  BitmapFactory.Options opts=new BitmapFactory.Options();opts.inScaled=false;
  Bitmap staticArt=BitmapFactory.decodeResource(c.getResources(),R.drawable.luuly_phone,opts);
  assertTrue(stock.sameAs(staticArt));assertFalse(handset.sameAs(people));
 }
 @Test public void phoneMatchers()throws Exception {
  Context c=RuntimeEnvironment.getApplication();Catalog k=new Catalog(c.getAssets().open("list.tsv"),c.getAssets().open("appfilter.xml"));k.loadAliases(c.getAssets().open("aliases.tsv"));
  for(String pkg:new String[]{"com.android.contacts","com.oplus.contacts","com.coloros.contacts","com.oppo.contacts","com.realme.contacts","com.android.dialer","com.oplus.dialer"}){
   assertEquals(Catalog.PHONE,k.resolve(pkg+"/com.android.contacts.DialtactsActivityAlias"));
   assertEquals(Catalog.PHONE,k.resolve(pkg+"/com.android.contacts.activities.PhoneFrontDoor"));
   assertEquals(Catalog.CONTACTS,k.resolve(pkg+"/com.android.contacts.activities.PeopleActivity"));
   for(String label:new String[]{"Điện thoại","Phone","电话","拨号","Gọi điện"})assertEquals(Catalog.PHONE,k.match(pkg+"/.MainActivity",label));
   for(String label:new String[]{"Danh bạ","Contacts","联系人","通讯录"})assertEquals(Catalog.CONTACTS,k.match(pkg+"/.MainActivity",label));
   assertEquals(Catalog.PHONE,k.match(pkg+"/.DialtactsActivityAlias","Danh bạ"));
   assertEquals(Catalog.CONTACTS,k.match(pkg+"/.PeopleActivityAlias","Điện thoại"));
  }
  assertEquals("luuly_momo",k.match("com.mservice.momotransfer/.MainActivity","Phone"));
 }
}
