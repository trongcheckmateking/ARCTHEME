package vn.luuly.arcplus;
import android.content.Context;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** A stable Art+ identity per material family. The Personal slot predates Arc 4.4. */
final class PackTarget {
 static final PackTarget PERSONAL=new PackTarget(-1);
 final int family;
 final String id,pkg,label;
 private PackTarget(int index){
  if(index < -1 || index>=Themes.all.length)throw new IllegalArgumentException("Chủ đề không hợp lệ");
  family=index;
  id=index<0?"personal":String.format(Locale.ROOT,"theme%02d",index+1);
  pkg="vn.luuly.arcplus."+id;
  label=index<0?"Arc Studio · Cá nhân":"Arc · "+Themes.all[index].name;
 }
 static PackTarget of(GlassStyle style){return style==null?PERSONAL:new PackTarget(Themes.family(style));}
 static PackTarget fromPackage(String pkg){
  if(PERSONAL.pkg.equals(pkg))return PERSONAL;
  String prefix="vn.luuly.arcplus.theme";
  if(pkg==null||!pkg.startsWith(prefix)||pkg.length()<prefix.length()+2||pkg.length()>prefix.length()+3)return null;
  try{
   PackTarget p=new PackTarget(Integer.parseInt(pkg.substring(prefix.length()))-1);
   return pkg.equals(p.pkg)?p:null;
  }catch(IllegalArgumentException bad){return null;}
 }
 File file(Context c){
  // Keep at most one working APK for the themed flow, even after trying every family.
  return new File(c.getCacheDir(),"export/"+(family<0?"LuuLy-Arc-3-Ca-nhan.apk":"Arc-theme.apk"));
 }
 String filename(GlassStyle style){
  if(family<0)return "Arc-Studio-4-Ca-nhan.apk";
  return "Arc-"+id.substring(5)+"-"+Catalog.fold(Themes.all[family].name)+"-"+Catalog.fold(style.title())+".apk";
 }
 boolean installed(Context c){
  try{c.getPackageManager().getApplicationInfo(pkg,0);return true;}
  catch(android.content.pm.PackageManager.NameNotFoundException|RuntimeException missing){return false;}
 }
 Map<String,byte[]> compiled(Context c)throws IOException{
  Map<String,byte[]> data=new HashMap<>();
  if(family<0)return data;
  try(ZipInputStream in=new ZipInputStream(c.getAssets().open("packs/"+id+".zip"))){
   ZipEntry e;byte[] buf=new byte[8192];
   while((e=in.getNextEntry())!=null){
    ByteArrayOutputStream b=new ByteArrayOutputStream();int n;
    while((n=in.read(buf))!=-1)b.write(buf,0,n);
    data.put(e.getName(),b.toByteArray());
   }
  }
  if(!data.containsKey("AndroidManifest.xml")||!data.containsKey("resources.slice")||
     !Arrays.equals(data.get("theme.txt"),Themes.all[family].name.getBytes(java.nio.charset.StandardCharsets.UTF_8)))
   throw new IOException("Bộ icon không khớp chủ đề.");
  return data;
 }
 // Reuse the common table from the personal template, verifying the exact output of aapt2.
 static byte[] resources(byte[] base,Map<String,byte[]> compiled)throws IOException{
  if(compiled.isEmpty())return base;
  byte[] data=compiled.get("resources.slice");
  try(DataInputStream in=new DataInputStream(new ByteArrayInputStream(data))){
   int offset=in.readInt(),expected=in.readInt(),size=data.length-8;
   if(offset<0||size<1||size>256||offset>base.length-size)throw new IOException("Thiếu dữ liệu chủ đề.");
   in.readFully(base,offset,size);
   CRC32 check=new CRC32();check.update(base);
   if((int)check.getValue()!=expected)throw new IOException("Dữ liệu chủ đề không khớp.");
   return base;
  }
 }
 // Pin this cache entry to the exact aapt2-compiled manifest. This also detects stale restored drafts.
 boolean matches(Context context,File apk){
  if(!file(context).equals(apk)||!apk.isFile()||apk.length()<1000)return false;
  if(family<0)return true;
  try(ZipFile z=new ZipFile(apk)){
   byte[] expected=compiled(context).get("AndroidManifest.xml");
   ZipEntry e=z.getEntry("AndroidManifest.xml");if(e==null||e.getSize()!=expected.length)return false;
   try(DataInputStream in=new DataInputStream(z.getInputStream(e))){
    byte[] actual=new byte[expected.length];in.readFully(actual);return Arrays.equals(actual,expected);
   }
  }catch(IOException missing){return false;}
 }
}
