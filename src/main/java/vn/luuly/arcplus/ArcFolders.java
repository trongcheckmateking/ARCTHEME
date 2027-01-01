package vn.luuly.arcplus;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.provider.DocumentsContract.Document;
import android.provider.MediaStore;
import java.io.*;
import java.util.*;

/** A short-lived, user-selected local tree. No image reads, deletes or moves. */
final class ArcFolders {
 static final String PROVIDER="com.android.externalstorage.documents";
 static final String MARK=MediaStore.MEDIA_IGNORE_FILENAME;
 static final long DIR=-1,UNKNOWN=-2;
 interface Access {
  Map<String,Long> entries(String id)throws IOException;
  boolean mark(String id)throws IOException;
 }
 static final class Local implements Access {
  private final ContentResolver content;
  private final Uri tree;
  private final String root;
  Local(Context c,Uri tree)throws IOException{
   this.tree=tree;content=c.getContentResolver();root=id(tree);
  }
  private void check(String doc)throws IOException{
   if(!doc.equals(root)&&!doc.startsWith(root+"/"))throw new IOException("Outside the selected tree");
  }
  public Map<String,Long> entries(String doc)throws IOException{
   check(doc);
   String[] fields={Document.COLUMN_DOCUMENT_ID,Document.COLUMN_DISPLAY_NAME,Document.COLUMN_MIME_TYPE,Document.COLUMN_SIZE};
   Uri listing=DocumentsContract.buildChildDocumentsUriUsingTree(tree,doc);
   Map<String,Long> out=new HashMap<>();
   try(Cursor cursor=content.query(listing,fields,android.os.Bundle.EMPTY,null)){
    if(cursor==null||cursor.getExtras().getBoolean(DocumentsContract.EXTRA_LOADING,false))throw new IOException();
    while(cursor.moveToNext()){
     String name=cursor.getString(1);
     if(out.size()>3000||!valid(name)||!(doc+"/"+name).equals(cursor.getString(0))||out.containsKey(name))throw new IOException();
     boolean dir=Document.MIME_TYPE_DIR.equals(cursor.getString(2));
     out.put(name,dir?DIR:cursor.isNull(3)||cursor.getLong(3)<0?UNKNOWN:cursor.getLong(3));
    }
    if(cursor.getExtras().getBoolean(DocumentsContract.EXTRA_LOADING,false))throw new IOException();
   }
   return out;
  }
  public boolean mark(String doc)throws IOException{
   check(doc);
   Uri folder=DocumentsContract.buildDocumentUriUsingTree(tree,doc);
   Uri created=DocumentsContract.createDocument(content,folder,"application/octet-stream",MARK);
   return created!=null&&(doc+"/"+MARK).equals(DocumentsContract.getDocumentId(created));
  }
 }
 static String id(Uri tree)throws IOException{
  if(tree==null||!"content".equals(tree.getScheme())||!PROVIDER.equals(tree.getAuthority())
     ||!DocumentsContract.isTreeUri(tree)||tree.getPathSegments().size()!=2)throw new IOException();
  String id=DocumentsContract.getTreeDocumentId(tree);
  if(!id.matches("(primary|[a-fA-F0-9-]+):[^:]+"))throw new IOException();
  String[] pieces=id.substring(id.indexOf(':')+1).split("/",-1);
  for(String name:pieces)if(!valid(name))throw new IOException();
  return id;
 }
 private static boolean valid(String s){
  if(s==null||s.isEmpty()||s.equals(".")||s.equals("..")||s.contains("/")||s.contains("\\"))return false;
  for(int j=0;j<s.length();j++)if(Character.isISOControl(s.charAt(j))||Character.getType(s.charAt(j))==Character.FORMAT)return false;
  return true;
 }
 private static String last(String path){return path.substring(Math.max(path.lastIndexOf('/'),path.indexOf(':'))+1);}
 static final class Plan {
  final Map<String,Integer> folders=new LinkedHashMap<>();
  int count(){int n=0;for(int size:folders.values())n+=size;return n;}
  String description(){
   StringBuilder s=new StringBuilder();
   for(Map.Entry<String,Integer> entry:folders.entrySet()){
    String id=entry.getKey();
    s.append("\n• ").append(id.substring(id.indexOf(':')+1)).append(" (").append(entry.getValue()).append(")");
   }
   return s.toString();
  }
 }
 private final Set<String> sizes=new HashSet<>();
 private final Access access;
 private final String root;
 ArcFolders(Context context,Access access,Uri tree)throws IOException{
  this.access=access;this.root=id(tree);
  try(BufferedReader reader=new BufferedReader(new InputStreamReader(context.getAssets().open("arc-sizes.tsv"),"UTF-8"))){
   String line;while((line=reader.readLine())!=null)sizes.add(line);
  }
 }
 private boolean match(String name,long size){return size>0&&sizes.contains(name+"\t"+size);}
 static final Set<String> BRANCH=new HashSet<>(Arrays.asList("app","template","assets","res"));
 static final Set<String> ART=new HashSet<>(Arrays.asList("marks","plates","icons"));
 static final Set<String> DRAWABLE=new HashSet<>(Arrays.asList("drawable-nodpi","drawable-nodpi-v4"));
 static final Set<String> EXTRAS=new HashSet<>(Arrays.asList("SimpleIcons.txt","Lucide.txt","aliases.tsv","appfilter.xml","drawable.xml","list.tsv","template.apk","arc-sizes.tsv"));
 Plan scan()throws IOException{
  Plan p=new Plan();
  String name=last(root);
  if(BRANCH.contains(name)||ART.contains(name)||DRAWABLE.contains(name)){
   inspect(root,p);
  }else if(name.toLowerCase(Locale.ROOT).matches("(luu[ _-]?ly[ _-]?arc|arc[ _-]?studio)[ ._()a-z0-9-]*")){
   Map<String,Long> contents=access.entries(root);
   for(String k:new String[]{"app","template","res","assets"})
    if(Long.valueOf(DIR).equals(contents.get(k)))inspect(root+"/"+k,p);
  }
  return p;
 }
 private void inspect(String path,Plan plan)throws IOException{
  String name=last(path);
  Map<String,Long> list=access.entries(path);
  if(list.containsKey(MARK))return;
  if("assets".equals(name)){
   Plan child=new Plan();
   boolean dedicated=list.containsKey("plate.png")&&Long.valueOf(DIR).equals(list.get("marks"));
   for(Map.Entry<String,Long> item:list.entrySet()){
    String file=item.getKey();long size=item.getValue();
    if(size==DIR&&ART.contains(file)){
     String sub=path+"/"+file;inspect(sub,child);
     if(!child.folders.containsKey(sub))dedicated=false;
    }else if(size<0||!("plate.png".equals(file)?match(file,size):EXTRAS.contains(file)))dedicated=false;
   }
   if(dedicated&&child.count()>0)plan.folders.put(path,child.count()+1);
   else plan.folders.putAll(child.folders);
   return;
  }
  if(BRANCH.contains(name)){
   String[] next="res".equals(name)?new String[]{"drawable-nodpi","drawable-nodpi-v4"}:
                 "template".equals(name)?new String[]{"res"}:new String[]{"res","assets"};
   for(String child:next)if(Long.valueOf(DIR).equals(list.get(child)))inspect(path+"/"+child,plan);
   return;
  }
  if(list.isEmpty())return;
  int marks=0;
  for(Map.Entry<String,Long> item:list.entrySet()){
   String f=item.getKey();
   if(!match(f,item.getValue()))return;
   if("marks".equals(name)&&!f.endsWith(".webp"))return;
   if(DRAWABLE.contains(name)&&!f.endsWith(".png"))return;
   if(f.startsWith("luuly_"))marks++;
  }
  boolean full=marks>=5&&(DRAWABLE.contains(name)||"marks".equals(name));
  boolean plates=path.endsWith("/assets/plates")&&list.size()==9;
  if(plates)for(int n=0;n<9;n++)plates&=list.containsKey(n+".png");
  boolean icons=path.endsWith("/assets/icons")&&list.size()==1&&list.containsKey("arc_base.png");
  if(full||plates||icons)plan.folders.put(path,list.size());
 }
 // Require the same confirmed set after the system picker and before creating any marker.
 int apply(Plan confirmed)throws IOException{
  if(confirmed.folders.isEmpty()||!confirmed.folders.equals(scan().folders))return 0;
  int marked=0;
  for(String path:confirmed.folders.keySet()){
   try{if(access.mark(path))marked++;}
   catch(IOException|RuntimeException denied){/* Report partial success. Never remove files. */}
  }
  return marked;
 }
}
