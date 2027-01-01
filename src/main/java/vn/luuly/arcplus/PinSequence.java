package vn.luuly.arcplus;
import android.content.pm.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static vn.luuly.arcplus.Panel.*;

/** Never fire a second pin request while a previous one is awaiting a user choice. */
final class PinSequence {
 private final MainActivity a;
 private final List<String> items;
 private final Runnable exit;
 private final Handler ui=new Handler(Looper.getMainLooper());
 private int i,done,skipped;
 private boolean awaiting,loading,stopped,checking;
 private String message="";
 PinSequence(MainActivity a,List<String> keys,Runnable exit){
  this.a=a;items=new ArrayList<>(new LinkedHashSet<>(keys));this.exit=exit;
 }
 private boolean active(){return !stopped&&!a.isDestroyed()&&!a.isFinishing()&&a.mode==3;}
 private boolean front(){return active()&&PackInstaller.foreground.get()==a.actions;}
 void stop(){stopped=true;ui.removeCallbacksAndMessages(null);}
 void begin(){
  if(!active()||!front()||loading||awaiting)return;
  if(i>=items.size()){display();return;}
  int index=i;ResolveInfo r=a.byKey(items.get(i));
  if(r==null){advance(false);return;}
  loading=true;message="Đang chuẩn bị icon…";display();
  Publisher p=a.pub;GlassStyle style=a.style;Custom custom=a.edits.get(items.get(i));
  MainActivity.worker.execute(()->{
   try{
    if(!front())throw new IllegalStateException();
    LiveIcons.Home home=LiveIcons.launcher(p.c);
    LiveGroup.Layout single=new LiveGroup.Layout(Collections.singletonList(Publisher.component(r)),true);
    if(LiveGroup.eligible(p,home,single,-1).apps.isEmpty()){
     ui.post(()->{if(active()&&i==index)advance(false);});return;
    }
    if(!front())throw new IllegalStateException();
    LiveIcons.Result sent=LiveIcons.pin(p,home,r,custom,style);
    ui.post(()->{
     if(!active()||index!=i)return;loading=false;
     if(sent.request){
      awaiting=true;message="Xác nhận trên launcher. Nếu đã hủy, chọn Bỏ qua để chuyển app.";
      display();check();
     }else if(sent.sent>0)advance(true);
     else{message=sent.message();display();}
    });
   }catch(Exception e){
    ui.post(()->{
     if(active()&&i==index){loading=false;message="Chưa ghim được. Có thể thử lại hoặc dùng một widget nhóm.";display();}
    });
   }
  });
 }
 void receipt(String id){
  if(!front()||i>=items.size()||(!loading&&!awaiting))return;
  ResolveInfo r=a.byKey(items.get(i));
  if(r!=null&&id.equals(LiveIcons.id(r)))advance(true);
 }
 void check(){
  if(!front()||!awaiting||i>=items.size()||checking)return;
  int index=i;Publisher p=a.pub;ResolveInfo r=a.byKey(items.get(i));checking=true;
  MainActivity.worker.execute(()->{
   boolean found=false;
   try{found=r!=null&&LiveIcons.scan(p,LiveIcons.launcher(p.c)).has(r);}catch(RuntimeException ignored){}
   final boolean ok=found;
   ui.post(()->{
    if(!active()||i!=index)return;checking=false;
    if(!front())return;
    if(ok)advance(true);else display();
   });
  });
 }
 private void advance(boolean success){
  if(success)done++;else skipped++;
  i++;loading=awaiting=checking=false;message="";display();
  if(i<items.size())ui.postDelayed(()->{if(front())begin();},success?320:90);
 }
 void display(){
  if(!active())return;
  a.tiles.leave();a.prepare();a.heading("Ghim rời",done+" đã ghim   ·   "+skipped+" bỏ qua   ·   "+(items.size()-i)+" còn lại");
  LinearLayout body=a.page();boolean end=i==items.size();
  if(!end){
   String key=items.get(i);ResolveInfo app=a.byKey(key);
   if(app!=null){
    LinearLayout preview=a.stack();a.pad(preview,15,19);preview.setBackground(Cover.of(a.style,a.dp(24),false));body.addView(preview);
    ImageView icon=new ImageView(a);a.add(preview,icon,-1,110,0);
    a.tiles.bind(icon,key,app,a.edits.get(key),a.style,false);a.gap(preview,9);
    TextView name=a.tx(a.pub.label(app),19,TEXT,true);name.setGravity(Gravity.CENTER);preview.addView(name);
   }
   a.gap(body,14);body.addView(a.info(message.isEmpty()?"Sẵn sàng ghim ứng dụng tiếp theo.":message));a.gap(body,13);
   if(!loading){
    a.pair(body,"Bỏ qua",()->advance(false),awaiting?"Kiểm tra":"Tiếp tục",()->{if(awaiting)check();else begin();});
   }
  }else body.addView(a.info("Đã xử lý hết danh sách. Các icon gốc trên màn hình chính vẫn được giữ."));
  a.pad(a.nav,15,10);a.button(a.nav,end?"Xong":"Dừng",end?1:0,exit);
 }
}
