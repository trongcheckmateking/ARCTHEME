package vn.luuly.arcplus;
import android.content.*;
import android.content.pm.*;
import android.graphics.Bitmap;
import android.security.keystore.*;
import com.android.apksig.ApkSigner;
import java.io.*;
import java.security.*;
import java.security.cert.X509Certificate;
import java.util.*;
import java.util.zip.*;
import javax.security.auth.x500.X500Principal;

final class Publisher {
 interface Progress{void show(String s);}
 final Context c;final Catalog catalog;final Art art;final List<ResolveInfo> installed;
 final Map<String,String> searchTerms=new HashMap<>();
 final Map<String,String> auto=new HashMap<>(),labels=new HashMap<>();
 String label(ResolveInfo app){return labels.get(component(app));}
 String source(ResolveInfo app,Custom user){
   if(user!=null&&(catalog.names.contains(user.source)||user.isPhoto()))return user.source;
   return auto.get(component(app));
 }
 Bitmap icon(ResolveInfo app,Custom user,GlassStyle global)throws IOException{
   String n=source(app,user);GlassStyle active=user!=null&&user.own!=null?user.own:global;
   return n==null?art.fallback(app,active):art.render(n,active);
 }
 Publisher(Context context)throws Exception{this(context,null);}
 Publisher(Context context,Catalog library)throws Exception{
  c=context;art=new Art(c);
  if(library==null){
   catalog=new Catalog(c.getAssets().open("list.tsv"),c.getAssets().open("appfilter.xml"));
   catalog.loadAliases(c.getAssets().open("aliases.tsv"));
  }else catalog=library;
  installed=new ArrayList<>(c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
  HashSet<String> unique=new HashSet<>();
  installed.removeIf(r->r.activityInfo==null||PackTarget.fromPackage(r.activityInfo.packageName)!=null||!unique.add(component(r)));
  for(ResolveInfo app:installed){
    String key=component(app),label=String.valueOf(app.loadLabel(c.getPackageManager()));
    String picked=catalog.match(key,label);
    if(Catalog.dialRole(picked)&&app.activityInfo.targetActivity!=null){
      // Alias names can be opaque. A known target helps only when the launcher
      // has no more specific identity or localized name.
      String target=app.activityInfo.packageName+"/"+app.activityInfo.targetActivity;
      if(!catalog.components.containsKey(key)&&picked.equals(catalog.packages.get(app.activityInfo.packageName))&&
         (label.isEmpty()||label.equals(app.activityInfo.packageName)))picked=catalog.match(target,label);
    }
    labels.put(key,label);searchTerms.put(key,Catalog.fold(label+key));auto.put(key,picked);
  }
  installed.sort(Comparator.comparing(this::label,String.CASE_INSENSITIVE_ORDER));
 }
 static String component(ResolveInfo r){return r.activityInfo.packageName+"/"+r.activityInfo.name;}
 int known(){int n=0;for(ResolveInfo app:installed)if(auto.get(component(app))!=null)n++;return n;}
 private ApkSigner.SignerConfig identity()throws Exception{
  String alias="arcstudio_personal_v1";KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
  if(!ks.containsAlias(alias)){
   KeyPairGenerator g=KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA,"AndroidKeyStore");
   g.initialize(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY)
    .setKeySize(2048).setCertificateSubject(new X500Principal("CN=Luu Ly Arc Studio Personal"))
    .setDigests(KeyProperties.DIGEST_SHA256,KeyProperties.DIGEST_SHA512).setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1,KeyProperties.SIGNATURE_PADDING_RSA_PSS).build());g.generateKeyPair();
  }
  return new ApkSigner.SignerConfig.Builder("ARCPERSONAL",(PrivateKey)ks.getKey(alias,null),Collections.singletonList((X509Certificate)ks.getCertificate(alias))).build();
 }
 private static void copy(InputStream in,OutputStream out)throws IOException{byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}
 private static void entry(ZipOutputStream out,String name,byte[] data,boolean stored)throws IOException{
  ZipEntry e=new ZipEntry(name);e.setTime(315619200000L);if(stored){CRC32 crc=new CRC32();crc.update(data);e.setMethod(ZipEntry.STORED);e.setSize(data.length);e.setCompressedSize(data.length);e.setCrc(crc.getValue());}
  out.putNextEntry(e);out.write(data);out.closeEntry();
 }
 private static byte[] read(InputStream in)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();copy(in,b);return b.toByteArray();}
 File export(GlassStyle style,Map<String,Custom> overrides,Progress progress,Set<String> scope)throws Exception{
   return export(style,overrides,progress,scope,PackTarget.PERSONAL,c.getSharedPreferences("local",0).getBoolean("compact",true));
 }
 File export(GlassStyle style,Map<String,Custom> overrides,Progress progress,Set<String> scope,PackTarget target,boolean compact)throws Exception{
  return publish(style,overrides,progress,identity(),compact,scope,target);
 }
 File publish(GlassStyle style,Map<String,Custom> overrides,Progress progress,ApkSigner.SignerConfig signer,boolean compact)throws Exception{
  return publish(style,overrides,progress,signer,compact,null);
 }
 File publish(GlassStyle style,Map<String,Custom> overrides,Progress progress,ApkSigner.SignerConfig signer,boolean compact,Set<String> scope)throws Exception{
  return publish(style,overrides,progress,signer,compact,scope,PackTarget.PERSONAL);
 }
 File publish(GlassStyle style,Map<String,Custom> overrides,Progress progress,ApkSigner.SignerConfig signer,boolean compact,Set<String> scope,PackTarget target)throws Exception{
  if(target.family>=0&&(Themes.family(style)!=target.family||scope!=null))throw new IOException("Chọn lại bộ icon.");
  // Scope null keeps the original full pack. A selection never injects a fallback background.
  if(scope!=null&&(scope.isEmpty()||!labels.keySet().containsAll(scope)))
   throw new IOException("Ứng dụng đã thay đổi. Hãy chọn lại nhóm.");
  LinkedHashMap<String,String> mapping=scope==null?new LinkedHashMap<>(catalog.components):new LinkedHashMap<>();
  LinkedHashMap<String,ResolveInfo> unknown=new LinkedHashMap<>();
  HashMap<String,String> sources=new HashMap<>();
  HashMap<String,GlassStyle> individual=new HashMap<>();
  int i=0;
  Set<String> included=new LinkedHashSet<>();
  Map<String,String> aliasOverrides=new HashMap<>();
  // Separate roles even when only one activity is visible in the current profile.
  Map<String,String> byRole=new HashMap<>();
  Set<String> roleConflicts=new HashSet<>(),actual=new HashSet<>();
  Set<String> conflicts=new HashSet<>();
  if(!compact&&scope==null)included.addAll(catalog.names);
  for(ResolveInfo app:installed){
   if(scope!=null&&!scope.contains(component(app)))continue;
   String component=component(app),chosen=source(app,overrides.get(component));
   Custom custom=overrides.get(component);
   
   if(chosen==null||custom!=null&&(custom.own!=null||custom.isPhoto())){
    if(i>=512)throw new IOException("Hơn 512 ứng dụng cần mẫu riêng.");
    String slot=String.format(Locale.ROOT,"fallback_%03d",i++);
    unknown.put(slot,app);if(chosen!=null)sources.put(slot,chosen);
    individual.put(slot,custom!=null&&custom.own!=null?custom.own:style);
    chosen=slot;
   }
   if(catalog.names.contains(chosen))included.add(chosen);
   String pkg=app.activityInfo.packageName;
   String role=auto.get(component);
   if(Catalog.dialRole(role)){
    String group=pkg+"/"+role;
    String previousRole=byRole.put(group,chosen);
    if(previousRole!=null&&!previousRole.equals(chosen))roleConflicts.add(group);
   }
   actual.add(Catalog.normalize(component));
   String previous=aliasOverrides.put(pkg,chosen);
   if(previous!=null&&!previous.equals(chosen))conflicts.add(pkg);
   mapping.put(component,chosen);
   // Keep abbreviated and fully qualified launcher names consistent.
   if(app.activityInfo.name.startsWith(app.activityInfo.packageName+"."))mapping.put(app.activityInfo.packageName+"/"+app.activityInfo.name.substring(app.activityInfo.packageName.length()),chosen);
  }
  for(Map.Entry<String,String> pair:mapping.entrySet()){
   String pkg=pair.getKey().split("/")[0];
   if(actual.contains(Catalog.normalize(pair.getKey())))continue;
   if(Catalog.dialRole(pair.getValue())){
    String group=pkg+"/"+pair.getValue();
    if(!roleConflicts.contains(group)&&byRole.containsKey(group))pair.setValue(byRole.get(group));
    continue;
   }
   if(!conflicts.contains(pkg)&&aliasOverrides.containsKey(pkg)&&pair.getValue().equals(catalog.packages.get(pkg)))pair.setValue(aliasOverrides.get(pkg));
  }
  if(compact)mapping.entrySet().removeIf(row->!included.contains(row.getValue())&&!unknown.containsKey(row.getValue()));
  progress.show("Đang ghép "+(included.size()+unknown.size())+" biểu tượng…");
  ArrayList<PackXml.Tag> tags=new ArrayList<>();if(scope==null){tags.add(new PackXml.Tag("iconback","img1","arc_base"));tags.add(new PackXml.Tag("scale","factor","0.66"));}
  for(Map.Entry<String,String> e:mapping.entrySet())tags.add(new PackXml.Tag("item","component","ComponentInfo{"+e.getKey()+"}","drawable",e.getValue()));
  ArrayList<PackXml.Tag> draw=new ArrayList<>();draw.add(new PackXml.Tag("category","title","Thư viện Arc"));for(String name:included)draw.add(new PackXml.Tag("item","drawable",name));if(!unknown.isEmpty())draw.add(new PackXml.Tag("category","title","Biểu tượng riêng"));for(String name:unknown.keySet())draw.add(new PackXml.Tag("item","drawable",name));
  File dir=new File(c.getCacheDir(),"export");if(!dir.exists()&&!dir.mkdirs())throw new IOException("Không tạo thư mục bộ icon");
  File template=new File(dir,"template.apk"),unsigned=new File(dir,"unsigned.apk"),signed=target.file(c);
  Map<String,byte[]> compiled=target.compiled(c);
  try(InputStream in=c.getAssets().open("template.apk");OutputStream out=new FileOutputStream(template)){copy(in,out);}
  try(ZipFile source=new ZipFile(template);ZipOutputStream out=new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(unsigned)))){
   // First entry: local header 30 bytes + resources.arsc 14 bytes = aligned at 44.
   try(InputStream in=source.getInputStream(source.getEntry("resources.arsc"))){entry(out,"resources.arsc",PackTarget.resources(read(in),compiled),true);}
   int done=0;Enumeration<? extends ZipEntry> all=source.entries();
   while(all.hasMoreElements()){
    ZipEntry old=all.nextElement();String path=old.getName();if(old.isDirectory()||path.equals("resources.arsc")||path.startsWith("META-INF/"))continue;
    byte[] value=compiled.get(path);
    if(path.equals("res/xml/appfilter.xml"))value=PackXml.binary(tags);
    else if(path.equals("res/xml/drawable.xml"))value=PackXml.binary(draw);
    else if(path.startsWith("res/drawable")&&path.endsWith(".png")){
      String name=path.substring(path.lastIndexOf('/')+1,path.length()-4);
      if(name.equals("app_icon")&&target.family>=0){Bitmap bmp=art.render("luuly_themes",style);value=Art.png(bmp);bmp.recycle();}
      else if(included.contains(name)){Bitmap bmp=art.render(name,style);value=Art.png(bmp);bmp.recycle();if(++done%25==0)progress.show("Đóng gói "+done+"/"+included.size()+" mẫu");}
      else if(name.equals("arc_base")){Bitmap bmp=art.background(style);value=Art.png(bmp);bmp.recycle();}
      else if(unknown.containsKey(name)){Bitmap bmp=sources.containsKey(name)?art.render(sources.get(name),individual.get(name)):art.fallback(unknown.get(name),individual.get(name));value=Art.png(bmp);bmp.recycle();}
    }
    if(value==null){try(InputStream in=source.getInputStream(old)){value=read(in);}}
    entry(out,path,value,false);
   }
   entry(out,"assets/appfilter.xml",PackXml.text(tags),false);entry(out,"assets/drawable.xml",PackXml.text(draw),false);
  }
  progress.show("Đang ký "+target.label+"…");if(signed.exists()&&!signed.delete())throw new IOException("Không thể thay gói cũ.");
  new ApkSigner.Builder(Collections.singletonList(signer)).setInputApk(unsigned).setOutputApk(signed).setMinSdkVersion(29).setV1SigningEnabled(false).setV2SigningEnabled(true).setV3SigningEnabled(false).build().sign();
  if(!signed.isFile()||signed.length()<1000||!new com.android.apksig.ApkVerifier.Builder(signed).setMinCheckedPlatformVersion(29).build().verify().isVerified())throw new IOException("Ký thất bại");
  unsigned.delete();template.delete();return signed;
 }
 static void save(File f,OutputStream out)throws IOException{try(InputStream in=new FileInputStream(f)){copy(in,out);}}
}
