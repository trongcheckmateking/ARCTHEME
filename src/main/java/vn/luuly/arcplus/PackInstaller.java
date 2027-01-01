package vn.luuly.arcplus;

import android.app.PendingIntent;
import android.content.*;
import android.content.pm.PackageInstaller;
import android.os.Build;
import java.io.*;
import java.lang.ref.WeakReference;

import static android.content.pm.PackageInstaller.*;

/** Only stages the icon pack built in our private cache. Never accepts an external file or URI. */
public final class PackInstaller extends BroadcastReceiver {
 static final String PACK=PackTarget.PERSONAL.pkg;
 static final String ACTION="vn.luuly.arcplus.CONFIRM_PACK.";
 static final String LAST="message", ACTIVE="session";
 static final String ASK="Chờ Android xác nhận cài đặt.", TARGET="target";
 static SharedPreferences state(Context c){return c.getSharedPreferences("art_install",0);}
 static boolean allowed(Context c){
  try{return c.getPackageManager().canRequestPackageInstalls();}
  catch(RuntimeException ex){return false;}
 }
 static Intent sources(Context c){
  return new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
    android.net.Uri.fromParts("package",c.getPackageName(),null));
 }
 static SessionParams parameters(long bytes){return parameters(bytes,PackTarget.PERSONAL);}
 static SessionParams parameters(long bytes,PackTarget target){
  SessionParams params=new SessionParams(SessionParams.MODE_FULL_INSTALL);
  params.setAppPackageName(target.pkg);
  params.setSize(bytes);
  if(Build.VERSION.SDK_INT>=31)params.setRequireUserAction(SessionParams.USER_ACTION_REQUIRED);
  return params;
 }
 static PendingIntent receipt(Context c,int id){
  // Android 15+ requires a mutable result target. It is explicit, private and unique per session.
  Intent callback=new Intent(c,PackInstaller.class).setAction(ACTION+id);
  int flags=PendingIntent.FLAG_UPDATE_CURRENT;
  if(Build.VERSION.SDK_INT>=31)flags|=PendingIntent.FLAG_MUTABLE;
  return PendingIntent.getBroadcast(c,id,callback,flags);
 }
 static int stage(Context c,File apk)throws IOException{
  return stage(c,apk,PackTarget.PERSONAL);
 }
 static int stage(Context c,File apk,PackTarget target)throws IOException{
  if(!target.matches(c,apk))throw new IOException("Gói chưa sẵn sàng.");
  PackageInstaller pi=c.getPackageManager().getPackageInstaller();
  int id=pi.createSession(parameters(apk.length(),target));
  boolean ok=false;
  try(Session s=pi.openSession(id)){
   try(OutputStream out=s.openWrite("base.apk",0,apk.length())){
    Publisher.save(apk,out);s.fsync(out);
   }
   ok=true;
   return id;
  }finally{if(!ok)abandon(c,id);}
 }
 static void abandon(Context c,int id){
  if(id>=0)try{c.getPackageManager().getPackageInstaller().abandonSession(id);}catch(RuntimeException ignored){}
 }
 static void commit(Context c,int id)throws IOException{commit(c,id,PackTarget.PERSONAL);}
 static void commit(Context c,int id,PackTarget target)throws IOException{
  SharedPreferences prefs=state(c);
  try(Session s=c.getPackageManager().getPackageInstaller().openSession(id)){
   prefs.edit().putInt(ACTIVE,id).putString(TARGET,target.pkg).putString(LAST,ASK).apply();
   s.commit(receipt(c,id).getIntentSender());
  }catch(IOException|RuntimeException ex){
   if(id==prefs.getInt(ACTIVE,-1))prefs.edit().remove(ACTIVE).remove(LAST).apply();
   abandon(c,id);throw ex;
  }
 }
 static String message(int code){return message(code,PackTarget.PERSONAL);}
 static String message(int code,PackTarget pack){
  switch(code){
   case STATUS_PENDING_USER_ACTION:return ASK;
   case STATUS_SUCCESS:return "Đã cài "+pack.label+". Vào Biểu tượng → Art+ rồi chọn bộ này.";
   case STATUS_FAILURE_ABORTED:return "Đã dừng cài đặt. Các chỉnh sửa trong Arc vẫn được giữ.";
   case STATUS_FAILURE_STORAGE:return "Thiếu dung lượng để cài. Hãy giải phóng bộ nhớ rồi thử lại.";
   case STATUS_FAILURE_CONFLICT:return "Bộ icon xung đột với bản đang có. Giữ dữ liệu Arc và kiểm tra bản đã cài.";
   case STATUS_FAILURE_BLOCKED:return "Hệ thống đã chặn cài đặt. Có thể dùng Live Icon.";
   case STATUS_FAILURE_INCOMPATIBLE:return "Máy báo bộ icon chưa tương thích.";
   default:return "Chưa cài được bộ icon. Thử lưu APK hoặc dùng Live Icon.";
  }
 }
 // Only the resumed activity may show the OS confirmation. No background activity launch.
 static WeakReference<ApplyScreen> foreground=new WeakReference<>(null);
 static Intent confirmation;
 static int pendingId=-1;
 static boolean pending(Context c){
  return confirmation!=null&&pendingId>=0&&pendingId==state(c).getInt(ACTIVE,-1);
 }
 static void clearPrompt(){confirmation=null;pendingId=-1;}
 @Override public void onReceive(Context c,Intent intent){
  SharedPreferences prefs=state(c);int id=prefs.getInt(ACTIVE,-1);
  if(!intent.hasExtra(EXTRA_STATUS)||id<0||!(ACTION+id).equals(intent.getAction())||intent.getIntExtra(EXTRA_SESSION_ID,id)!=id)return;
  String target=intent.getStringExtra(EXTRA_PACKAGE_NAME);
  PackTarget pack=PackTarget.fromPackage(prefs.getString(TARGET,PACK));
  if(pack==null||(target!=null&&!pack.pkg.equals(target)))return;
  int code=intent.getIntExtra(EXTRA_STATUS,STATUS_FAILURE);
  clearPrompt();
  if(code==STATUS_PENDING_USER_ACTION){
   confirmation=Build.VERSION.SDK_INT>=33?intent.getParcelableExtra(Intent.EXTRA_INTENT,Intent.class):
    intent.getParcelableExtra(Intent.EXTRA_INTENT);
   if(confirmation!=null)pendingId=id;
   else code=STATUS_FAILURE;
  }
  SharedPreferences.Editor edit=prefs.edit().putString(LAST,message(code,pack));
  if(code!=STATUS_PENDING_USER_ACTION)edit.remove(ACTIVE);
  edit.apply();
  ApplyScreen screen=foreground.get();
  if(screen!=null)screen.onInstallState(id,code);
 }
}
