package vn.luuly.arcplus;

import android.content.*;
import android.content.pm.*;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Scoped to mutable, launcher-pinned shortcuts that Arc owns and can still resolve. */
final class LiveIcons {
 static final int CHUNK=5;
 static final String AUTO="auto_live", CACHE="live_state";
 static String id(ResolveInfo r){
  // Keep the ID used by the single-pin action in Arc 3.2.
  return "arc_"+UUID.nameUUIDFromBytes(Publisher.component(r).getBytes(StandardCharsets.UTF_8));
 }
 interface Home {
  List<ShortcutInfo> pinned();
  boolean canPin();
  boolean request(ShortcutInfo shortcut);
  boolean update(List<ShortcutInfo> batch);
  int size();
 }
 static Home launcher(Context c){
  ShortcutManager sm=c.getSystemService(ShortcutManager.class);
  if(sm==null)throw new IllegalStateException();
  return new Home(){
   public List<ShortcutInfo> pinned(){return sm.getPinnedShortcuts();}
   public boolean canPin(){return sm.isRequestPinShortcutSupported();}
   public boolean request(ShortcutInfo shortcut){
    return sm.requestPinShortcut(shortcut,PinReceipt.sender(c,shortcut.getId()));
   }
   public boolean update(List<ShortcutInfo> batch){
    return !sm.isRateLimitingActive()&&sm.updateShortcuts(batch);
   }
   public int size(){return Math.min(sm.getIconMaxWidth(),sm.getIconMaxHeight());}
  };
 }
 static class Snapshot {
  final Set<String> owned=new HashSet<>(), editable=new HashSet<>(), widgets=new HashSet<>();
  boolean supported;
  final List<ResolveInfo> matches=new ArrayList<>();
  boolean has(ResolveInfo r){return editable.contains(id(r))||widgets.contains(id(r));}
 }
 static Snapshot scan(Publisher p,Home home){
  Snapshot s=new Snapshot();
  for(ShortcutInfo entry:home.pinned()){
   if(!p.c.getPackageName().equals(entry.getPackage())||!entry.getId().startsWith("arc_"))continue;
   s.owned.add(entry.getId());
   if(entry.isEnabled()&&!entry.isImmutable())s.editable.add(entry.getId());
  }
  for(ResolveInfo r:p.installed)if(s.has(r))s.matches.add(r);
  s.supported=home.canPin();return s;
 }
 static int edge(Home home){int n=home.size();return n>0?Math.min(160,n):144;}
 static ShortcutInfo render(Publisher p,ResolveInfo r,Custom local,GlassStyle style,int size)throws IOException{
  Bitmap original=p.icon(r,local,style);
  Bitmap scaled=Bitmap.createScaledBitmap(original,size,size,true);
  if(scaled!=original)original.recycle();
  Intent launch=Intent.makeMainActivity(new ComponentName(r.activityInfo.packageName,r.activityInfo.name))
    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
  return new ShortcutInfo.Builder(p.c,id(r)).setActivity(new ComponentName(p.c,MainActivity.class))
   .setShortLabel(p.label(r)).setIcon(Icon.createWithBitmap(scaled)).setIntent(launch).build();
 }
 static String stamp(Publisher p,ResolveInfo info,Custom custom,GlassStyle global,int size){
  GlassStyle look=custom!=null&&custom.own!=null?custom.own:global;
  return size+"|"+p.label(info)+"|"+p.source(info,custom)+"|"+look.encode();
 }
 static final class Result {
  int total,sent,skipped,failed;
  boolean limited,request;
  String message(){
   if(request)return "Đã gửi yêu cầu ghim. Xác nhận nếu launcher hỏi.";
   if(limited)return "Đã gửi "+sent+"/"+total+". Android đang giới hạn cập nhật. Thử lại sau.";
   if(failed>0)return "Đã gửi "+sent+" icon. Chưa cập nhật được "+failed+" icon.";
   if(total==0)return "Ghim một ứng dụng bằng Arc để bắt đầu.";
   if(sent==0)return "Các icon đã ghim đang dùng kiểu đã lưu.";
   return "Đã gửi "+sent+" icon đến màn hình chính.";
  }
 }
 static Result pin(Publisher p,Home home,ResolveInfo r,Custom local,GlassStyle style)throws IOException{
  Snapshot s=scan(p,home);Result result=new Result();result.total=1;
  String key=id(r);int size=edge(home);
  SharedPreferences saved=p.c.getSharedPreferences(CACHE,0);
  if(s.owned.contains(key)&&!s.has(r))throw new IOException("Lối tắt đã bị tắt hoặc bị khóa.");
  ShortcutInfo shortcut=render(p,r,local,style,size);
  if(s.has(r)){
   if(home.update(Collections.singletonList(shortcut))){
    result.sent=1;saved.edit().putString(key,stamp(p,r,local,style,size)).apply();
   }else result.limited=true;
  }else{
   if(!s.supported||!home.request(shortcut))throw new IOException("Không ghim được. Hãy thử Widget 1×1.");
   // Delivery is asynchronous. A declined request never becomes a remembered pin.
   saved.edit().remove(key).apply();result.request=true;
  }
  return result;
 }
 static Result sync(Publisher p,Home home,Map<String,Custom> overrides,GlassStyle style,boolean force){
  Snapshot s=scan(p,home);Result result=new Result();result.total=s.matches.size();
  if(result.total==0)return result;
  SharedPreferences saved=p.c.getSharedPreferences(CACHE,0);
  int size=edge(home);List<ShortcutInfo> batch=new ArrayList<>(CHUNK);
  Map<String,String> changes=new HashMap<>();
  for(ResolveInfo r:s.matches){
   String key=id(r);Custom local=overrides.get(Publisher.component(r));
   String value=stamp(p,r,local,style,size);
   if(!force&&value.equals(saved.getString(key,null))){result.skipped++;continue;}
   try{
    batch.add(render(p,r,local,style,size));changes.put(key,value);
   }catch(Exception e){result.failed++;continue;}
   if(batch.size()>=CHUNK){
    if(!send(home,batch,result,saved,changes))return result;
    batch=new ArrayList<>(CHUNK);changes.clear();
   }
  }
  if(!batch.isEmpty())send(home,batch,result,saved,changes);
  return result;
 }
 private static boolean send(Home home,List<ShortcutInfo> batch,Result r,SharedPreferences saved,Map<String,String> changes){
  try{
   if(!home.update(batch)){r.limited=true;return false;}
   r.sent+=batch.size();SharedPreferences.Editor edit=saved.edit();
   for(Map.Entry<String,String> item:changes.entrySet())edit.putString(item.getKey(),item.getValue());
   edit.apply();
  }catch(RuntimeException denied){r.failed+=batch.size();}
  return true;
 }
}
