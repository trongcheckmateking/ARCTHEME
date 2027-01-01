package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.android.controller.ActivityController;
import android.content.*;
import android.content.pm.*;
import android.widget.Switch;
import android.os.Looper;
import java.io.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.*;
import java.util.zip.*;
import java.nio.file.*;
import com.android.apksig.ApkSigner;
import static android.content.pm.PackageInstaller.*;
import static vn.luuly.arcplus.StudioSpec.*;
import static vn.luuly.arcplus.GallerySpec.snap;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SeparateSpec {
 @Test public void namesAndVariants()throws Exception{
  Context c=RuntimeEnvironment.getApplication();
  byte[] table;
  try(ZipFile z=new ZipFile("build/template.apk")){table=z.getInputStream(z.getEntry("resources.arsc")).readAllBytes();}
  Set<String> ids=new HashSet<>(),labels=new HashSet<>();int count=0;
  for(int k=0;k<Themes.all.length;k++){
   GlassStyle first=GlassStyle.preset(Themes.first(k));
   PackTarget pack=PackTarget.of(first);
   assertTrue(ids.add(pack.pkg));assertTrue(labels.add(pack.label));assertNotEquals(PackInstaller.PACK,pack.pkg);
   assertEquals(k,PackTarget.fromPackage(pack.pkg).family);
   assertTrue(PackTarget.resources(table.clone(),pack.compiled(c)).length>1000);
   for(int i=0;i<Themes.size(k);i++){
    GlassStyle g=GlassStyle.preset(Themes.index(k,i));count++;
    assertEquals(pack.pkg,PackTarget.of(g).pkg);assertTrue(pack.filename(g).matches("Arc-[0-9]{2,3}-[a-z0-9]+-[a-z0-9]+\\.apk"));
   }
  }
  for(String pkg:new String[]{"invalid","vn.luuly.arcplus.theme00","vn.luuly.arcplus.theme177","vn.luuly.arcplus.theme01.bad","vn.luuly.arcplus.theme+1"})assertNull(PackTarget.fromPackage(pkg));
  assertEquals(176,ids.size());assertEquals(1048,count);
 }
 @Test public void browseBothCollections()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String saved=a.style.encode();
   for(int f:new int[]{Atlas.CLOISON,Atlas.POCKET}){
    boolean cn=f==Atlas.CLOISON;
    tap(a,cn?"Lọc Trung Hoa":"Lọc Thế giới");
    assertNull(find(a.body,cn?"Xem bộ Máy game":"Xem bộ Men Cảnh Thái"));
    tap(a,"Xem bộ "+Themes.all[f].name);snap(a,"arc45-"+(f+1));
    tap(a,"Tạo APK riêng");assertEquals("vn.luuly.arcplus.theme"+(f+1),a.actions.target().pkg);
    assertEquals(saved,a.style.encode());
    a.back();a.back();assertEquals(0,a.tab);
   }
  }
 }
 @Test public void previewAndReturn()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);
   String saved=a.style.encode();String key=Publisher.component(a.pub.installed.get(0));
   GlassStyle old=GlassStyle.preset(9).withSize(82).adjust(4,-5).adjust(12,-12);
   Custom original=new Custom("luuly_gmail",old);a.edits.put(key,original);
   tap(a,"Xem bộ Sen Việt");snap(a,"arc44-detail");
   tap(a,"Tạo APK riêng");assertEquals(4,a.tab);assertEquals(Atlas.LOTUS,a.actions.target().family);
   assertNotNull(find(a.frame,"Cài bộ này"));assertSame(original,a.actions.selection().get(key));
   snap(a,"arc44-pack");
   // Switch toggles before dispatching OnClickListener. Test the resulting state.
   ((Switch)find(a.frame,"Giữ kiểu riêng (1)")).performClick();
   assertFalse(((Switch)find(a.frame,"Giữ kiểu riêng (1)")).isChecked());
   Custom next=a.actions.selection().get(key);
   assertEquals(Atlas.LOTUS,Themes.family(next.own));assertEquals(original.source,next.source);
   assertEquals(old.x,next.own.x);assertEquals(old.size,next.own.size);assertSame(original,a.edits.get(key));
   assertEquals(saved,a.style.encode());assertTrue(a.actions.filename().startsWith("Arc-62-senviet-"));
   ((Switch)find(a.frame,"Chỉ app đã cài")).performClick();assertFalse(a.prefs.getBoolean("compact",true));
   a.saveAs();Intent export=Shadows.shadowOf(a).getNextStartedActivity();
   assertEquals(Intent.ACTION_CREATE_DOCUMENT,export.getAction());assertEquals(a.actions.filename(),export.getStringExtra(Intent.EXTRA_TITLE));
   ctl.recreate();a=ctl.get();
   for(int i=0;i<155&&a.pub==null;i++)idle();
   assertEquals(Atlas.LOTUS,a.actions.target().family);assertEquals(saved,a.style.encode());
   tap(a,"Cá nhân · Live");assertNotNull(find(a.frame,"Ghim nhóm"));assertEquals(PackInstaller.PACK,a.actions.target().pkg);
   assertEquals(saved,a.style.encode());
  }
 }
 @Test @Config(qualifiers="vi-rVN-w320dp-h640dp-xhdpi")
 public void compactScreenAndBack()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();waitFor(a);String old=a.style.encode();
   tap(a,"Xem bộ Thú nhồi bông");tap(a,"Tạo APK riêng");snap(a,"arc44-small");
   for(String name:new String[]{"Cài bộ này","Lưu APK","Chỉ app đã cài","Bộ riêng","Cá nhân · Live"}){
    android.view.View view=find(a.frame,name);assertNotNull(name,view);
    assertTrue(name,view.isEnabled()&&view.getWidth()>0&&view.getWidth()<=a.frame.getWidth());
   }
   a.back();assertEquals(4,a.mode);assertEquals(Atlas.BEAR,Themes.family(a.working()));
   assertEquals(old,a.style.encode());
  }
 }
 @Test public void installIdentityAndContents()throws Exception{
  Context c=RuntimeEnvironment.getApplication();Publisher pub=new Publisher(c);ArcSpec.simulate(pub);
  pub.installed.subList(10,pub.installed.size()).clear();
  KeyStore ks=KeyStore.getInstance("PKCS12");char[] pw="local_test".toCharArray();
  try(FileInputStream in=new FileInputStream("checks/test-only.p12")){ks.load(in,pw);}
  ApkSigner.SignerConfig signer=new ApkSigner.SignerConfig.Builder("TEST",(PrivateKey)ks.getKey("tests",pw),Collections.singletonList((X509Certificate)ks.getCertificate("tests"))).build();
  for(int family:new int[]{0,Atlas.LOTUS,Atlas.CLOISON,Atlas.POCKET,Atlas.SHIBA,Atlas.BOBA,Atlas.SHROOM,Atlas.BITCASTLE,Atlas.JELLYFISH,Atlas.BOT,Atlas.WINTER,Atlas.ASTRONAUT,Atlas.HEADSET,Atlas.TENT,Atlas.SUNFLOWER,Atlas.TORII,Atlas.RIBBON}){
   GlassStyle g=GlassStyle.preset(Themes.first(family));PackTarget pack=PackTarget.of(g);
   File apk=pub.publish(g,new HashMap<>(),s->{},signer,true,null,pack);
   assertTrue(pack.matches(c,apk));assertFalse(PackTarget.PERSONAL.matches(c,apk));
   assertFalse(PackTarget.of(GlassStyle.preset(Themes.first(Atlas.BEAR))).matches(c,apk));
   Files.copy(apk.toPath(),Paths.get("checks",pack.id+".apk"),StandardCopyOption.REPLACE_EXISTING);
   try(ZipFile z=new ZipFile(apk)){
    try(ZipFile base=new ZipFile("build/template.apk")){
     byte[] table=base.getInputStream(base.getEntry("resources.arsc")).readAllBytes();
     assertArrayEquals(PackTarget.resources(table,pack.compiled(c)),z.getInputStream(z.getEntry("resources.arsc")).readAllBytes());
    }
    assertTrue(z.getEntry("res/drawable-nodpi-v4/app_icon.png").getSize()>1000);
    assertNotNull(z.getEntry("assets/appfilter.xml"));
   }
   PackageInstaller installer=c.getPackageManager().getPackageInstaller();
   int id=installer.createSession(PackInstaller.parameters(apk.length(),pack));
   assertEquals(pack.pkg,installer.getSessionInfo(id).getAppPackageName());
   SharedPreferences state=PackInstaller.state(c);
   state.edit().putInt(PackInstaller.ACTIVE,id).putString(PackInstaller.TARGET,pack.pkg).apply();
   Intent i=new Intent(PackInstaller.ACTION+id).putExtra(EXTRA_STATUS,STATUS_SUCCESS).putExtra(EXTRA_SESSION_ID,id);
   PackInstaller receiver=new PackInstaller();
   receiver.onReceive(c,i.putExtra(EXTRA_PACKAGE_NAME,PackInstaller.PACK));assertEquals(id,state.getInt(PackInstaller.ACTIVE,-1));
   receiver.onReceive(c,i.putExtra(EXTRA_PACKAGE_NAME,pack.pkg));assertEquals(-1,state.getInt(PackInstaller.ACTIVE,-1));
   assertTrue(state.getString(PackInstaller.LAST,"").contains(pack.label));PackInstaller.abandon(c,id);
  }
 }
}
