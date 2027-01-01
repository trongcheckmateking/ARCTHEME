package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.content.*;
import android.content.pm.*;
import android.database.*;
import android.os.*;
import android.provider.DocumentsContract.Document;
import android.provider.DocumentsProvider;
import java.io.*;
import java.util.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
public class FolderProviderSpec {
 public static class Storage extends DocumentsProvider {
  final PrivacySpec.Tree files=new PrivacySpec.Tree();
  @Override public boolean onCreate(){return true;}
  @Override public Cursor queryRoots(String[] projection){throw new AssertionError();}
  @Override public Cursor queryDocument(String doc,String[] fields){throw new AssertionError();}
  @Override public boolean isChildDocument(String root,String child){return child.startsWith(root+"/");}
  @Override public Cursor queryChildDocuments(String dir,String[] fields,String order){
   MatrixCursor cursor=new MatrixCursor(fields);
   for(Map.Entry<String,Long> entry:files.data.get(dir).entrySet()){
    MatrixCursor.RowBuilder row=cursor.newRow();
    row.add(Document.COLUMN_DOCUMENT_ID,dir+"/"+entry.getKey());
    row.add(Document.COLUMN_DISPLAY_NAME,entry.getKey());
    row.add(Document.COLUMN_MIME_TYPE,entry.getValue()==ArcFolders.DIR?Document.MIME_TYPE_DIR:"image/png");
    row.add(Document.COLUMN_SIZE,entry.getValue());
   }
   return cursor;
  }
  @Override public ParcelFileDescriptor openDocument(String id,String mode,CancellationSignal cancel){
   throw new AssertionError("Reading image bodies is unnecessary");
  }
  @Override public String createDocument(String parent,String type,String name){
   assertEquals(".nomedia",name);assertEquals("application/octet-stream",type);
   files.mark(parent);return parent+"/"+name;
  }
 }
 @Test public void treeApiNeverOpensAnImage()throws Exception{
  ProviderInfo info=new ProviderInfo();
  info.exported=info.grantUriPermissions=true;
  info.authority=ArcFolders.PROVIDER;
  info.readPermission=info.writePermission="android.permission.MANAGE_DOCUMENTS";
  Storage provider=Robolectric.buildContentProvider(Storage.class).create(info).get();
  Context c=RuntimeEnvironment.getApplication();
  android.net.Uri tree=PrivacySpec.tree(PrivacySpec.DRAW);
  ArcFolders scan=new ArcFolders(c,new ArcFolders.Local(c,tree),tree);
  ArcFolders.Plan p=scan.scan();assertEquals(1449,p.count());
  assertTrue(provider.files.writes.isEmpty());assertEquals(1,scan.apply(p));
  assertEquals(Collections.singletonList(PrivacySpec.DRAW),provider.files.writes);
  assertEquals(0,scan.scan().count());
 }
}
