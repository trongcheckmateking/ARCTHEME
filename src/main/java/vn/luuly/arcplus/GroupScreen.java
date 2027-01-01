package vn.luuly.arcplus;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static vn.luuly.arcplus.Panel.*;

/** Selection is always in launcher-component order chosen by the user. */
final class GroupScreen {
 private final MainActivity a;
 private final Context app;
 private int request,choice,page,slot=-1;
 private boolean names,working,unsupported;
 private LiveGroup.Layout picked,eligible;
 private Set<String> savedSelection;
 private PinSequence series;
 GroupScreen(MainActivity a){this.a=a;app=a.getApplicationContext();}
 void rememberBatch(){
  a.prefs.edit().putString("last_members",new LiveGroup.Layout(a.batch.keys,true).encode()).putInt("last_widget",slot).apply();
 }
 void openBatch(){
  LiveGroup.Layout layout=LiveGroup.Layout.decode(a.prefs.getString("last_members",null));
  layout.apps.retainAll(a.pub.labels.keySet());
  if(layout.apps.isEmpty()){dismissBatch();a.note("Không còn app nào trong nhóm trên máy.");return;}
  int previous=a.prefs.getInt("last_widget",-1);
  slot=previous>=0&&LiveGroup.owns(app,previous)?previous:-1;
  a.query="";a.filter=0;a.topItem=0;
  a.batch.clear();a.batch.enter();a.batch.keys.addAll(layout.apps);review();
 }
 void dismissBatch(){
  a.prefs.edit().remove("last_members").remove("last_widget").apply();a.show(1);
 }
 void select(int widget){
  slot=widget;choice=0;page=0;series=null;savedSelection=null;a.batch.clear();a.batch.enter();
  if(widget>=0){
   LiveGroup.Layout old=LiveGroup.get(app,widget);
   List<String> keys=old.apps;
   if(keys.isEmpty())keys=LiveGroup.Layout.decode(LiveGroup.prefs(app).getString("last_request",null)).apps;
   for(String k:keys)if(a.pub.labels.containsKey(k))a.batch.keys.add(k);
  }
  a.tab=1;a.query="";a.filter=0;a.topItem=0;a.show(1);
 }
 void reset(){slot=-1;request++;series=null;working=false;}
 void state(Bundle b){
  b.putInt("groupSlot",slot);b.putBoolean("groupReview",a.mode==3);b.putInt("groupMode",choice);
  b.putBoolean("groupLabels",names);b.putInt("groupPage",page);
 }
 void restore(Bundle b){
  if(b==null)return;slot=b.getInt("groupSlot",-1);
  if(b.getBoolean("groupReview")&&a.batch.selecting&&!a.batch.keys.isEmpty()){
   choice=b.getInt("groupMode",0);names=b.getBoolean("groupLabels",true);page=b.getInt("groupPage",0);load();
  }
 }
 void review(){
  if(a.batch.keys.isEmpty()){a.note("Chọn ứng dụng trước.");return;}
  choice=page=0;names=slot>=0&&!LiveGroup.get(app,slot).apps.isEmpty()?LiveGroup.get(app,slot).labels:!a.prefs.getBoolean("hide_labels",false);
  load();
 }
 void load(){
  final int ticket=++request;
  a.tiles.leave();a.actions.leave();a.mode=3;a.prepare();a.heading("Ghim nhóm","Đang kiểm tra các icon của Arc…");
  a.body.addView(new ProgressBar(a));a.button(a.nav,"Quay lại",0,this::back);
  Publisher p=a.pub;int editing=slot;
  picked=new LiveGroup.Layout(a.batch.keys,names);
  LiveGroup.Layout input=picked;
  MainActivity.worker.execute(()->{
   LiveGroup.Layout result;boolean unavailable=false;
   try{result=LiveGroup.eligible(p,LiveIcons.launcher(app),input,editing);}
   catch(RuntimeException restricted){result=LiveGroup.eligible(p,null,input,editing);unavailable=true;}
   LiveGroup.Layout list=result;boolean blocked=unavailable;
   a.runOnUiThread(()->{
    if(!active()||ticket!=request)return;
    eligible=list;unsupported=blocked;working=false;
    if(list.apps.isEmpty()&&slot<0)choice=1;
    draw();
   });
  });
 }
 private boolean active(){return a.mode==3&&!a.isFinishing()&&!a.isDestroyed();}
 void back(){
  if(series!=null)series.stop();
  series=null;request++;working=false;a.show(1);
 }
 void redraw(){if(series!=null)series.display();else if(eligible!=null)draw();else load();}
 void resume(){if(series!=null)series.check();}
 void confirmed(String id){if(series!=null)series.receipt(id);}
 private void draw(){
  if(!active())return;
  a.tiles.leave();a.prepare();
  LinearLayout cap=a.row();a.body.addView(cap);
  a.add(cap,a.headline(slot>=0?"Sửa nhóm":"Ghim nhóm"),0,46,1);
  cap.addView(a.pill("Chọn lại",0,this::back));a.gap(a.body,12);
  LinearLayout content=a.page();
  if(slot<0){
   LinearLayout menu=a.row();content.addView(menu);a.pad(menu,4,4);menu.setBackground(a.shape(CARD,24,LINE));
   for(int i=0;i<3;i++){
    int n=i;TextView t=a.tx(new String[]{"Widget","Icon gốc","Ghim rời"}[n],14,choice==i?BG:TEXT,true);
    t.setGravity(Gravity.CENTER);a.single(t);a.adjustSize(t,10,14);a.add(menu,t,0,41,1);
    if(i==choice)t.setBackground(a.shape(MINT,22,0));
    t.setOnClickListener(v->{if(!working){choice=n;page=0;draw();}});
   }
   a.gap(content,13);
  }
  List<String> keys=choice==1?picked.apps:eligible.apps;
  int n=keys.size(),skip=picked.apps.size()-n;
  int pages=Math.max(1,(n+7)/8);page=Math.max(0,Math.min(page,pages-1));
  LinearLayout stage=a.stack();stage.setBackground(Cover.of(a.style,a.dp(26),false));a.pad(stage,12,14);content.addView(stage);
  LinearLayout bar=a.row();stage.addView(bar);
  TextView label=a.tx(n+" ứng dụng",15,TEXT,true);label.setShadowLayer(5,0,2,0xdd000000);a.add(bar,label,0,-2,1);
  if(pages>1){
   TextView prev=a.pill("‹",0,()->{page=Math.floorMod(page-1,pages);draw();});prev.setContentDescription("Trang trước");bar.addView(prev);
   TextView progress=a.tx((page+1)+" / "+pages,13,TEXT,true);a.pad(progress,10,4);bar.addView(progress);
   TextView next=a.pill("›",0,()->{page=(page+1)%pages;draw();});next.setContentDescription("Trang sau");bar.addView(next);
  }
  if(n==0){a.gap(stage,10);stage.addView(a.tx("Các app này đã có trong Live Icon.",16,TEXT,true));}
  for(int i=page*8;i<Math.min(page*8+8,n);i+=4){
   a.gap(stage,12);LinearLayout row=a.row();stage.addView(row);
   for(int j=0;j<4;j++){
    LinearLayout cell=a.stack();a.add(row,cell,0,-2,1);cell.setGravity(Gravity.CENTER);
    if(i+j>=n)continue;
    String k=keys.get(i+j);ResolveInfo r=a.byKey(k);if(r==null)continue;
    ImageView icon=new ImageView(a);a.add(cell,icon,-1,a.compact()?54:67,0);
    a.tiles.bind(icon,k,r,a.edits.get(k),a.style,false);
    String name=a.pub.label(r);icon.setContentDescription(name);
    if(choice!=0||names){a.gap(cell,4);TextView t=a.tx(name,12,TEXT,true);a.single(t);t.setShadowLayer(6,0,2,0xdd000000);t.setGravity(Gravity.CENTER);a.add(cell,t,-1,-2,0);}
   }
  }
  a.gap(stage,6);Gleam.add(stage,a.dp(26),true);
  a.gap(content,14);LinearLayout card=a.panel(content);
  String[] titles={slot>=0?"Cập nhật tại chỗ":"Một lần ghim", "Đổi bằng Art+","Từng lối tắt riêng"};
  String[] body={slot>=0?"Giữ nguyên vị trí widget. Các ô theo thứ tự chọn app.":"Mỗi icon mở một app. Widget trong suốt, tối đa 8 app mỗi trang. Icon gốc vẫn còn.",
   "Dùng bộ Cá nhân cho những app đã chọn. Không tạo lối tắt. Các app ngoài nhóm có thể trở về mặc định khi bộ cũ được thay.",
   "Arc lần lượt gửi yêu cầu. Launcher có thể hỏi từng app. Icon gốc vẫn còn."};
  card.addView(a.tx(titles[choice],19,TEXT,true));a.gap(card,6);card.addView(a.info(body[choice]));
  if(choice==0){
   Switch labels=new Switch(a);labels.setText("Hiện tên ứng dụng");labels.setTextSize(15);labels.setTextColor(TEXT);labels.setChecked(names);
   a.add(card,labels,-1,50,0);labels.setOnCheckedChangeListener((v,on)->{names=on;draw();});
  }
  if(skip>0){a.gap(card,8);card.addView(a.tx("Đã bỏ qua "+skip+" app có trong Live Icon.",14,MINT,true));}
  if(unsupported&&choice!=1){a.gap(card,8);card.addView(a.info("Máy chưa cho đọc lối tắt. Arc chỉ kiểm tra được các widget."));}
  a.gap(content,14);content.addView(a.info(choice==1?"Xác nhận cài gói, rồi chọn Arc Studio · Cá nhân trong Art+ nếu cần. Các lối tắt cũ vẫn được giữ.":"Muốn đổi hình trên icon sẵn có? Dùng Icon gốc. Arc không thể tự xóa các icon trên màn hình chính."));
  a.pad(a.nav,15,10);
  TextView go=a.button(a.nav,choice==1?"Áp dụng qua Art+":choice==2?"Bắt đầu ghim":slot>=0?"Cập nhật widget":"Ghim 1 widget",1,this::act);
  go.setEnabled(n>0&&!working);go.setAlpha(go.isEnabled()?1:.48f);
 }
 private void act(){
  if(!active()||working)return;
  if(choice==1){a.actions.chooseScope(picked.apps);return;}
  if(eligible.apps.isEmpty())return;
  if(choice==2){
   series=new PinSequence(a,eligible.apps,()->{series=null;back();});series.begin();return;
  }
  int widget=slot;Publisher p=a.pub;GlassStyle style=a.style;Map<String,Custom> edits=new HashMap<>(a.edits);
  LiveGroup.Layout model=new LiveGroup.Layout(eligible.apps,names);
  int ticket=++request;working=true;draw();
  MainActivity.worker.execute(()->{
   try{
    if(widget>=0){
     if(!LiveGroup.owns(app,widget))throw new IllegalStateException();
     LiveGroup.assign(app,widget,model);
     LiveIcons.Result result=new LiveIcons.Result();
     LiveGroup.update(p,edits,style,result,new int[]{widget});
     if(result.failed!=0)throw new IllegalStateException();
    }
    RemoteViews preview=widget>=0?null:LiveGroup.draw(p,edits,style,-1,model,0);
    a.runOnUiThread(()->{
     if(!active()||ticket!=request)return;working=false;
     if(widget>=0){a.show(4);a.note("Đã cập nhật nhóm.");return;}
     if(PackInstaller.foreground.get()!=a.actions){draw();return;}
     LiveGroup.prefs(app).edit().putString("last_request",model.encode()).apply();
     boolean accepted=LiveGroup.request(a,model,preview);
     if(accepted){a.show(4);a.note("Xác nhận thêm widget trên màn hình chính.");}
     else{draw();new AlertDialog.Builder(a).setTitle("Thêm từ màn hình chính")
      .setMessage("Nhấn giữ vùng trống → Widget → Arc Studio · Nhóm Live Icon. Chạm ô mới để dùng danh sách vừa chọn.")
      .setPositiveButton("Đã hiểu",null).show();}
    });
   }catch(Exception e){a.runOnUiThread(()->{if(active()&&ticket==request){working=false;draw();a.note("Chưa cập nhật được nhóm. Kiểm tra widget đã thêm.");}});}
  });
 }
 void manage(){
  int[] ids=LiveGroup.ids(app);if(ids.length==0){select(-1);return;}
  ArrayList<String> titles=new ArrayList<>();titles.add("Ghim nhóm mới");
  for(int id:ids){
   LiveGroup.Layout group=LiveGroup.get(app,id);
   ArrayList<String> names=new ArrayList<>();
   for(String k:group.apps){if(a.pub.labels.containsKey(k))names.add(a.pub.labels.get(k));if(names.size()==3)break;}
   titles.add(names.isEmpty()?"Chọn app cho widget":String.join(", ",names)+"  ·  "+group.apps.size()+" app");
  }
  new AlertDialog.Builder(a).setTitle("Nhóm Live Icon").setItems(titles.toArray(new String[0]),(d,i)->select(i==0?-1:ids[i-1])).setNegativeButton("Đóng",null).show();
 }
}
