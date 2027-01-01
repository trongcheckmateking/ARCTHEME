package vn.luuly.arcwidgets;
import vn.luuly.arcplus.*;
import static vn.luuly.arcplus.Panel.*;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.content.pm.*;
import android.provider.Settings;
import android.graphics.*;
import android.net.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
import java.util.concurrent.*;

public final class WidgetPage {
 public static final int PICK_PHOTO=120;
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 private final Panel a;
 private final SharedPreferences opt;
 private LinearLayout stream;
 private final Map<GlassWidget,FrameLayout> tiles=new LinkedHashMap<>();
 private ScrollView sc;
 static Runnable mailChange;
 private int selected=-1;
 private boolean light,returnToMail;
 private int filter=0;
 private static final String[] FILTERS={"Tất cả","Mới","Thời gian","Cá nhân","Thiết bị","Thư"};
 private static final int[] ORDER={16,11,12,13,14,15,9,0,10,1,2,3,4,5,6,7,8};
 static boolean accepts(int group,int i){
  switch(group){
   case 1:return i>=11;
   case 2:return i==0||i==2||i==4||i==10||i==12||i==13;
   case 3:return i==5||i==6||i==7||i==11||i==12||i==16;
   case 4:return i==3||i==8||i==14||i==15;
   case 5:return i==9||i==1;
   default:return true;
  }
 }
 private WidgetTheme theme;
 public void theme(String style){theme=style==null?null:new WidgetTheme(style);}
 private void themeCard(LinearLayout list){
  WidgetTheme sample=theme;
  boolean current=opt.getInt(WidgetSkin.KEY,-1)==WidgetSkin.MATERIAL&&sample.id().equals(opt.getString(WidgetSkin.THEME,""));
  boolean tone=current?light:sample.light();
  int color=tone?0xff0c192c:0xfff6faff;
  LinearLayout row=a.row();list.addView(row);
  row.setBackground(new android.graphics.drawable.BitmapDrawable(a.getResources(),sample.plate(tone,true,false)));
  a.pad(row,15,15);LinearLayout label=a.stack();a.add(row,label,0,-2,1);
  TextView name=a.tx(sample.name(),19,color,true);a.single(name);name.setHorizontallyScrolling(false);a.adjustSize(name,11,19);
  a.add(label,name,-1,27,0);
  TextView variant=a.tx(sample.variant(),13,color,false);a.single(variant);label.addView(variant);
  a.gap(row,6);
  if(current){
   TextView done=a.tx("✓  Đang dùng",13,color,true);row.addView(done);
  }else{
   TextView use=a.pill("Dùng nền",1,()->a.confirm("Đổi nền widget?",
    "Dùng "+sample.name()+" · "+sample.variant()+" cho widget dùng nền chung, kể cả widget đã ghim. Các nền riêng vẫn giữ nguyên.",
    "Đổi nền",()->{
     opt.edit().putInt(WidgetSkin.KEY,WidgetSkin.MATERIAL).putString(WidgetSkin.THEME,sample.id())
      .putBoolean(GlassWidget.PREF_LIGHT,tone).apply();
     GlassWidget.updateAll(a);redraw();
    }));
   use.setContentDescription("Dùng nền "+sample.name());use.setMinHeight(a.dp(48));row.addView(use);
  }
  a.gap(list,13);
 }
 private final GlassWidget[] cards={new DayWidget(),new MailWidget(),new ClockWidget(),new BatteryWidget(),new DateWidget(),new QuickWidget(),new NoteWidget(),new PhotoWidget(),new AudioWidget(),new InboxWidget(),new MonthWidget(),new TasksWidget(),new CountdownWidget(),new WorldWidget(),new StorageWidget(),new SwitchesWidget(),new PetWidget()};
 private final String[] names={"Hôm nay","Mail","Đồng hồ","Pin","Lịch","Mở nhanh","Ghi chú","Ảnh & Locket","Âm thanh","Hộp thư","Lịch tháng","Việc cần làm","Đếm ngược","Giờ thế giới","Bộ nhớ máy","Cài đặt nhanh","Thú cưng"};
 private final String[] hints={"Chạm giờ, ngày, pin hoặc Mail để mở từng mục.","Mở hộp thư hoặc soạn thư mới.","Chạm giờ để mở Đồng hồ, chạm ngày để mở Lịch.","Chạm mức pin để mở cài đặt. Chạm giờ để cập nhật.","Mở lịch tại ngày hiện tại.","Chọn ứng dụng thường dùng.","Chạm để viết hoặc sửa ghi chú trên máy.","Dùng ảnh đã chọn. Nút Locket mở app riêng.","Mở Bluetooth hoặc ứng dụng tai nghe của bạn.","Chạm vào thư để mở. Nút Hộp thư hiển thị tiện ích gốc nếu ứng dụng hỗ trợ.","Ngày hiện tại được tô màu. Chạm để mở Lịch.",
  "Chạm từng dòng để đánh dấu xong. Mọi bản ghim dùng chung ba việc.",
  "Chọn mốc ngày. Chạm ngày ở dưới để xem trong Lịch.",
  "Chạm giờ mở Đồng hồ. Chạm tên để đổi hai thành phố.",
  "Dung lượng trống của phân vùng dữ liệu. Chạm để mở cài đặt bộ nhớ.",
  "Mở từng mục trong Cài đặt. Bạn tự chọn các thay đổi.",
  "Chạm bé để vuốt ve. Có thể cho bé đi cùng trên Pin, Đồng hồ và 4 widget khác."};
 private final String[] keys={"","mail","clock","battery","date","quick","note","gallery","audio","mail","date","","","","","",""};
 public WidgetPage(Panel host){a=host;opt=GlassWidget.prefs(host);}
 public void enter(String action){
  if(action==null)return;
  switch(action){
   case "TASKS":case "WORLD":case "COUNTDOWN":options().open(action);break;
   case "NOTE":case "EDITNOTE":noteEditor();break;case "PHOTO":pick();break;case "QUICK":choose("quick");break;case "MAIL":mailPanel();break;
   case "GALLERY":case "DATE":case "CLOCK":choose(action.toLowerCase(Locale.ROOT));break;}
 }
 private void fresh(){
  GlassWidget.updateAll(a);if(stream!=null&&stream.getParent()!=null)for(GlassWidget item:tiles.keySet())preview(item,tiles.get(item));
 }
 private void observe(){
   java.lang.ref.WeakReference<WidgetPage> ref=new java.lang.ref.WeakReference<>(this);
   mailChange=()->{WidgetPage p=ref.get();if(p!=null&&!p.a.isDestroyed())p.mailOnly();};
 }
 public void resume(boolean active){
  if(active){
   observe();MailListener.sync(a,true);fresh();
   if(returnToMail){returnToMail=false;mailPanel();}
  }else if(MailListener.enabled(a)&&!MailListener.granted(a))MailListener.sync(a,false);
 }
 void mailOnly(){
  if(stream==null||!stream.isAttachedToWindow())return;
  for(GlassWidget g:tiles.keySet())if(g instanceof InboxWidget||g instanceof DayWidget||g instanceof MailWidget)preview(g,tiles.get(g));
 }
 void preview(GlassWidget item,FrameLayout tile){preview(item,tile,0);}
 void preview(GlassWidget item,FrameLayout tile,int page){
  tile.removeAllViews();try{
   int id=10001+Arrays.asList(cards).indexOf(item);
   View view;
   if(item instanceof InboxWidget){
    MailListener.Snapshot snap=MailListener.now(a);
    view=((InboxWidget)item).render(a,id,snap,page).apply(a,tile);
    if(snap!=null&&snap.rows.size()>3){
     int pages=(snap.rows.size()+2)/3;
     view.findViewById(R.id.label).setOnClickListener(v->preview(item,tile,(page+1)%pages));
    }
   }else view=item.views(a,id).apply(a,tile);
   if(item instanceof PetWidget){
    for(int k=0;k<PetWidget.IDS.length;k++){
     final int action=k;
     view.findViewById(PetWidget.IDS[k]).setOnClickListener(v->{
      PetWidget.care(a,action);petRefresh();
     });
    }
   }
   if(PetMotion.code(item)>=0){
    View mini=view.findViewById(R.id.mini_pet);
    if(mini!=null)mini.setOnClickListener(v->{PetMotion.tap(a);petRefresh();});
   }
   if(item instanceof TasksWidget){
    for(int k=0;k<3;k++){int row=k;view.findViewById(TasksWidget.ROWS[k]).setOnClickListener(v->{
     if(TasksWidget.task(a,row).isEmpty())options().open("TASKS");
     else{TasksWidget.toggle(a,row);preview(item,tile);}
    });}
   }
   if(item instanceof StorageWidget)view.findViewById(R.id.detail).setOnClickListener(v->preview(item,tile));
   tile.addView(view,new FrameLayout.LayoutParams(item.wide()?-1:a.dp(144),-1,Gravity.CENTER));
  }catch(RuntimeException e){tile.addView(a.info("Xem tiện ích trên màn hình chính."));}
 }
 private final Runnable endReply=this::redrawPets;
 private void petRefresh(){
  redrawPets();
  View host=a.getWindow().getDecorView();
  host.removeCallbacks(endReply);
  PetState p=PetState.current(a);
  if(!p.asleep&&p.reaction!=PetState.NORMAL)host.postDelayed(endReply,PetState.REPLY_MS+50);
 }
 private void redrawPets(){
  if(a.isFinishing()||a.isDestroyed())return;
  for(Map.Entry<GlassWidget,FrameLayout> e:tiles.entrySet()){
   GlassWidget g=e.getKey();
   if(g instanceof PetWidget||PetMotion.code(g)>=0)preview(g,e.getValue());
  }
 }
 private void skins(){
  ScrollView list=new ScrollView(a);LinearLayout box=a.stack();list.addView(box);a.pad(box,16,10);
  AlertDialog dialog=new AlertDialog.Builder(a).setTitle("Màu kính widget").setView(list).setNegativeButton("Xong",null).create();
  a.button(box,"Pha màu widget",1,()->{
   dialog.dismiss();
   new WidgetMixer(a,()->{GlassWidget.updateAll(a);redraw();}).show();
  });a.gap(box,10);
  a.pair(box,"Mặc định",()->{opt.edit().remove(WidgetSkin.KEY).apply();dialog.dismiss();fresh();redraw();},light?"Đổi sang tối":"Đổi sang sáng",()->{
   opt.edit().putBoolean(GlassWidget.PREF_LIGHT,!light).apply();dialog.dismiss();fresh();redraw();skins();
  });
  a.gap(box,9);a.button(box,"Dùng màu bộ icon hiện tại",2,()->{
   int[] look=Palette.current(a);
   opt.edit().remove(WidgetSkin.OPACITY).putInt(WidgetSkin.KEY,look[0]<0?-2:look[0]).putInt("widget_one",look[1]).putInt("widget_two",look[2]).putBoolean(GlassWidget.PREF_LIGHT,look[3]==1).apply();
   dialog.dismiss();fresh();redraw();
  });
  int selected=opt.getInt(WidgetSkin.KEY,-1);
  for(int m=0;m<Palette.names.length;m+=2){
   LinearLayout row=a.row();a.gap(box,9);box.addView(row);
   for(int j=m;j<m+2&&j<Palette.names.length;j++){
    final int i=j;int[] tones=Palette.pair(i,light);
    TextView t=a.tx((i==selected?"✓  ":"")+Palette.names[i],14,light?0xff122438:0xfff4f8ff,true);
    t.setGravity(Gravity.CENTER);a.single(t);
    android.graphics.drawable.GradientDrawable g=a.shape(tones[0],16,i==selected?MINT:LINE);
    g.setOrientation(android.graphics.drawable.GradientDrawable.Orientation.TL_BR);g.setColors(tones);t.setBackground(g);
    t.setOnClickListener(v->{opt.edit().putInt(WidgetSkin.KEY,i).apply();dialog.dismiss();fresh();redraw();});
    if(i!=m)a.gap(row,8);a.add(row,t,0,50,1);
   }
  }
  dialog.show();
 }
 public void draw(){
  observe();
  a.heading("Widget",theme==null?"Chạm vào widget để thử trước khi ghim.":null);
  LinearLayout controls=a.row();a.body.addView(controls);
  light=opt.getBoolean(GlassWidget.PREF_LIGHT,false);
  TextView mode=a.tap(light?"Kính sáng":"Kính tối",2,()->{opt.edit().putBoolean(GlassWidget.PREF_LIGHT,!light).apply();fresh();redraw();});
  for(TextView button:new TextView[]{mode,a.tap("Màu kính",0,this::skins),a.tap("Thiết lập Mail",0,this::mailPanel)}){
   if(button!=mode)a.gap(controls,6);button.setHorizontallyScrolling(false);
   a.pad(button,3,4);a.adjustSize(button,10,14);a.add(controls,button,0,48,1);
  }
  a.gap(a.body,13);tiles.clear();sc=a.scroller(a.body);stream=a.stack();sc.addView(stream);
  if(theme!=null)themeCard(stream);
  filters();
  for(int i:ORDER){
   if(!accepts(filter,i))continue;
   int ix=i;GlassWidget item=cards[i];LinearLayout card=a.panel(stream),caption=a.row();card.addView(caption);
   a.add(caption,a.tx(names[i],18,TEXT,true),0,-2,1);if(theme!=null){
    boolean own=item.override(a)!=null;
    TextView skin=a.pill(own?"Nền riêng":"Chọn nền",own?2:0,()->skinMenu(item,ix));
    skin.setContentDescription("Chọn nền "+names[ix]);skin.setMinHeight(a.dp(44));caption.addView(skin);
   }else caption.addView(a.tx(item.tall()?"4 × 3":item.wide()?"4 × 2":"2 × 2",13,SUB,true));a.gap(card,10);
   FrameLayout tile=new FrameLayout(a);a.add(card,tile,-1,item.tall()?222:item.wide()?132:142,0);tile.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xff264456,0xff246572,0xff2c3065}));
   ((android.graphics.drawable.GradientDrawable)tile.getBackground()).setCornerRadius(a.dp(23));tiles.put(item,tile);preview(item,tile);a.gap(card,10);
   String hint=hints[ix];String custom=opt.getString(keys[ix]+"_name","");if(!custom.isEmpty()&&ix!=1&&ix!=5&&ix!=9)hint="Chạm để mở "+custom+".";
   card.addView(a.info((theme==null?"":(item.tall()?"4 × 3":item.wide()?"4 × 2":"2 × 2")+"   ·   ")+hint));a.gap(card,11);
   if(ix==16){
    a.pair(card,"Chọn bé",()->PetPicker.show(a,this::petRefresh),"＋  Ghim",()->pin(item));
    a.gap(card,8);a.button(card,"Mew trên màn hình",1,()->MewSettings.open(a));
    a.gap(card,8);a.button(card,"Chuyển động và widget khác",2,()->PetMotion.settings(a,this::petRefresh));
   }
   else if(ix>=14)a.button(card,"＋  Ghim "+names[ix],1,()->pin(item));
   else if(ix>=11)a.pair(card,ix==11?"Sửa việc":ix==12?"Chọn ngày":"Chọn thành phố",()->options().open(ix==11?"TASKS":ix==12?"COUNTDOWN":"WORLD"),"＋  Ghim",()->pin(item));
   else if(ix==0)a.button(card,"＋  Ghim Hôm nay",1,()->pin(item));
   else a.pair(card,ix==1||ix==9?"Thiết lập":ix==6?"Viết ghi chú":ix==7?"Cài đặt ảnh":"Chọn app",()->settings(ix),"＋  Ghim",()->pin(item));
   a.gap(stream,14);
  }
  stream.addView(a.info("Nếu launcher không có nút ghim, giữ màn hình chính → Tiện ích → Arc Studio. Trạng thái pin và âm thanh được cập nhật định kỳ hoặc khi làm mới."));a.gap(stream,22);
 }
 private WidgetOptions dialogOptions;
 private WidgetOptions options(){if(dialogOptions==null)dialogOptions=new WidgetOptions(a,this::fresh);return dialogOptions;}
 public void saveDraft(android.os.Bundle out){if(dialogOptions!=null)dialogOptions.saveDraft(out);}
 public void restoreDraft(android.os.Bundle state){if(state.containsKey("taskText"))options().restoreDraft(state);}
 private void filters(){
  HorizontalScrollView rail=new HorizontalScrollView(a);rail.setHorizontalScrollBarEnabled(false);
  LinearLayout line=a.row();rail.addView(line);stream.addView(rail);
  for(int j=0;j<FILTERS.length;j++){
   int k=j;if(k>0)a.gap(line,7);
   TextView b=a.pill(FILTERS[j],filter==k?2:0,()->{filter=k;sc.scrollTo(0,0);redraw();});
   b.setContentDescription("Widget "+FILTERS[j]);b.setMinHeight(a.dp(45));line.addView(b);
   if(filter==k)rail.post(()->rail.scrollTo(Math.max(0,b.getLeft()-a.dp(15)),0));
  }
  a.gap(stream,12);
 }
 private void skinMenu(GlassWidget item,int ix){
  WidgetTheme chosen=theme,own=item.override(a);if(chosen==null)return;
  String[] choices={"Dùng "+chosen.name()+" · "+chosen.variant(),"Theo nền chung"};
  new AlertDialog.Builder(a).setTitle(names[ix]+" · "+(own==null?"Nền chung":own.name()))
   .setItems(choices,(d,n)->{
    SharedPreferences.Editor e=opt.edit();
    if(n==0)e.putString(item.overrideKey(),chosen.id());else e.remove(item.overrideKey());
    e.apply();GlassWidget.update(a,item);redraw();
   }).setNegativeButton("Hủy",null).show();
 }
 private void redraw(){if(sc==null||!sc.isAttachedToWindow())return;int y=sc.getScrollY();a.body.removeAllViews();draw();sc.post(()->sc.scrollTo(0,y));}
 void pin(GlassWidget provider){
  try{AppWidgetManager am=a.getSystemService(AppWidgetManager.class);
   if(am!=null&&am.isRequestPinAppWidgetSupported()&&am.requestPinAppWidget(new ComponentName(a,provider.getClass()),null,null))return;
  }catch(RuntimeException ignored){}
  new AlertDialog.Builder(a).setTitle("Thêm thủ công").setMessage("Giữ khoảng trống trên màn hình chính → Tiện ích (小部件) → Arc Studio → kéo widget ra ngoài.").setPositiveButton("Đã hiểu",null).show();
 }
 void settings(int i){
  if(i==1||i==9)mailPanel();else if(i==6)noteEditor();else if(i==7)new AlertDialog.Builder(a).setTitle("Ảnh trên widget").setItems(new String[]{"Chọn ảnh","Chọn app mở ảnh","Xóa ảnh khỏi widget"},(d,n)->{
    if(n==0)pick();else if(n==1)choose("gallery");else a.confirm("Gỡ ảnh widget","Ảnh trong thư viện điện thoại vẫn được giữ.","Gỡ ảnh",()->{PhotoStore.clear(a);fresh();});
  }).show();else choose(keys[i]);
 }
 void noteEditor(){
  EditText e=a.input("Viết ghi chú");e.setSingleLine(false);e.setMinLines(3);e.setMaxLines(5);
  e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(120)});e.setText(opt.getString(GlassWidget.PREF_NOTE,""));e.setSelection(e.length());
  new AlertDialog.Builder(a).setTitle("Ghi chú trên màn hình chính").setView(e).setNegativeButton("Hủy",null).setNeutralButton("Chọn app", (d,v)->choose("note")).setPositiveButton("Lưu",(d,v)->{opt.edit().putString(GlassWidget.PREF_NOTE,e.getText().toString()).apply();fresh();}).show();
 }
 void pick(){try{a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),PICK_PHOTO);}catch(RuntimeException e){a.note("Máy chưa có trình chọn ảnh.");}}
 public void photo(Uri uri){
  Context app=a.getApplicationContext();
  IO.execute(()->{try{PhotoStore.save(app,uri);a.runOnUiThread(()->{if(!a.isDestroyed())fresh();else GlassWidget.updateAll(app);});}
    catch(Exception e){a.runOnUiThread(()->a.note("Không đọc được ảnh."));}});
 }
 void choose(String key){
  boolean mail=key.equals("mail");PackageManager pm=a.getPackageManager();
  Intent query=mail?new Intent(Intent.ACTION_SENDTO,Uri.parse("mailto:")):new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
  TreeMap<String,String> options=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
  for(ResolveInfo info:pm.queryIntentActivities(query,0)){
   String pkg=info.activityInfo.packageName;
   if(pkg.equals(a.getPackageName())||pm.getLaunchIntentForPackage(pkg)==null)continue;
   String name=info.activityInfo.applicationInfo.loadLabel(pm).toString();options.put(name+"\n"+pkg,pkg);
  }
  if(mail)for(String m:new String[]{"com.google.android.gm","com.microsoft.office.outlook"})try{
    if(!options.containsValue(m)&&pm.getLaunchIntentForPackage(m)!=null)options.put(pm.getApplicationLabel(pm.getApplicationInfo(m,0))+"\n"+m,m);
  }catch(Exception ignored){}
  List<String> choices=new ArrayList<>(options.keySet());choices.add(0,key.equals("quick")?"Bỏ chọn":"Mặc định");
  new AlertDialog.Builder(a).setTitle(mail?"Chọn ứng dụng mail":"Chạm để mở").setItems(choices.toArray(new String[0]),(d,i)->{
    SharedPreferences.Editor ed=opt.edit();String name=choices.get(i),pkg=i==0?"":options.get(name);
    if(i==0)ed.remove(key+"_app").remove(key+"_name");else ed.putString(key+"_app",pkg).putString(key+"_name",name.split("\n")[0]);
    if(mail&&!pkg.equals(MailListener.pkg(a))){MailBoxActivity.forget(a);ed.putBoolean("alerts",false).putBoolean("mail_title",false).putBoolean("mail_body",false);}
    ed.apply();if(mail)MailListener.sync(a,false);fresh();redraw();if(mail)mailPanel();
  }).setNegativeButton("Đóng",null).show();
 }
 void mailPanel(){
  boolean enabled=MailListener.enabled(a),granted=MailListener.granted(a),privateMode=!opt.getBoolean("mail_title",false);
  String app=opt.getString("mail_name","Chưa chọn app");
  LinearLayout box=a.stack();a.pad(box,21,12);ScrollView scroll=new ScrollView(a);scroll.addView(box);
  AlertDialog dialog=new AlertDialog.Builder(a).setTitle("Thiết lập Mail").setView(scroll).setNegativeButton("Xong",null).create();
  a.button(box,"Ứng dụng  ·  "+app,0,()->{dialog.dismiss();choose("mail");});a.gap(box,12);
  if(!MailListener.pkg(a).isEmpty()){
   a.button(box,"Xem hộp thư gốc",2,()->{dialog.dismiss();a.startActivity(new Intent(a,MailBoxActivity.class));});a.gap(box,6);
   box.addView(a.info("Mở tiện ích do ứng dụng mail cung cấp. Không cần bật quyền thông báo để dùng mục này."));a.gap(box,16);
  }
  String status=!enabled?"Đã tắt":!granted?"Cần cấp quyền":MailListener.now(a)==null?"Đang chờ Android kết nối":"Đang hoạt động";
  box.addView(a.tx(status,17,MINT,true));a.gap(box,6);
  box.addView(a.info("Widget Hộp thư hiển thị tối đa 3 dòng mỗi trang từ thông báo còn trên máy. Khi xóa thông báo, dòng tương ứng cũng biến mất. Số thông báo có thể khác số thư chưa đọc."));a.gap(box,12);
  if(!enabled||!granted){
   a.button(box,MailListener.pkg(a).isEmpty()?"Chọn app mail":"Bật thông báo trên widget",1,()->{
    dialog.dismiss();if(MailListener.pkg(a).isEmpty()){choose("mail");return;}
    a.confirm("Cho phép truy cập thông báo","Quyền Android này có thể cho phép xem thông báo từ mọi ứng dụng. Arc Studio chỉ xử lý thông báo của "+app+" trên máy. Mặc định chỉ hiện số lượng và giờ. Bạn có thể tắt bất cứ lúc nào.","Tiếp tục",()->{
     opt.edit().putBoolean("alerts",true).putBoolean("mail_title",false).putBoolean("mail_body",false).apply();
     if(!MailListener.granted(a))openAccess();else{MailListener.sync(a,true);fresh();mailPanel();}
    });
   });
  }
  if(enabled&&granted){
   boolean showBody=opt.getBoolean("mail_body",false);
   a.button(box,showBody?"Ẩn đoạn trích":"Hiện người gửi và đoạn trích",showBody?2:1,()->{
    dialog.dismiss();
    Runnable change=()->{opt.edit().putBoolean("mail_title",true).putBoolean("mail_body",!showBody).apply();MailListener.sync(a,true);fresh();mailPanel();};
    if(showBody)change.run();else a.confirm("Hiện nội dung trên màn hình chính","Người nhìn màn hình và ứng dụng màn hình chính có thể thấy người gửi, tiêu đề và đoạn trích do "+app+" hiển thị, kể cả nội dung riêng tư. Arc không lưu lịch sử thư. Chỉ bật trên thiết bị cá nhân.","Bật xem trước",change);
   });a.gap(box,9);
   a.button(box,privateMode?"Chỉ hiện tiêu đề":"Ẩn toàn bộ nội dung",0,()->{
    dialog.dismiss();Runnable change=()->{opt.edit().putBoolean("mail_title",privateMode).putBoolean("mail_body",false).apply();MailListener.sync(a,true);fresh();mailPanel();};
    if(privateMode)a.confirm("Hiện tiêu đề thông báo","Người nhìn màn hình chính có thể thấy tên người gửi hoặc tiêu đề thông báo. Arc không lưu lịch sử thư.","Hiện tiêu đề",change);else change.run();
   });a.gap(box,9);
  }
  if(enabled){a.button(box,"Tắt trên widget",0,()->{
    opt.edit().putBoolean("alerts",false).putBoolean("mail_title",false).putBoolean("mail_body",false).apply();MailListener.sync(a,false);fresh();dialog.dismiss();mailPanel();
  });a.gap(box,8);}
  if(granted){a.button(box,"Quản lý quyền Android",2,()->{dialog.dismiss();openAccess();});a.gap(box,6);box.addView(a.info("Để thu hồi hoàn toàn quyền hệ thống, tắt Arc Studio trong cài đặt truy cập thông báo."));}
  dialog.show();
 }
 private void openAccess(){returnToMail=true;try{
  if(android.os.Build.VERSION.SDK_INT>=30)try{a.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,new ComponentName(a,MailListener.class).flattenToString()));return;}catch(RuntimeException ignored){}
  a.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}catch(RuntimeException ex){returnToMail=false;a.note("Tìm Quyền truy cập thông báo trong Cài đặt.");}}
}
