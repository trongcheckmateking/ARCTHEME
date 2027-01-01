package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.*;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PrivacySpec {
 static final String ROOT="primary:Download/LuuLy-Arc-3.4-Source";
 static final String DRAW=ROOT+"/app/res/drawable-nodpi";
 static final String ASSETS=ROOT+"/app/assets";
 static final String MARKS=ASSETS+"/marks";
 Context context=RuntimeEnvironment.getApplication();
 static Uri tree(String id){return DocumentsContract.buildTreeDocumentUri(ArcFolders.PROVIDER,id);}
 static class Tree implements ArcFolders.Access {
  final Map<String,Map<String,Long>> data=new HashMap<>();
  final List<String> writes=new ArrayList<>(),read=new ArrayList<>();
  void include(String id,File folder){
   Map<String,Long> files=new HashMap<>();data.put(id,files);
   for(File f:folder.listFiles()){
    String name=f.getName();
    if(name.equals(".nomedia")||name.equals("arc-sizes.tsv")||name.equals("template.apk"))continue;
    files.put(name,f.isDirectory()?ArcFolders.DIR:f.length());
    if(f.isDirectory())include(id+"/"+name,f);
   }
  }
  Tree(){this(false);}
  Tree(boolean includeClips){
   data.put(ROOT,new HashMap<>());
   for(String dir:new String[]{"app","template"}){
    data.get(ROOT).put(dir,ArcFolders.DIR);include(ROOT+"/"+dir,new File(dir));
   }
   // Source 3.4 had PNG files only in drawable-nodpi. Keep its fixture stable.
   if(!includeClips)data.get(DRAW).keySet().removeIf(name->name.matches("pal_[0-3]_[0-4]_[0-2][.]webp"));
  }
  public Map<String,Long> entries(String id)throws IOException{
   read.add(id);if(!data.containsKey(id))throw new IOException(id);
   return data.get(id);
  }
  public boolean mark(String id){
   writes.add(id);assertNotNull(data.get(id));assertFalse(data.get(id).containsKey(".nomedia"));
   data.get(id).put(".nomedia",0L);return true;
  }
 }
 @Test public void mixedClipsRemainUntouched()throws Exception{
  Tree fs=new Tree(true);
  assertEquals(60,fs.data.get(DRAW).keySet().stream().filter(n->n.endsWith(".webp")).count());
  ArcFolders scan=new ArcFolders(context,fs,tree(DRAW));
  ArcFolders.Plan plan=scan.scan();
  assertEquals(0,plan.count());assertEquals(0,scan.apply(plan));assertTrue(fs.writes.isEmpty());
 }
 @Test public void sourceTreePreviewThenConsent()throws Exception{
  Tree fs=new Tree();ArcFolders scan=new ArcFolders(context,fs,tree(ROOT));
  ArcFolders.Plan plan=scan.scan();
  assertEquals(4836,plan.count());assertEquals(3,plan.folders.size());assertTrue(fs.writes.isEmpty());
  assertEquals(3,scan.apply(plan));
  assertEquals(new HashSet<>(Arrays.asList(DRAW,ASSETS,ROOT+"/template/res/drawable-nodpi")),new HashSet<>(fs.writes));
  assertEquals(0,scan.scan().count());assertEquals(0,scan.apply(plan));assertEquals(3,fs.writes.size());
  assertFalse(fs.read.contains(ROOT+"/app/res/layout"));
 }
 @Test public void mixedFolderNeverMarked()throws Exception{
  Tree fs=new Tree();ArcFolders scan=new ArcFolders(context,fs,tree(DRAW));ArcFolders.Plan old=scan.scan();
  assertEquals(1449,old.count());
  fs.data.get(DRAW).put("IMG_20261225_123455.jpg",52000L);
  assertEquals(0,scan.apply(old));assertEquals(0,scan.scan().count());
  fs.data.get(DRAW).remove("IMG_20261225_123455.jpg");
  fs.data.get(DRAW).put("luuly_zalo.png",1L);
  assertEquals(0,scan.scan().count());
  fs.data.get(MARKS).put("Camera",ArcFolders.DIR);ArcFolders.Plan safe=new ArcFolders(context,fs,tree(ROOT)).scan();
  assertFalse(safe.folders.containsKey(ASSETS));assertFalse(safe.folders.containsKey(MARKS));
  assertTrue(fs.writes.isEmpty());assertFalse(fs.read.contains(MARKS+"/Camera"));
 }
 @Test public void scopeAndProviderValidation()throws Exception{
  Tree fs=new Tree();
  for(String plain:new String[]{"primary:DCIM","primary:Pictures","primary:Download","primary:Pictures/My album"}){
   ArcFolders scan=new ArcFolders(context,fs,tree(plain));assertEquals(0,scan.scan().count());
  }
  for(Uri blocked:new Uri[]{tree("primary:"),tree("primary:Download/../marks"),tree("primary:Download//marks"),
     tree("primary:Download/a\u202e/marks"),Uri.parse("file:///sdcard/marks"),
     DocumentsContract.buildTreeDocumentUri("org.example.cloud",MARKS)}){
    try{new ArcFolders(context,fs,blocked);fail("Accepted "+blocked);}catch(IOException expected){}
  }
  assertTrue(fs.read.isEmpty());assertTrue(fs.writes.isEmpty());
 }
 @Test public void noImageCreatedByNormalEditingOrOldResult()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);
   a.startEditor(a.pub.installed.get(0));assertFalse(a.privacy.enabled());
   assertNull(StudioSpec.find(a.frame,"Lưu PNG"));assertNull(StudioSpec.find(a.frame,"Xuất 1 PNG"));
   assertNotNull(StudioSpec.find(a.frame,"Live Icon"));a.privacy.ask();
   a.draft=a.draft.stop(79);StudioSpec.tap(a,"Lưu cho app này");
   a.show(1);StudioSpec.tap(a,"Chọn");StudioSpec.tap(a,"Tất cả");assertEquals(127,a.batch.keys.size());
   a.startBatch();a.draft=Palette.look(3,true);a.saveBatch();assertEquals(127,a.edits.size());
   Uri u=Uri.parse("content://example/pictures/unrequested.png");
   ByteArrayOutputStream sink=new ByteArrayOutputStream();
   Shadows.shadowOf(a.getContentResolver()).registerOutputStream(u,sink);
   for(int code:new int[]{79,ImagePrivacy.PNG})a.onActivityResult(code,Activity.RESULT_OK,new Intent().setData(u));
   MainActivity.worker.submit(()->{}).get();StudioSpec.idle();
   assertEquals(0,sink.size());assertFalse(new File(a.getCacheDir(),"logo.png").exists());
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());
  }
 }
 static AlertDialog latest(){return ShadowAlertDialog.getLatestAlertDialog();}
 static View option(String name){
  View v=StudioSpec.find(latest().getWindow().getDecorView(),name);assertNotNull(name,v);return v;
 }
 @Test public void optionalExportOnlyOnce()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);
   StudioSpec.tap(a,"Hiển thị trong Arc");Switch toggle=(Switch)option("Cho xuất một PNG");
   assertFalse(toggle.isChecked());toggle.performClick();latest().getButton(-1).performClick();StudioSpec.idle();
   a.startEditor(a.pub.installed.get(0));StudioSpec.tap(a,"Xuất 1 PNG");
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());
   latest().getButton(-2).performClick();StudioSpec.idle();assertNull(Shadows.shadowOf(a).getNextStartedActivity());
   StudioSpec.tap(a,"Xuất 1 PNG");latest().getButton(-1).performClick();StudioSpec.idle();
   Intent ask=Shadows.shadowOf(a).getNextStartedActivity();
   assertEquals(Intent.ACTION_CREATE_DOCUMENT,ask.getAction());assertEquals("image/png",ask.getType());
   assertFalse(a.privacy.enabled());assertNull(StudioSpec.find(a.frame,"Xuất 1 PNG"));
   Uri uri=Uri.parse("content://example/single.png");
   ByteArrayOutputStream file=new ByteArrayOutputStream();AtomicInteger count=new AtomicInteger();
   Shadows.shadowOf(a.getContentResolver()).registerOutputStreamSupplier(uri,()->{count.incrementAndGet();return file;});
   for(int times=0;times<2;times++)a.onActivityResult(ImagePrivacy.PNG,Activity.RESULT_OK,new Intent().setData(uri));
   MainActivity.worker.submit(()->{}).get();StudioSpec.idle();
   assertEquals(1,count.get());assertTrue(file.size()>1000);Bitmap icon=BitmapFactory.decodeByteArray(file.toByteArray(),0,file.size());
   assertEquals(240,icon.getWidth());assertEquals(240,icon.getHeight());assertFalse(new File(a.getCacheDir(),"logo.png").exists());
  }
 }
 @Test public void pickerOnlyAfterRequestAndCancel()throws Exception{
  try(ActivityController<MainActivity> ctl=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=ctl.get();StudioSpec.waitFor(a);StudioSpec.tap(a,"Hiển thị trong Arc");
   View dialog=latest().getWindow().getDecorView();StudioSpec.idle();ArcSpec.snap(dialog,1137,1700,"privacy-settings");
   option("Ẩn icon đã giải nén").performClick();StudioSpec.idle();
   assertNull(Shadows.shadowOf(a).getNextStartedActivity());
   latest().getButton(-1).performClick();StudioSpec.idle();
   Intent ask=Shadows.shadowOf(a).getNextStartedActivity();
   assertEquals(Intent.ACTION_OPEN_DOCUMENT_TREE,ask.getAction());
   assertEquals(0,ask.getFlags()&Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
   a.onActivityResult(ImagePrivacy.TREE,Activity.RESULT_CANCELED,null);
   assertTrue(a.getContentResolver().getPersistedUriPermissions().isEmpty());
  }
 }
}
