package vn.luuly.arcplus;

import android.app.AlertDialog;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.lang.ref.WeakReference;
import java.util.*;

import static vn.luuly.arcplus.Panel.*;

/** Two independent operations. Publishing Art+ never pins; syncing Live never installs. */
final class ApplyScreen {
 static final int SOURCES=137;
 private final MainActivity a;
 Set<String> scope;
 private GlassStyle packStyle;
 private boolean keep=true;
 PackTarget target(){return PackTarget.of(packStyle);}
 String filename(){return target().filename(packStyle);}
 boolean usePersonal(){
  if(packStyle==null)return true;
  if(!canChange())return false;
  packStyle=null;a.invalidatePack(false);return true;
 }
 private boolean canChange(){
  if(a.busy||waitingPermission){a.note("Đợi Arc xử lý xong bộ hiện tại.");return false;}
  if(PackInstaller.pending(app)){a.show(4);a.note("Xác nhận hoặc hủy bộ đang chờ trước.");return false;}
  return true;
 }
 void openPack(GlassStyle style){
  if(!canChange())return;
  packStyle=style;keep=true;scope=null;a.invalidatePack(false);a.show(4);
 }
 private void saveApk(){
  if(a.busy)return;
  if(a.ready!=null&&a.ready.isFile())a.saveAs();else publish(false);
 }
 private boolean compactPack(){return a.prefs.getBoolean("compact",true);}
 private void toggleScope(boolean on){
  a.prefs.edit().putBoolean("compact",on).apply();a.invalidatePack(false);a.show(4);
 }
 private final Handler ui=new Handler(Looper.getMainLooper());
 private final Context app;
 private TextView count,notification,syncButton,pinButton;
 private LinearLayout strip;
 private LiveIcons.Snapshot pins;
 private String liveText="";
 private volatile boolean resumed;
 private boolean pinBusy,updating,waitingPermission,buildWhenLoaded;
 private int scan,active=-1;
 private String requestedId;
 private final Runnable refreshSaved=()->sync(false);
 ApplyScreen(MainActivity owner,Bundle saved){
  a=owner;app=a.getApplicationContext();
  if(saved!=null&&saved.containsKey("scope"))scope=new LinkedHashSet<>(saved.getStringArrayList("scope"));
  if(saved!=null&&saved.containsKey("pack44")){
   packStyle=GlassStyle.decode(saved.getString("pack44"));keep=saved.getBoolean("keep44",true);
  }
  if(saved!=null)waitingPermission=saved.getBoolean("allow_install");
 }
 void save(Bundle b){
  if(packStyle!=null){b.putString("pack44",packStyle.encode());b.putBoolean("keep44",keep);}
  if(scope!=null)b.putStringArrayList("scope",new ArrayList<>(scope));b.putBoolean("allow_install",waitingPermission);}
 private boolean visible(){return !a.isDestroyed()&&!a.isFinishing()&&a.tab==4&&a.mode==0&&a.pub!=null;}
 void resume(){
  resumed=true;PackInstaller.foreground=new WeakReference<>(this);
  restoreStatus();
  if(active>=0&&active!=PackInstaller.state(app).getInt(PackInstaller.ACTIVE,-1))active=-1;
  if(visible()){if(PackInstaller.pending(app)||packStyle!=null&&!a.busy)a.show(4);else refresh();}
 }
 void pause(){
  resumed=false;
  if(PackInstaller.foreground.get()==this)PackInstaller.foreground.clear();
 }
 void leave(){
  scan++;count=notification=syncButton=pinButton=null;strip=null;
 }
 void loaded(){
  if(LiveGroup.CHOOSE.equals(a.getIntent().getAction())){
   int slot=a.getIntent().getIntExtra(LiveGroup.SLOT,-1);
   a.setIntent(new Intent(a,MainActivity.class));
   if(slot>=0&&LiveGroup.owns(app,slot))a.groups.select(slot);
  }
  if(LiveTile.CHOOSE.equals(a.getIntent().getAction())){
   Intent intent=a.getIntent();
   int id=intent.getIntExtra(LiveTile.SLOT,-1);
   a.setIntent(new Intent(a,MainActivity.class));
   if(id>=0&&LiveTile.owns(app,id)){
    a.show(4);
    new PinPicker(a,null).widget(id);
   }
  }
  if(buildWhenLoaded){buildWhenLoaded=false;if(visible())publish(true);}
  if(a.prefs.getBoolean("live_dirty",false))schedule();
 }
 void changed(boolean icons){
  active=-1;
  if(PackInstaller.pending(app)){
   int previous=PackInstaller.pendingId;
   PackInstaller.clearPrompt();
   PackInstaller.state(app).edit().remove(PackInstaller.ACTIVE).apply();
   MainActivity.worker.execute(()->PackInstaller.abandon(app,previous));
  }
  PackInstaller.state(app).edit().remove(PackInstaller.LAST).apply();
  if(icons)schedule();
 }
 private void restoreStatus(){
  if(a.busy)return;
  SharedPreferences p=PackInstaller.state(app);
  String result=p.getString(PackInstaller.LAST,"");
  if(result.isEmpty())return;
  if(PackInstaller.ASK.equals(result)&&!PackInstaller.pending(app))
   result="Chưa nhận kết quả từ Android. Có thể thử cài lại nếu đã thoát.";
  a.status(result);
 }
 private void help(){
  if(packStyle!=null){
   new AlertDialog.Builder(a).setTitle(target().label)
    .setMessage("Cài bộ này để Android hỏi xác nhận. Hoặc chọn Lưu APK rồi mở tệp để cài.\n\nTrên màn hình chính, nhấn giữ vùng trống → Biểu tượng → Art+ → "+target().label+". Nếu vừa cập nhật, hãy chọn lại bộ.\n\nMỗi chủ đề có một gói. Muốn dùng lại màu cũ, hãy lưu APK trước khi đổi. Giữ dữ liệu Arc để giữ khóa ký.").setPositiveButton("Đã hiểu",null).show();return;
  }
  new AlertDialog.Builder(a).setTitle("Giữ launcher gốc")
   .setMessage("Art+\nBấm Áp dụng nhanh rồi xác nhận cài hoặc cập nhật. Lần đầu, nhấn giữ vùng trống trên màn hình chính → Biểu tượng → Art+ → Arc Studio · Cá nhân. Chọn lại nếu icon chưa đổi.\n\nLive Icon\nDùng Ghim nhóm cho nhiều app. Chọn Widget để ghim một lần, Icon gốc cho Art+ hoặc Ghim rời để xác nhận từng app. Bật tự cập nhật hoặc bấm Cập nhật để đổi các lối tắt Arc. Launcher có thể thêm huy hiệu. Nếu máy chặn ghim, dùng Widget 1×1 rồi chạm ô mới để chọn app. Gỡ lối tắt hoặc widget để ngừng đồng bộ.\n\nGiữ dữ liệu Arc để giữ khóa ký. Nếu ROM chặn trình cài đặt, dùng Lưu APK để cài thủ công.").setPositiveButton("Đã hiểu",null).show();
 }
 private Switch toggle(String label,boolean checked){
  Switch s=new Switch(a);s.setText(label);s.setTextColor(TEXT);s.setTextSize(a.compact()?13:15);
  s.setMinHeight(a.dp(46));s.setSwitchPadding(a.dp(8));s.setChecked(checked);
  return s;
 }
 void draw(){
  LinearLayout top=a.row();a.body.addView(top);
  a.add(top,a.headline("Áp dụng"),0,44,1);top.addView(a.pill("Cách dùng",0,this::help));a.gap(a.body,13);
  LinearLayout page=a.page();
  if(scope==null){
   LinearLayout methods=a.row();page.addView(methods);
   TextView one=a.tap("Bộ riêng",packStyle!=null?2:0,()->{if(packStyle==null)openPack(a.working());});
   TextView two=a.tap("Cá nhân · Live",packStyle==null?2:0,()->{if(packStyle!=null&&usePersonal())a.show(4);});
   one.setSelected(packStyle!=null);two.setSelected(packStyle==null);
   for(TextView b:new TextView[]{one,two}){a.adjustSize(b,10,14);b.setEnabled(!a.busy);}
   a.add(methods,one,0,46,1);a.gap(methods,7);a.add(methods,two,0,46,1);a.gap(page,12);
  }
  if(packStyle!=null){themePage(page);return;}
  if(a.gallery.inside()){
   TextView t=a.tx("Kiểu chung   ·   "+Themes.name(a.style)+"   /   "+a.style.title(),14,MINT,true);
   a.single(t);a.add(page,t,-1,32,0);a.gap(page,6);
  }
  LinearLayout card=a.panel(page);
  LinearLayout row=a.row();card.addView(row);
  a.add(row,a.tx("Gói Cá nhân",21,TEXT,true),0,-2,1);
  TextView tag=a.tx("Art+",13,MINT,true);tag.setBackground(a.shape(TEAL,16,0));a.pad(tag,12,5);row.addView(tag);
  a.gap(card,6);card.addView(a.info(scope==null?"Đổi cả bộ icon qua trình cài đặt Android.":"Chỉ "+scope.size()+" app đã chọn. Gói này sẽ thay bộ Cá nhân cũ."));a.gap(card,13);
  LinearLayout icons=a.row();card.addView(icons);a.pad(icons,11,13);
  icons.setBackground(Cover.of(a.style,a.dp(19),false));preview(icons);if(Themes.isGlass(a.style))Gleam.add(icons,a.dp(19),true);
  a.gap(card,12);
  a.progress=a.tx(a.phase,14,MINT,true);a.progress.setPadding(0,0,0,a.dp(10));
  if(a.phase.isEmpty())a.progress.setVisibility(View.GONE);
  card.addView(a.progress);
  boolean pending=PackInstaller.pending(app);
  TextView quick=a.button(card,a.busy?"Đang xử lý…":pending?"Xác nhận cài đặt":"Áp dụng nhanh",1,this::quick);
  quick.setEnabled(!a.busy);quick.setAlpha(a.busy?.65f:1);
  a.gap(card,7);
  boolean ready=a.ready!=null&&a.ready.isFile();
  LinearLayout opts=a.row();card.addView(opts);
  Switch compact=toggle("Chỉ app đã cài",a.prefs.getBoolean("compact",true));compact.setEnabled(!a.busy);if(scope==null)a.add(opts,compact,0,-2,1);
  else{
   TextView full=a.pill("Dùng toàn bộ",2,()->{scope=null;a.invalidatePack(false);a.show(4);});
   full.setEnabled(!a.busy);a.add(opts,full,0,-2,1);
  }
  a.gap(opts,8);
  TextView save=a.pill("Lưu APK",0,this::saveApk);
  save.setEnabled(!a.busy);opts.addView(save);
  compact.setOnCheckedChangeListener((v,on)->{
   toggleScope(on);a.note(on?"Chỉ xuất các ứng dụng trên máy.":"Xuất cả thư viện và các mẫu riêng.");
  });
  if(ready)save.setContentDescription("Lưu APK vừa tạo");
  a.gap(page,13);
  LinearLayout live=a.panel(page);LinearLayout title=a.row();live.addView(title);
  a.add(title,a.tx("Live Icon",21,TEXT,true),0,-2,1);
  count=a.tx("Đang kiểm tra…",12,MINT,true);a.pad(count,10,5);
  count.setBackground(a.shape(TEAL,15,0));title.addView(count);
  TextView widget=a.pill("Widget 1×1",0,this::tileHelp);
  a.pad(widget,10,6);widget.setMinHeight(a.dp(39));widget.setTextSize(12);
  if(a.compact()){a.gap(live,6);live.addView(widget);}
  else {a.gap(title,7);title.addView(widget);}
  a.gap(live,7);
  live.addView(a.info("Đổi lối tắt trên màn hình chính, không cần cài APK. Icon trong ngăn ứng dụng vẫn giữ nguyên."));
  strip=a.row();live.addView(strip);strip.setVisibility(View.GONE);
  Switch auto=toggle("Tự cập nhật khi lưu",automatic());a.gap(live,5);live.addView(auto);
  auto.setOnCheckedChangeListener((v,on)->{
   a.prefs.edit().putBoolean(LiveIcons.AUTO,on).apply();
   if(on){notice("Sẽ đồng bộ các icon đã ghim bằng Arc.");schedule();}
   else{ui.removeCallbacks(refreshSaved);a.prefs.edit().remove("live_dirty").apply();notice("Chọn Cập nhật khi muốn đổi icon.");}
  });
  notification=a.tx(liveText,14,MINT,false);live.addView(notification);notice(liveText);
  a.gap(live,6);LinearLayout buttons=a.row();live.addView(buttons);
  pinButton=a.tap("Ghim ứng dụng",2,()->new PinPicker(a,pins).show());
  syncButton=a.tap("Cập nhật",0,()->sync(true));
  a.adjustSize(pinButton,10,14);a.adjustSize(syncButton,10,14);
  a.add(buttons,pinButton,0,47,5);a.gap(buttons,8);a.add(buttons,syncButton,0,47,4);
  a.gap(live,9);a.button(live,"Ghim nhóm",1,a.groups::manage);
  a.gap(page,15);page.addView(a.info("Giữ nguyên launcher và hình nền. Chọn lại bộ Cá nhân trong Art+ nếu icon chưa đổi."));
  controls();refresh();
 }
 Map<String,Custom> selection(){
  Map<String,Custom> selected=new HashMap<>(a.edits);
  if(packStyle!=null&&!keep){
   selected.replaceAll((key,original)->original.own==null?original:
      new Custom(original.source,Batch.merge(original.own,packStyle,Batch.DEFAULT)));
  }
  return selected;
 }
 private void themePage(LinearLayout page){
  PackTarget pack=target();boolean installed=pack.installed(app),compact=compactPack();
  boolean pending=PackInstaller.pending(app),locked=a.busy||pending;
  LinearLayout card=a.panel(page);
  LinearLayout title=a.row();card.addView(title);
  TextView label=a.tx(pack.label,21,TEXT,true);a.single(label);a.adjustSize(label,13,21);
  a.add(title,label,0,36,1);
  TextView tag=a.tx(installed?"Đã cài":"Art+",12,MINT,true);a.pad(tag,12,6);
  tag.setBackground(a.shape(TEAL,15,0));title.addView(tag);
  card.addView(a.tx(packStyle.title(),15,SUB,false));a.gap(card,14);
  LinearLayout row=a.row();card.addView(row);a.pad(row,12,a.compact()?16:23);
  row.setBackground(Cover.of(packStyle,a.dp(19),false));
  Map<String,Custom> edits=selection();
  Set<String> rendered=new HashSet<>();int count=0,shown=0;
  for(ResolveInfo r:a.pub.installed){
   String key=Publisher.component(r);
   if(!edits.containsKey(key))continue;
   count++;
   if(shown>=3)continue;
   rendered.add(a.pub.source(r,edits.get(key)));
   if(shown++>0)a.gap(row,10);
   ImageView view=a.icon(row,a.compact()?57:74);view.setContentDescription(a.pub.label(r));
   a.tiles.bind(view,key,r,edits.get(key),packStyle,false);
  }
  for(String sample:MainActivity.demo){
   if(shown>=4)break;
   if(rendered.contains(sample))continue;
   if(shown++>0)a.gap(row,10);
   ImageView view=a.icon(row,a.compact()?57:74);view.setContentDescription(a.pub.catalog.labels.get(sample));
   a.tiles.bind(view,sample,null,null,packStyle,true);
  }
  if(Themes.isGlass(packStyle))Gleam.add(row,a.dp(19),true);
  a.gap(card,10);
  Switch appOnly=toggle("Chỉ app đã cài",compact);appOnly.setEnabled(!locked);card.addView(appOnly);
  appOnly.setOnCheckedChangeListener((v,on)->toggleScope(on));
  card.addView(a.info(compact?a.pub.installed.size()+" mục trên máy · Tạo nhanh hơn":a.pub.catalog.names.size()+" mẫu trong kho và ứng dụng trên máy"));
  if(count>0){
   a.gap(card,6);Switch own=toggle("Giữ kiểu riêng ("+count+")",keep);own.setEnabled(!locked);
   card.addView(own);own.setOnCheckedChangeListener((v,on)->{keep=on;a.invalidatePack(false);a.show(4);});
   card.addView(a.info(keep?"Các app đã chỉnh giữ nguyên kiểu.":"Đổi chất liệu và màu. Giữ logo, cỡ và vị trí."));
  }
  a.gap(card,15);
  a.progress=a.tx(a.phase,14,MINT,true);a.progress.setPadding(0,0,0,a.dp(12));
  if(a.phase.isEmpty())a.progress.setVisibility(View.GONE);card.addView(a.progress);
  String action=pending?"Xác nhận cài đặt":installed?"Cập nhật bộ này":"Cài bộ này";
  TextView install=a.button(card,a.busy?"Đang xử lý…":action,1,this::quick);
  install.setEnabled(!a.busy);install.setAlpha(a.busy?.65f:1);
  a.gap(card,8);TextView save=a.button(card,"Lưu APK",0,this::saveApk);save.setEnabled(!locked);
  a.gap(card,9);TextView file=a.tx(filename(),12,SUB,false);file.setGravity(Gravity.CENTER);
  a.add(card,file,-1,-2,0);a.gap(page,15);
  page.addView(a.tx("Sau khi cài",15,MINT,true));a.gap(page,6);
  page.addView(a.info("Nhấn giữ màn hình chính → Biểu tượng → Art+ → "+pack.label+"."));
  a.gap(page,9);
  page.addView(a.info("Đổi màu trong cùng chủ đề sẽ cập nhật bộ này. Các chủ đề khác và gói Cá nhân vẫn được giữ."));
 }
 private void preview(LinearLayout row){
  if(scope!=null){
   int i=0;for(String k:scope){
    ResolveInfo r=a.byKey(k);if(r==null)continue;
    if(i>0)a.gap(row,9);ImageView icon=a.icon(row,65);a.tiles.bind(icon,k,r,a.edits.get(k),a.style,false);
    if(++i==4)break;
   }
   return;
  }
  // Put edited apps first, then fill remaining space with theme examples.
  Set<String> seen=new HashSet<>();int n=0;
  for(ResolveInfo r:a.pub.installed){
   String key=Publisher.component(r);Custom x=a.edits.get(key);if(x==null)continue;
   seen.add(a.pub.source(r,x));if(n>0)a.gap(row,8);
   ImageView view=a.icon(row,a.compact()?53:65);view.setContentDescription(a.pub.label(r));
   a.tiles.bind(view,key,r,x,a.style,false);if(++n==4)return;
  }
  for(String sample:MainActivity.demo){
   if(seen.contains(sample))continue;
   if(n>0)a.gap(row,8);
   ImageView view=a.icon(row,a.compact()?53:65);view.setContentDescription(a.pub.catalog.labels.get(sample));
   a.tiles.bind(view,sample,null,null,a.style,true);if(++n==4)return;
  }
 }

 private void tileHelp(){
  a.confirm("Live Icon bằng widget","Thêm ô 1×1 vào màn hình chính rồi chạm biểu tượng Arc trong ô để chọn ứng dụng. Sau đó, chạm ô sẽ mở đúng app. Nếu máy chặn ghim, nhấn giữ màn hình chính → Widget → Arc Studio · Live Icon.","Thêm widget",()->{
   if(LiveTile.request(a))notice("Thêm xong, chạm ô mới để chọn app.");
   else notice("Nhấn giữ màn hình chính → Widget → Arc Studio · Live Icon.");
  });
 }
 void bindTile(int id,ResolveInfo r){
  Publisher p=a.pub;GlassStyle style=a.style;Custom local=a.edits.get(Publisher.component(r));
  MainActivity.worker.execute(()->{
   try{
    LiveTile.bind(p,r,id,local,style);
    ui.post(()->{if(!a.isDestroyed()){notice("Đã gán "+p.label(r)+" cho widget.");refresh();}});
   }catch(Exception ex){ui.post(()->notice("Chưa gán được. Hãy chạm lại vào ô widget."));}
  });
 }
 void chooseScope(Collection<String> chosen){
  if(a.busy){a.note("Đợi Arc tạo xong gói hiện tại.");return;}
  if(!usePersonal())return;
  scope=new LinkedHashSet<>(chosen);a.invalidatePack(false);a.show(4);quick();
 }
 void quick(){
  if(a.busy||!visible())return;
  if(active>=0&&!PackInstaller.pending(app)){a.status("Đang chờ phản hồi của Android.");return;}
  if(PackInstaller.pending(app)){prompt();return;}
  if(PackInstaller.allowed(app)){publish(true);return;}
  a.confirm("Cho phép cài "+target().label+"?",
   "Arc cần quyền “Cài ứng dụng không rõ nguồn gốc” để chuyển gói icon vừa tạo cho Android. Bạn vẫn xác nhận mỗi lần cài. Có thể bỏ qua và dùng Live Icon hoặc Lưu APK.",
   "Mở cài đặt",()->{
    try{waitingPermission=true;a.startActivityForResult(PackInstaller.sources(app),SOURCES);}
    catch(RuntimeException e){waitingPermission=false;a.status("Không mở được cài đặt quyền. Chọn Lưu APK hoặc dùng Live Icon.");}
   });
 }
 void permissionResult(){
  if(!waitingPermission)return;waitingPermission=false;
  if(!PackInstaller.allowed(app)){a.status("Chưa cấp quyền cài. Bạn vẫn có thể dùng Live Icon hoặc Lưu APK.");return;}
  if(a.pub==null){buildWhenLoaded=true;return;}
  if(visible())publish(true);
 }
 private void publish(boolean quick){
  if(a.busy||!visible())return;
  if(quick&&PackInstaller.pending(app)){prompt();return;}
  if(quick){
   SharedPreferences p=PackInstaller.state(app);
   int previous=p.getInt(PackInstaller.ACTIVE,-1);
   p.edit().remove(PackInstaller.LAST).remove(PackInstaller.ACTIVE).apply();
   PackInstaller.clearPrompt();active=-1;
   if(previous>=0)MainActivity.worker.execute(()->PackInstaller.abandon(app,previous));
  }
  final File cached=quick&&packStyle!=null?a.ready:null;
  a.busy=true;a.ready=null;a.phase=cached!=null?"Đang kiểm tra APK…":"Đang đối chiếu ứng dụng…";a.show(4);
  final int revision=a.revision;final Catalog library=a.pub.catalog;
  Set<String> chosen=scope==null||packStyle!=null?null:new LinkedHashSet<>(scope);
  final Map<String,Custom> copy=selection();
  final GlassStyle style=packStyle==null?a.style:packStyle;
  final PackTarget pack=target();
  final boolean compact=compactPack();
  MainActivity.worker.execute(()->{
   try{
    final File apk;
    if(cached!=null&&pack.matches(app,cached))apk=cached;
    else{
     Publisher fresh=new Publisher(app,library);
     apk=fresh.export(style,copy,t->ui.post(()->{if(!a.isDestroyed()&&revision==a.revision)a.status(t);}),chosen,pack,compact);
    }
    if(!quick){ui.post(()->complete(apk,-1,false,revision,""));return;}
    ui.post(()->{if(!a.isDestroyed())a.status("Đang chuyển gói cho Android…");});
    try{
     int id=PackInstaller.stage(app,apk,pack);
     ui.post(()->complete(apk,id,true,revision,""));
    }catch(Exception blocked){
     ui.post(()->complete(apk,-1,true,revision,"Không mở được trình cài đặt. Chọn Lưu APK để cài thủ công."));
    }
   }catch(Exception ex){
    ui.post(()->complete(null,-1,quick,revision,"Chưa tạo được gói. "+(ex.getMessage()==null?ex.getClass().getSimpleName():ex.getMessage())));
   }
  });
 }
 void complete(File apk,int id,boolean quick,int revision,String error){
  a.busy=false;
  if(a.isDestroyed()||a.isFinishing()||revision!=a.revision){
   if(id>=0)MainActivity.worker.execute(()->PackInstaller.abandon(app,id));
   if(!a.isDestroyed()&&!a.isFinishing()){
    a.status("Kiểu đã thay đổi. Hãy tạo lại gói.");
    if(visible())a.show(4);
   }
   return;
  }
  a.ready=apk;
  if(!error.isEmpty()){a.status(error);if(visible())a.show(4);return;}
  if(!quick){
   a.status(target().label+" đã sẵn sàng. Chọn Lưu APK.");
   if(visible()){a.show(4);if(resumed)a.saveAs();}
   else if(resumed)a.note("Mở Áp dụng → Lưu APK để lưu gói.");
   return;
  }
  if(!visible()||!resumed||!PackInstaller.allowed(app)){
   MainActivity.worker.execute(()->PackInstaller.abandon(app,id));
   a.status("Gói đã tạo. Thử cài lại hoặc chọn Lưu APK.");if(visible())a.show(4);return;
  }
  a.status("Đang mở trình cài đặt…");active=id;a.show(4);
  try{PackInstaller.commit(app,id,target());
   ui.postDelayed(()->{
    if(active==id&&!PackInstaller.pending(app)){
     active=-1;
     if(visible())a.status("Android chưa phản hồi. Có thể thử lại hoặc chọn Lưu APK.");
    }
   },30000);
  }
  catch(Exception ex){active=-1;a.status("Không mở được trình cài đặt. Hãy chọn Lưu APK.");}
 }
 void onInstallState(int id,int code){
  if(a.isDestroyed()||a.isFinishing())return;
  boolean showImmediately=active==id&&visible()&&resumed;
  active=-1;
  if(a.busy)return;
  a.status(PackInstaller.state(app).getString(PackInstaller.LAST,PackInstaller.message(code)));
  if(code==PackageInstaller.STATUS_PENDING_USER_ACTION&&showImmediately)prompt();
  else if(visible())a.show(4);
 }
 private void prompt(){
  if(!PackInstaller.pending(app)||!resumed||!visible())return;
  Intent next=PackInstaller.confirmation;int id=PackInstaller.pendingId;
  PackInstaller.clearPrompt();
  try{a.startActivity(next);a.status("Hãy xác nhận cài đặt trong Android.");}
  catch(RuntimeException ex){
   PackInstaller.state(app).edit().remove(PackInstaller.ACTIVE).remove(PackInstaller.LAST).apply();
   MainActivity.worker.execute(()->PackInstaller.abandon(app,id));
   a.status("Không thể mở màn hình xác nhận. Hãy chọn Lưu APK.");
  }
  if(visible())a.show(4);
 }
 boolean automatic(){return a.prefs.getBoolean(LiveIcons.AUTO,false);}
 private void schedule(){
  ui.removeCallbacks(refreshSaved);if(!automatic())return;
  a.prefs.edit().putBoolean("live_dirty",true).apply();
  ui.postDelayed(refreshSaved,440);
 }
 void receipt(String id){a.groups.confirmed(id);pinned();}
 void pinned(){
  notice("Đã ghim. Chạm vào icon để chỉnh riêng.");
  if(visible())refresh();
  else if(resumed)a.note("Đã ghim Live Icon.");
 }
 private void notice(String text){
  liveText=text;
  if(notification!=null){
   notification.setText(text);notification.setVisibility(text.isEmpty()?View.GONE:View.VISIBLE);
  }
 }
 private void controls(){
  if(pinButton==null)return;
  pinButton.setEnabled(!pinBusy);pinButton.setAlpha(pinBusy?.55f:1);
  syncButton.setEnabled(!updating);syncButton.setText(updating?"Đang gửi…":"Cập nhật");
 }
 private void refresh(){
  if(!visible()||count==null)return;
  final int req=++scan;Publisher p=a.pub;
  MainActivity.worker.execute(()->{
   try{
    LiveIcons.Snapshot model;
    try{model=LiveIcons.scan(p,LiveIcons.launcher(app));}catch(RuntimeException ex){model=new LiveIcons.Snapshot();}
    final LiveIcons.Snapshot next=model;
    LiveTile.merge(p,next);LiveGroup.merge(p,next);
    ui.post(()->{
     if(!visible()||req!=scan||count==null)return;
     pins=next;count.setText(next.matches.size()+" đã ghim");
     strip.removeAllViews();strip.setVisibility(next.matches.isEmpty()?View.GONE:View.VISIBLE);
     if(!next.supported&&next.matches.isEmpty())notice("Hãy thử Widget 1×1 nếu launcher chặn ghim.");
     if(requestedId!=null&&next.editable.contains(requestedId)){
      requestedId=null;notice("Đã ghim. Chạm vào icon để chỉnh riêng.");
     }
     if(next.matches.isEmpty())return;
     a.pad(strip,0,6);
     int cell=a.compact()?45:51;
     int fit=Math.max(1,(a.width()-(a.compact()?58:70))/(cell+5));
     int limit=Math.min(5,next.matches.size()>Math.min(5,fit)?Math.max(1,fit-1):fit),shown=0;
     for(ResolveInfo r:next.matches){
      if(shown==limit)break;
      String key=Publisher.component(r);
      ImageView iv=new ImageView(a);a.add(strip,iv,cell,50,0);a.gap(strip,5);
      iv.setContentDescription("Chỉnh "+p.label(r));iv.setOnClickListener(v->a.startEditor(r));
      a.tiles.bind(iv,key,r,a.edits.get(key),a.style,false);shown++;
     }
     if(shown<next.matches.size())strip.addView(a.pill("+"+(next.matches.size()-shown),0,()->new PinPicker(a,pins).onlyPinned()));
    });
   }catch(Exception e){ui.post(()->{if(req==scan&&count!=null)count.setText("Chưa đọc được");});}
  });
 }
 void fromEditor(){
  if(a.target==null||a.draft==null||pinBusy)return;
  ResolveInfo r=a.target;
  Custom local=new Custom(a.source,a.draft.encode().equals(a.style.encode())?null:a.draft);
  a.confirm("Live Icon · "+a.pub.label(r),
   "Lưu kiểu này và thêm lối tắt trên màn hình chính. Nếu đã ghim bằng Arc, lối tắt cũ sẽ được cập nhật. Launcher có thể hiện huy hiệu.",
   "Lưu và ghim",()->{
    if(!a.saveOne(r,local))return;
    a.show(a.tab);pin(r);
   });
 }
 void pin(ResolveInfo item){
  if(pinBusy||!resumed)return;
  String key=Publisher.component(item);
  boolean widget=LiveGroup.grouped(app,-1).contains(key);
  for(int id:LiveTile.ids(app))widget|=key.equals(LiveTile.slots(app).getString(LiveTile.key(id),null));
  if(widget){sync(true);if(!visible())a.note("Đang cập nhật widget đã có.");return;}
  requestedId=LiveIcons.id(item);pinBusy=true;controls();notice("Đang chuẩn bị "+a.pub.label(item)+"…");
  Publisher p=a.pub;GlassStyle look=a.style;Custom local=a.edits.get(Publisher.component(item));
  MainActivity.worker.execute(()->{
   try{
    if(!resumed)throw new IOException("Hãy mở Arc để ghim ứng dụng.");
    LiveIcons.Result result=LiveIcons.pin(p,LiveIcons.launcher(app),item,local,look);
    ui.post(()->pinEnd(result.message(),result.request));
   }catch(Exception e){
    String text=e instanceof IOException?e.getMessage():"Không ghim được. Kiểm tra quyền tạo lối tắt của Arc.";
    ui.post(()->pinEnd(text,false));
   }
  });
 }
 private void pinEnd(String text,boolean request){
  if(a.isDestroyed())return;
  pinBusy=false;if(!request)requestedId=null;controls();notice(text);
  if(visible())refresh();else if(resumed&&!request)a.note(text);
 }
 private void sync(boolean force){
  if(a.isDestroyed()||a.pub==null||(!force&&!automatic()))return;
  if(updating){if(!force)schedule();return;}
  updating=true;controls();if(force)notice("Đang cập nhật các icon đã ghim…");
  Publisher p=a.pub;GlassStyle look=a.style;int revision=a.revision;
  Map<String,Custom> copy=new HashMap<>(a.edits);
  MainActivity.worker.execute(()->{
   try{
    LiveIcons.Result updates;
    int[] widgets=LiveTile.ids(app),groups=LiveGroup.ids(app);
    try{updates=LiveIcons.sync(p,LiveIcons.launcher(app),copy,look,force);}
    catch(RuntimeException blocked){if(widgets.length+groups.length==0)throw blocked;updates=new LiveIcons.Result();}
    final LiveIcons.Result result=updates;
    LiveTile.update(p,copy,look,force,result,widgets);
    if(groups.length>0)LiveGroup.update(p,copy,look,result,groups);
    ui.post(()->{
     if(a.isDestroyed())return;
     updating=false;controls();
     boolean problem=result.limited||result.failed>0;
     if(!problem&&revision==a.revision)a.prefs.edit().remove("live_dirty").apply();
     if(force||problem||result.sent>0)notice(result.message());
     if(problem&&resumed&&!visible())a.note("Kiểm tra Live Icon trong Áp dụng.");
     if(visible())refresh();
    });
   }catch(RuntimeException ex){
    ui.post(()->{updating=false;controls();notice("Chưa truy cập được lối tắt. Mở khóa máy rồi thử lại.");});
   }
  });
 }
 void destroy(){pause();leave();ui.removeCallbacks(refreshSaved);}
}
