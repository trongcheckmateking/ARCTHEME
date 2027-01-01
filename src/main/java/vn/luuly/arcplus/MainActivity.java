package vn.luuly.arcplus;
import android.app.*;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.os.*;
import android.util.LruCache;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.net.Uri;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
import vn.luuly.arcwidgets.WidgetPage;

public final class MainActivity extends Panel {
 static final ExecutorService worker=Executors.newSingleThreadExecutor();
 Batch batch;
 Studio studio;
 Tiles tiles;
 final Map<String,Custom> edits=new HashMap<>();
 Publisher pub;
 SharedPreferences prefs;
 WidgetPage widgets;
 GlassStyle style,draft;
 ResolveInfo target;
 String source="";
 int tab=0,mode=0,filter=0,topItem=0;
 String query="",phase="";
 boolean busy,bright;
 File ready;
 ApplyScreen actions;
 GroupScreen groups;
 static final String[] demo={"luuly_zalo","luuly_chatgpt","luuly_momo","luuly_youtube"};
 static final String[] tabs={"Chủ đề","Ứng dụng","Kho icon","Widget","Áp dụng"};
 static final int[] vectors={R.drawable.nav_themes,R.drawable.nav_apps,R.drawable.nav_books,R.drawable.nav_widget,R.drawable.nav_done};
 static final int SAVE=77,PHOTO=78;
 final ImagePrivacy privacy=new ImagePrivacy(this);
 TextView progress;
 @Override public void onCreate(Bundle saved){
  super.onCreate(saved);prefs=getSharedPreferences("local",0);style=GlassStyle.decode(prefs.getString("look",""));
  try{JSONObject root=new JSONObject(prefs.getString("edits","{}"));Iterator<String> k=root.keys();while(k.hasNext()){String c=k.next();edits.put(c,Custom.read(root.getJSONObject(c)));}}catch(Exception ignored){}
  groups=new GroupScreen(this);actions=new ApplyScreen(this,saved);tiles=new Tiles(this);batch=new Batch(this);studio=new Studio(this);
  widgets=new WidgetPage(this);String action=getIntent().getStringExtra("widget");if(!prefs.contains("look"))style=GlassStyle.preset(9);paleSet=style.pale();
  if(action!=null)tab=3;
  gallery.restore(saved);
  if(saved!=null){
   studio.tab=saved.getInt("section",0);studio.colorIndex=saved.getInt("colorIndex",0);
   batch.selecting=saved.getBoolean("selecting");batch.editing=saved.getBoolean("groupEdit");batch.mask=saved.getInt("mask",batch.mask);batch.name=saved.getString("name","");
   if(saved.containsKey("group"))batch.keys.addAll(saved.getStringArrayList("group"));
   query=saved.getString("query","");filter=saved.getInt("filter",0);topItem=saved.getInt("top",0);
   tab=saved.getInt("tab",0);phase=saved.getString("phase","");if(saved.getBoolean("saved"))ready=actions.target().file(this);}
  if(Build.VERSION.SDK_INT>=33) getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0,this::back);
  if(tab==3){show(3);if(saved==null)widgets.enter(action);else widgets.restoreDraft(saved);}
  else {heading("Arc Studio","Đang mở kho biểu tượng…");body.addView(new ProgressBar(this));}
  load(saved);
 }
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);groups.state(b);actions.save(b);widgets.saveDraft(b);b.putInt("tab",tab);b.putString("phase",busy?"":phase);b.putBoolean("saved",ready!=null);
 gallery.state(b);b.putInt("section",studio.tab);b.putInt("colorIndex",studio.colorIndex);b.putBoolean("selecting",batch.selecting);b.putBoolean("groupEdit",batch.editing);b.putStringArrayList("group",new ArrayList<>(batch.keys));b.putInt("mask",batch.mask);b.putString("name",batch.name);
 b.putString("query",query);b.putInt("filter",filter);b.putInt("top",topItem);
 if((mode==1||mode==2)&&draft!=null){b.putString("draft",draft.encode());b.putString("source",source);b.putString("app",target==null?"":Publisher.component(target));}}
 private int scanRevision;
 void load(Bundle saved){
  final int scan=++scanRevision;final Catalog existing=pub==null?null:pub.catalog;
  if(existing!=null){tiles.trim();dirty();}
  worker.execute(()->{try{
   Publisher data=new Publisher(getApplicationContext(),existing);
   runOnUiThread(()->{if(isDestroyed()||scan!=scanRevision)return;pub=data;batch.keys.retainAll(pub.labels.keySet());if(batch.keys.isEmpty())batch.editing=false;
    if(saved!=null&&saved.containsKey("draft")){
     String key=saved.getString("app","");target=byKey(key);if(target!=null||key.isEmpty()){draft=GlassStyle.decode(saved.getString("draft"));source=saved.getString("source","");edit();return;}}
    if(tab!=3&&mode==0)show(tab);groups.restore(saved);actions.loaded();
   });
  }catch(Exception e){runOnUiThread(()->{if(isDestroyed())return;prepare();heading("Chưa mở được thư viện",e.getMessage());button(body,"Thử lại",1,()->load(null));button(body,"Widget",0,()->show(3));});}});
 }
 ResolveInfo byKey(String key){if(pub!=null)for(ResolveInfo r:pub.installed)if(Publisher.component(r).equals(key))return r;return null;}
 @Override public void onBackPressed(){back();}
 void back(){if(mode==4){gallery.back();return;}if(mode==3){groups.back();return;}if(mode==2){edit();return;}if(mode==1){discard();return;}if(tab==1&&batch.selecting){cancelSelection();return;}if(tab!=0&&pub!=null){show(0);return;}finish();}
 @Override protected void onResume(){super.onResume();actions.resume();groups.resume();if(widgets!=null)widgets.resume(tab==3);if(pub!=null&&mode==0&&(tab==5||tab==6))show(tab);}
 @Override protected void onPause(){actions.pause();super.onPause();}
 @Override protected void onDestroy(){gallery.sampler.close();groups.reset();actions.destroy();tiles.close();studio.close();super.onDestroy();}
 void show(int t){
  if(pub==null&&t!=3){note("Đang mở thư viện…");return;}
  gallery.detach();actions.leave();tiles.leave();studio.leave();batch.editing=false;if(tab!=t){gallery.finishPick();batch.clear();filter=0;query="";topItem=0;}
  if(t!=1||!batch.selecting)groups.reset();
  tab=t;mode=0;target=null;draft=null;source="";progress=null;
  if(t!=0||!gallery.inside())prepare();
  if(t==0){
   if(gallery.inside())gallery.detail();
   else {shelf.nav();home();}
  }else{
   if(!gallery.inside()&&(t==3||t==5||t==6))shelf.nav();else navigation();
   if(t==5)shelf.profile();
   else if(t==6)shelf.studio();
   else if(t==1||t==2)grid(t==2,null);
   else if(t==3){widgets.theme(gallery.inside()?working().encode():null);widgets.draw();}
   else actions.draw();
  }
  appear(body);
 }
 void navigation(){
  for(int j=0;j<tabs.length;j++){
   int i=j,col=tab==i?MINT:SUB;
   LinearLayout n=stack();n.setGravity(Gravity.CENTER);n.setBackground(shape(tab==i?0xff0d2926:0,17,0));pad(n,0,7);
   add(n,glyph(vectors[i],col),21,21,0);gap(n,4);String name=i==0&&gallery.inside()?"Kiểu":tabs[i];
   TextView label=tx(name,11,col,true);single(label);label.setGravity(Gravity.CENTER);
   label.setHorizontallyScrolling(false);adjustSize(label,8,11);add(n,label,-1,18,0);
   n.setSelected(tab==i);n.setFocusable(true);n.setContentDescription(name);
   n.setOnClickListener(v->{if(tab!=i){if(i==4)gallery.apply();else show(i);}});add(nav,n,0,-2,1);
  }
 }
 GlassStyle working(){return gallery.inside()?gallery.look():style;}
 void cancelSelection(){
  batch.clear();show(gallery.returnFromPick()?0:1);
 }
 void saveGlobal(GlassStyle next){
  String old=style.encode();gallery.record(style,next);style=next;paleSet=style.pale();
  if(!old.equals(next.encode())){dirty();prefs.edit().putString("previous",old).putString("look",style.encode()).apply();}
  phase="";
 }
 void startBatch(){
  batch.keys.retainAll(pub.labels.keySet());if(batch.keys.isEmpty()){note("Chọn ít nhất một ứng dụng.");return;}
  batch.editing=true;target=null;source="";bright=false;
  Custom first=edits.get(batch.keys.iterator().next());
  draft=first!=null&&first.own!=null?first.own:style;
  if(gallery.inside())draft=Batch.merge(draft,working(),batch.mask);
  studio.reset();edit();
 }
 void saveBatch(){
  int n=batch.keys.size();if(n==0||batch.mask==0)return;
  Map<String,Custom> after=batch.changes(edits,style,draft,pub.labels.keySet());
  int slots=0;
  for(ResolveInfo entry:pub.installed){
   String k=Publisher.component(entry);Custom x=after.get(k);
   if(pub.source(entry,x)==null||x!=null&&(x.own!=null||x.isPhoto()))slots++;
  }
  if(slots>512){note("Gói hỗ trợ 512 mẫu riêng. Chọn ít ứng dụng hơn hoặc chỉnh kiểu chung.");return;}
  try{
   String before=Batch.serialize(edits),now=Batch.serialize(after);
   if(!before.equals(now)){
    prefs.edit().putString("before_group",before).putInt("batch_size",n).putString("edits",now).apply();
    edits.clear();edits.putAll(after);dirty();
   }
   groups.rememberBatch();
   batch.rememberMask();batch.clear();gallery.finishPick();show(1);
   note(before.equals(now)?"Nhóm đã dùng kiểu này.":"Đã lưu "+n+" app. Chạm từng icon để chỉnh tiếp.");
  }catch(Exception e){note("Chưa thể lưu nhóm.");}
 }
 void undoBatch(){
  if(!prefs.contains("before_group"))return;
  try{
   String before=prefs.getString("before_group","{}");Map<String,Custom> map=Batch.read(before);
   prefs.edit().remove("before_group").remove("batch_size").remove("last_members").remove("last_widget").putString("edits",before).apply();
   edits.clear();edits.putAll(map);dirty();show(1);note("Đã hoàn tác lần chỉnh nhóm gần nhất.");
  }catch(Exception e){note("Chưa thể khôi phục nhóm.");}
 }
 int revision;
 void dirty(){invalidatePack(true);}
 void invalidatePack(boolean icons){revision++;ready=null;phase="";actions.changed(icons);}
 boolean saveOne(ResolveInfo r,Custom value){
  String c=Publisher.component(r);Map<String,Custom> next=new HashMap<>(edits);
  if(value.isDefault())next.remove(c);else next.put(c,value);
  try{
   String json=Batch.serialize(next);
   prefs.edit().putString("edits",json).remove("before_group").remove("batch_size").apply();
   edits.clear();edits.putAll(next);dirty();cleanImages();return true;
  }catch(Exception e){note("Chưa lưu được cấu hình.");return false;}
 }
 void discard(){batch.editing=false;show(tab);cleanImages();}
 void cleanImages(){
  HashSet<String> keep=new HashSet<>();for(Custom x:edits.values())if(x.isPhoto())keep.add(x.source);
  if(prefs.contains("before_group"))try{for(Custom x:Batch.read(prefs.getString("before_group","{}")).values())if(x.isPhoto())keep.add(x.source);}catch(Exception e){return;}
  worker.execute(()->LocalMarks.clean(getApplicationContext(),keep));
 }
 void startEditor(ResolveInfo r){
  gallery.detach();batch.editing=false;target=r;Custom before=r==null?Custom.auto():edits.getOrDefault(Publisher.component(r),Custom.auto());
  source=before.source;draft=before.own==null?working():before.own;bright=false;studio.reset();edit();
 }
 void edit(){studio.show();}
 void grid(boolean library,String override){new AppGrid(this,library,override);}
 @Override public void onConfigurationChanged(android.content.res.Configuration config){
  super.onConfigurationChanged(config);if(pub==null&&tab!=3)return;
  if(mode==4){gallery.detail();return;}if(mode==3){groups.redraw();return;}
  if(mode==1){studio.leave();edit();}
  else if(mode==2){tiles.leave();prepare();grid(true,"");}
  else show(tab);
 }
 @Override public void onTrimMemory(int level){
  super.onTrimMemory(level);
  if(level>=android.content.ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW){tiles.trim();WidgetTheme.trim();if(pub!=null)pub.art.trim();}
 }
 void preferences(){
  LinearLayout box=stack();pad(box,19,12);ScrollView scroll=new ScrollView(this);scroll.addView(box);
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Hiển thị trong Arc").setView(scroll).setPositiveButton("Xong",null).create();
  button(box,"Mew trên màn hình",2,()->{d.dismiss();vn.luuly.arcwidgets.MewSettings.open(this);});
  gap(box,15);box.addView(info("Số cột trong Ứng dụng và Kho icon"));gap(box,9);
  LinearLayout widths=row();box.addView(widths);
  int[] options={0,3,4,5,6};
  for(int n:options){
   if(n!=0)gap(widths,5);
   TextView v=pill(n==0?"Tự động":""+n,prefs.getInt("columns",0)==n?2:0,()->{
    prefs.edit().putInt("columns",n).apply();d.dismiss();preferences();
   });pad(v,3,8);add(widths,v,0,-2,n==0?2:1);
  }
  gap(box,15);
  String[] labels={"Ẩn tên dưới icon","Giảm chuyển động"};
  String[] keys={"hide_labels","still"};
  for(int j=0;j<keys.length;j++){
   String key=keys[j];Switch sw=new Switch(this);sw.setText(labels[j]);sw.setTextSize(16);sw.setTextColor(TEXT);sw.setChecked(prefs.getBoolean(key,false));
   sw.setOnCheckedChangeListener((v,on)->prefs.edit().putBoolean(key,on).apply());add(box,sw,-1,54,0);
  }
  gap(box,6);box.addView(info("Arc tự giảm hiệu ứng khi tiết kiệm pin hoặc máy nóng, đồng thời tôn trọng cài đặt chuyển động của Android."));
  privacy.settings(box,d);
  d.setOnDismissListener(v->{if(!isDestroyed()&&tab==0&&mode==0)show(0);});d.show();
 }
 ImageView icon(LinearLayout parent,int height){ImageView i=new ImageView(this);i.setScaleType(ImageView.ScaleType.FIT_CENTER);return add(parent,i,0,height,1);}
 void samples(LinearLayout l,GlassStyle g,int height,int num){
  for(int i=0;i<num;i++){
   String key=gallery.sampler.key(i);ImageView v=icon(l,height);v.setContentDescription(pub.catalog.labels.get(key));
   tiles.bind(v,key,null,null,g,true);
   if(i<num-1)gap(l,num==4?9:6);
  }
 }

 boolean paleSet=false;
 static final int COLOR_PHOTO=97;
 void photo(){
  try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),PHOTO);}
  catch(Exception e){note("Thiếu trình chọn ảnh.");}
 }
 final ArcShelf shelf=new ArcShelf(this);
 final Gallery gallery=new Gallery(this);
 void home(){gallery.home();}
 private void paletteGrid(LinearLayout sc){
  LinearLayout bar=row();sc.addView(bar);
  TextView label=tx("24 bảng màu",16,TEXT,true);add(bar,label,0,-2,1);
  LinearLayout tiles=stack();sc.addView(tiles);final TextView[] tabs=new TextView[2];
  Runnable paint=()->{
   for(int j=0;j<2;j++){boolean chosen=(j==0)==paleSet;tabs[j].setTextColor(chosen?MINT:SUB);tabs[j].setBackground(shape(chosen?TEAL:CARD,13,0));}
   tiles.removeAllViews();gap(tiles,10);
   for(int line=0;line<8;line++){
    LinearLayout strip=row();tiles.addView(strip);
    for(int j=0;j<3;j++){
     int id=line*3+j;GlassStyle base=draft;GlassStyle look=Themes.palette(base,id,paleSet);
     if(j>0)gap(strip,8);LinearLayout slot=stack();add(strip,slot,0,-2,1);pad(slot,5,6);slot.setGravity(Gravity.CENTER);
     boolean checked=base.swatch==id&&base.pale()==paleSet;
     slot.setBackground(shape(checked?TEAL:CARD,16,checked?MINT:LINE));
     LinearLayout color=row();slot.addView(color);pad(color,6,6);
     android.graphics.drawable.GradientDrawable background=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{Palette.chip(id,1),Palette.chip(id,0)});
     background.setCornerRadius(dp(12));color.setBackground(background);
     try{ImageView img=icon(color,42);this.tiles.bind(img,"luuly_chatgpt",null,null,look,true);}catch(Exception ignored){}
     gap(slot,6);TextView text=tx(Palette.names[id],12,checked?MINT:TEXT,true);text.setGravity(Gravity.CENTER);single(text);slot.addView(text);
     slot.setOnClickListener(v->{
       draft=batch.editing?Batch.merge(draft,look,batch.mask):look;
       if(colorDialog!=null)colorDialog.dismiss();
       again();
     });
    }
    gap(tiles,9);
   }
  };
  for(int i=0;i<2;i++){int n=i;tabs[i]=tx(i==0?"Sáng":"Tối",13,SUB,true);tabs[i].setGravity(Gravity.CENTER);gap(bar,5);add(bar,tabs[i],57,36,0);tabs[i].setOnClickListener(v->{paleSet=n==0;paint.run();});}paint.run();
 }
 private AlertDialog colorDialog;
 void allColors(){
  paleSet=draft.pale();
  ScrollView sv=new ScrollView(this);LinearLayout v=stack();pad(v,13,12);sv.addView(v);paleSet=draft.pale();
  colorDialog=new AlertDialog.Builder(this).setView(sv).setNegativeButton("Đóng",null).create();paletteGrid(v);colorDialog.show();
 }
 void again(){edit();}
 void colorPhoto(){
  try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),COLOR_PHOTO);}
  catch(Exception ex){note("Không mở được trình chọn ảnh.");}
 }
 private void photoColors(Uri uri){
  worker.execute(()->{try{
   Bitmap image=ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(),uri),(d,s,source)->{d.setTargetSize(72,72);d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);});
   int[] p=ColorLab.fromPhoto(image);image.recycle();
   runOnUiThread(()->{if(mode!=1||draft==null||isDestroyed())return;draft=draft.colors(p[0],p[1],-1).center(0).withTint(Palette.ink(p[0],p[1]));again();note("Đã lấy hai màu từ ảnh.");});
  }catch(Exception e){runOnUiThread(()->note("Ảnh này không lấy được màu."));}});
 }
 void chooseAppFor(String k){
  ArrayList<ResolveInfo> list=new ArrayList<>(pub.installed);String[] labels=new String[list.size()];
  for(int i=0;i<labels.length;i++){ResolveInfo a=list.get(i);labels[i]=pub.label(a)+"\n"+a.activityInfo.packageName;}
  LinearLayout box=stack();pad(box,16,5);ImageView image=new ImageView(this);add(box,image,-1,100,0);
  try{image.setImageBitmap(pub.art.render(k,working()));}catch(Exception ignored){}
  EditText q=input("Chọn app để gán mẫu");box.addView(q);ListView l=new ListView(this);add(box,l,-1,285,0);
  ArrayList<String> names=new ArrayList<>();ArrayList<Integer> indices=new ArrayList<>();ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,names);l.setAdapter(a);
  Runnable fill=()->{names.clear();indices.clear();String val=Catalog.fold(q.getText().toString());for(int i=0;i<labels.length;i++)if(Catalog.fold(labels[i]).contains(val)){names.add(labels[i]);indices.add(i);}a.notifyDataSetChanged();};fill.run();
  q.addTextChangedListener(new TextWatcher(){public void onTextChanged(CharSequence z,int a,int b,int c){fill.run();}
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}public void afterTextChanged(Editable e){}});
  AlertDialog d=new AlertDialog.Builder(this).setTitle(pub.catalog.labels.get(k)).setView(box).setNegativeButton("Đóng",null).show();
  l.setOnItemClickListener((p,v,i,id)->{d.dismiss();studio.reset();target=list.get(indices.get(i));source=k;Custom old=edits.get(Publisher.component(target));draft=old!=null&&old.own!=null?old.own:working();edit();});
 }
 void status(String s){phase=s;if(progress!=null){progress.setVisibility(View.VISIBLE);progress.setText(s);}}
 void saveAs(){try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/vnd.android.package-archive").putExtra(Intent.EXTRA_TITLE,actions.filename()),SAVE);}
 catch(Exception e){status("Máy chưa có ứng dụng lưu tệp.");}}
 @Override protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if(code==ApplyScreen.SOURCES){actions.permissionResult();return;}
  if(code==ImagePrivacy.PNG||code==ImagePrivacy.TREE){privacy.result(code,result,data);return;}
  if(result!=RESULT_OK||data==null||data.getData()==null)return;
  Uri uri=data.getData();if(code==COLOR_PHOTO){photoColors(uri);return;}if(code==WidgetPage.PICK_PHOTO){widgets.photo(uri);return;}
  if(code==PHOTO){
    worker.execute(()->{try{String picked=LocalMarks.add(getApplicationContext(),uri);
    runOnUiThread(()->{if(!isDestroyed()&&mode==1&&target!=null){source=picked;edit();}});}catch(Exception e){runOnUiThread(()->note("Không đọc được ảnh."));}});
  }else if(code==SAVE){
    PackTarget target=actions.target();File apk=ready;
    if(apk==null){status("Hãy tạo lại bộ icon trước khi lưu.");return;}
    busy=true;status("Đang lưu tệp…");
    worker.execute(()->{try{
     if(!target.matches(getApplicationContext(),apk))throw new IOException("Bộ icon đã thay đổi");
     try(OutputStream s=getContentResolver().openOutputStream(uri,"wt")){if(s==null)throw new IOException();Publisher.save(apk,s);}
     runOnUiThread(()->{busy=false;status("Đã lưu. Mở tệp trong Trình quản lý tệp để cài.");if(!isDestroyed()&&tab==4&&mode==0)show(4);});
    }catch(Exception e){runOnUiThread(()->{busy=false;status("Chưa lưu được. Chọn thư mục khác nhé.");});}});
  }
 }

 void saveLook(){
  EditText input=input("Tên kiểu icon");input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(28)});
  final GlassStyle current=draft;
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Lưu kiểu dùng lại").setView(input).setNegativeButton("Hủy",null).setPositiveButton("Lưu",null).show();
  d.getButton(-1).setOnClickListener(v->{
   String name=input.getText().toString().trim();
   if(name.isEmpty()){input.setError("Nhập tên để dễ tìm lại.");return;}
   SharedPreferences saved=getSharedPreferences("saved_looks",0);
   Runnable save=()->{saved.edit().putString(name,current.encode()).apply();d.dismiss();note("Đã lưu kiểu "+name);};
   if(saved.contains(name))confirm("Thay kiểu đã lưu","Cập nhật kiểu “"+name+"” theo bản xem trước hiện tại.","Cập nhật",save);else save.run();
  });
 }
 void savedLooks(){
  SharedPreferences saved=getSharedPreferences("saved_looks",0);
  TreeSet<String> keys=new TreeSet<>(saved.getAll().keySet());
  ScrollView sc=new ScrollView(this);LinearLayout list=stack();pad(list,16,10);sc.addView(list);
  AlertDialog d=new AlertDialog.Builder(this).setTitle("Kiểu đã lưu").setView(sc).setNegativeButton("Đóng",null).create();
  if(keys.isEmpty()){
   list.addView(info("Trong Tùy chỉnh bộ icon, chọn Lưu thành kiểu để dùng lại nền, màu, kích thước và vị trí logo."));
   if(mode==0){gap(list,15);button(list,"Mở chủ đề đang dùng",1,()->{d.dismiss();gallery.open(style);});}
  }
  for(String key:keys){
   GlassStyle savedLook=GlassStyle.decode(saved.getString(key,""));LinearLayout r=row();list.addView(r);
   ImageView iv=new ImageView(this);add(r,iv,54,54,0);try{iv.setImageBitmap(pub.art.render("luuly_zalo",savedLook));}catch(Exception ignored){}
   gap(r,12);TextView name=tx(key,16,TEXT,true);single(name);add(r,name,0,-2,1);r.setOnClickListener(v->{d.dismiss();if(mode==1){draft=savedLook;edit();}else gallery.open(savedLook);});
   r.addView(tap("Xóa",0,()->confirm("Xóa kiểu “"+key+"”","Cấu hình đang sử dụng vẫn được giữ.","Xóa",()->{saved.edit().remove(key).apply();d.dismiss();savedLooks();})));gap(list,9);
  }
  d.show();
 }
}
