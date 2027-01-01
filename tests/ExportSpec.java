package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import java.io.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.*;
import java.util.zip.*;
import java.nio.file.*;
import com.android.apksig.ApkSigner;
@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ExportSpec {
 @Test public void export()throws Exception{
  Context c=RuntimeEnvironment.getApplication();
  Publisher p=new Publisher(c);ArcSpec.simulate(p);
  Map<String,Custom> changes=new HashMap<>();
  ResolveInfo app=p.installed.get(6);String k=Publisher.component(app);
  GlassStyle personal=Palette.look(17,false).adjust(4,3);
  changes.put(k,new Custom("luuly_zalo",personal));
  ResolveInfo other=ArcSpec.entry("demo.unknown.pkg","New app",500);p.installed.add(other);
  // Two launcher entries in the same package and a separate OEM alias that
  // uses a contacts package with a generic main activity.
  String[][] entries={
    {"com.android.contacts","com.android.contacts.DialtactsActivityAlias","Điện thoại",Catalog.PHONE},
    {"com.android.contacts","com.android.contacts.activities.PeopleActivity","Danh bạ",Catalog.CONTACTS},
    {"com.oplus.contacts","com.oplus.contacts.MainActivity","电话",Catalog.PHONE},
    {"com.oplus.contacts","com.oplus.contacts.ContactTabBrowserActivity","联系人",Catalog.CONTACTS},
    {"com.coloros.contacts","com.coloros.contacts.CallLauncher","Điện thoại",Catalog.PHONE}
  };
  for(String[] row:entries){
    ResolveInfo add=ArcSpec.entry(row[0],row[2],501);add.activityInfo.name=row[1];
    String key=Publisher.component(add),pick=p.catalog.match(key,row[2]);assertEquals(row[3],pick);
    p.installed.add(add);p.auto.put(key,pick);p.labels.put(key,row[2]);
  }
  String logo="photo_01234567890123456789012345678901";
  try(FileOutputStream photo=new FileOutputStream(LocalMarks.file(c,logo))){
    photo.write(Art.png(p.art.read("marks/luuly_momo.webp")));
  }
  changes.put(Publisher.component(p.installed.get(3)),new Custom(logo,null));
  GlassStyle all=GlassStyle.preset(9);
  byte[] expected=Art.png(p.icon(app,changes.get(k),all));
  KeyStore ks=KeyStore.getInstance("PKCS12");
  char[] pw="local_test".toCharArray();try(FileInputStream in=new FileInputStream("checks/test-only.p12")){ks.load(in,pw);}
  ApkSigner.SignerConfig signer=new ApkSigner.SignerConfig.Builder("TEST",(PrivateKey)ks.getKey("tests",pw),Collections.singletonList((X509Certificate)ks.getCertificate("tests"))).build();
  File file=p.publish(all,changes,s->{if(s.contains("700/")||s.contains("1400/"))System.out.println(s);},signer,!Boolean.getBoolean("full"));
  assertEquals(new File(c.getCacheDir(),"export"),file.getParentFile());
  assertEquals(1,file.getParentFile().listFiles().length);
  try(ZipFile zip=new ZipFile(file)){
   assertNotNull(zip.getEntry("res/drawable-nodpi-v4/.nomedia"));
   assertNull(zip.getEntry(".nomedia"));
   Catalog catalog=new Catalog(c.getAssets().open("list.tsv"),zip.getInputStream(zip.getEntry("assets/appfilter.xml")));
   for(String[] row:entries)assertEquals(row[3],catalog.resolve(row[0]+"/"+row[1]));
   assertEquals(Catalog.CONTACTS,catalog.resolve("com.coloros.contacts/.PeopleActivityAlias"));
   assertEquals(Catalog.PHONE,catalog.resolve("com.android.contacts/.DialtactsActivityAlias"));
   assertEquals(Catalog.CONTACTS,catalog.resolve("com.android.contacts/.activities.PeopleActivity"));
   assertEquals(Catalog.PHONE,catalog.resolve("com.oplus.contacts/.MainActivity"));
   assertArrayEquals(Art.png(p.art.render(Catalog.PHONE,all)),zip.getInputStream(zip.getEntry("res/drawable-nodpi-v4/luuly_phone.png")).readAllBytes());
   assertArrayEquals(Art.png(p.art.render(Catalog.CONTACTS,all)),zip.getInputStream(zip.getEntry("res/drawable-nodpi-v4/luuly_contacts.png")).readAllBytes());
   assertEquals("luuly_nctflow",catalog.resolve("vn.nct.flow/.MainActivity"));
   String text=new String(zip.getInputStream(zip.getEntry("assets/appfilter.xml")).readAllBytes(),"UTF-8");
   assertTrue(text.contains("ComponentInfo{"+k+"}\" drawable=\"fallback_001\""));
   assertTrue(text.contains("ComponentInfo{"+Publisher.component(other)+"}\" drawable=\"fallback_002\""));
   assertTrue(text.contains("ComponentInfo{"+Publisher.component(p.installed.get(3))+"}\" drawable=\"fallback_000\""));
   byte[] actual=zip.getInputStream(zip.getEntry("res/drawable-nodpi-v4/fallback_001.png")).readAllBytes();
   assertArrayEquals(expected,actual);
   assertTrue(zip.getEntry("res/drawable-nodpi-v4/fallback_002.png").getSize()>2000);
  }
  Files.copy(file.toPath(),Paths.get("checks/local-only.apk"),StandardCopyOption.REPLACE_EXISTING);
  int id=PackInstaller.stage(c,file);
  PackageInstaller pi=c.getPackageManager().getPackageInstaller();
  assertEquals(PackInstaller.PACK,pi.getSessionInfo(id).getAppPackageName());
  PackInstaller.commit(c,id);
  Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
  // Robolectric commits with a payload-free receipt. A real success must have the status extra.
  assertEquals(PackInstaller.ASK,PackInstaller.state(c).getString(PackInstaller.LAST,""));
  PackInstaller.receipt(c,id).send(c,0,new Intent().putExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_SUCCESS)
   .putExtra(PackageInstaller.EXTRA_PACKAGE_NAME,PackInstaller.PACK).putExtra(PackageInstaller.EXTRA_SESSION_ID,id));
  Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
  assertEquals(PackInstaller.message(PackageInstaller.STATUS_SUCCESS),PackInstaller.state(c).getString(PackInstaller.LAST,""));
  Set<String> only=new LinkedHashSet<>(Arrays.asList(k,entries[0][0]+"/"+entries[0][1]));
  GlassStyle iron=GlassStyle.preset(Themes.first(Atlas.IRON));
  Map<String,Custom> fancy=new HashMap<>(changes);
  fancy.put(k,new Custom("luuly_chatgpt",GlassStyle.preset(Themes.index(Atlas.BEAR,2))));
  byte[] bear=Art.png(p.icon(app,fancy.get(k),iron));
  File scoped=p.publish(iron,fancy,s->{},signer,false,only);
  try(ZipFile zip=new ZipFile(scoped)){
   assertNotNull(zip.getEntry("res/drawable-nodpi-v4/.nomedia"));
   String xml=new String(zip.getInputStream(zip.getEntry("assets/appfilter.xml")).readAllBytes(),"UTF-8");
   assertTrue(xml.contains(k));assertTrue(xml.contains(entries[0][1]));
   assertFalse(xml.contains("PeopleActivity"));assertFalse(xml.contains("iconback"));assertFalse(xml.contains("<scale"));
   assertFalse(xml.contains(Publisher.component(p.installed.get(3))));
   assertArrayEquals(bear,zip.getInputStream(zip.getEntry("res/drawable-nodpi-v4/fallback_000.png")).readAllBytes());
   assertArrayEquals(Art.png(p.art.render(Catalog.PHONE,iron)),zip.getInputStream(zip.getEntry("res/drawable-nodpi-v4/luuly_phone.png")).readAllBytes());
  }
  Files.copy(scoped.toPath(),Paths.get("checks/selected-only.apk"),StandardCopyOption.REPLACE_EXISTING);
  try{p.publish(all,changes,s->{},signer,true,Collections.emptySet());fail();}catch(IOException expectedError){}
  System.out.println("Exported signed test pack; custom icon matches preview byte for byte");
 }
}
