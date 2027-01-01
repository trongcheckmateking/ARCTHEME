package vn.luuly.arcplus;
import android.app.*;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static vn.luuly.arcplus.Panel.*;

/** Editor chrome remains mounted while the active control group changes. */
final class Studio {
 private final MainActivity a;private final EditLog undo=new EditLog();
 private final String[] parts={"Kiểu","Màu","Kính","Hình"};
 private final String[] names={"Bo góc","Độ đậm nền","Ánh phản chiếu","Cỡ logo","Dịch ngang","Dịch dọc","","Độ nổi","Tán sắc viền","Hướng sáng","Độ dày viền","Bóng logo","Xoay logo","Hướng chuyển màu"};
 private final int[] lo={0,8,30,60,-16,-16,0,0,0,0,0,0,-90,0},hi={9,100,165,120,16,16,11,100,100,360,200,200,90,360};
 private final LivePreview live;
 private LinearLayout box,bar,host;private ScrollView scroll;private ToolIcon back,forward;private TextView save;
 int tab,colorIndex; LogoGesture touching;
 Studio(MainActivity owner){a=owner;live=new LivePreview(owner);}
 void reset(){leave();undo.clear();tab=0;colorIndex=0;live.reset();}
 void leave(){touching=null;live.leave();box=null;host=null;}
 void close(){live.close();}
 void show(){
  boolean same=host!=null&&host.getParent()==a.body&&a.mode==1;
  a.mode=1;a.tiles.leave();
  if(!same)mount();
  refresh(same);
 }
 private void mount(){
  a.prepare();LinearLayout cap=a.row();a.body.addView(cap);
  String title=a.batch.editing?"Chỉnh "+a.batch.keys.size()+" app":a.target==null?(a.gallery.inside()?Themes.name(a.working()):"Chỉnh bộ icon"):a.pub.label(a.target);
  TextView text=a.headline(title);a.adjustSize(text,15,24);a.add(cap,text,0,44,1);
  back=new ToolIcon(a,ToolIcon.BACK,"Hoàn tác",()->step(-1));forward=new ToolIcon(a,ToolIcon.FORWARD,"Làm lại",()->step(1));
  a.add(cap,back,40,40,0);a.gap(cap,6);a.add(cap,forward,40,40,0);a.gap(cap,6);
  cap.addView(a.pill("Đặt lại",0,()->{a.source="";a.draft=a.gallery.inside()?GlassStyle.preset(a.working().material):a.target==null&&!a.batch.editing?GlassStyle.preset(9):a.style;refresh(false);}));
  a.gap(a.body,11);host=a.split()?a.row():a.stack();a.add(a.body,host,-1,0,1);
  LinearLayout left=a.stack(),right=a.stack();
  if(a.split()){a.add(host,left,0,-1,4);a.gap(host,18);a.add(host,right,0,-1,5);}
  else{host.addView(left);a.gap(host,11);a.add(host,right,-1,0,1);}
  LinearLayout stage=a.stack();left.addView(stage);live.attach(stage);
  if(a.batch.editing){
   a.gap(left,7);TextView pick=a.pill("Chọn phần đồng bộ",2,this::fields);
   pick.setContentDescription("Chọn phần đồng bộ cho nhóm");a.add(left,pick,-1,-2,0);maskText=pick;
  }else maskText=null;
  bar=a.row();right.addView(bar);bar.setBackground(a.shape(CARD,21,LINE));a.pad(bar,4,4);
  for(int i=0;i<4;i++){
   final int section=i;TextView t=a.tx(parts[i],14,TEXT,true);t.setGravity(Gravity.CENTER);a.add(bar,t,0,38,1);
   t.setOnClickListener(v->{if(tab!=section){tab=section;refresh(false);Motion.enter(box);}});
  }
  scroll=a.scroller(right);box=a.stack();scroll.addView(box);box.setPadding(0,0,0,a.dp(16));
  a.pad(a.nav,15,10);a.add(a.nav,a.tap("Hủy",0,a::discard),0,-2,1);a.gap(a.nav,9);
  String label=a.batch.editing?"Áp dụng cho "+a.batch.keys.size()+" app":a.target==null?(a.gallery.inside()?"Lưu vào chủ đề":"Lưu kiểu chung"):"Lưu cho app này";
  save=a.tap(label,1,this::commit);a.adjustSize(save,12,15);a.add(a.nav,save,0,-2,2);
 }
 private TextView maskText;
 private void commit(){
  if(a.batch.editing){a.saveBatch();return;}
  if(a.target==null){
   if(a.gallery.inside()){
    a.gallery.store(a.draft);a.show(0);a.note("Đã lưu vào "+Themes.name(a.working())+".");return;
   }
   a.saveGlobal(a.draft);
  }else if(!a.saveOne(a.target,new Custom(a.source,a.draft.encode().equals(a.style.encode())?null:a.draft)))return;
  a.show(a.tab);a.note(a.actions.automatic()?"Đã lưu. Live Icon sẽ đồng bộ các lối tắt.":"Đã lưu. Chọn Áp dụng để đổi icon.");
 }
 private void fields(){
  boolean[] selected=new boolean[Batch.flags.length];
  for(int i=0;i<selected.length;i++)selected[i]=(a.batch.mask&Batch.flags[i])!=0;
  AlertDialog d=new AlertDialog.Builder(a).setTitle("Đồng bộ trong nhóm")
   .setMultiChoiceItems(Batch.labels,selected,(dialog,index,on)->selected[index]=on)
   .setNegativeButton("Hủy",null).setPositiveButton("Xong",null).show();
  d.getButton(-1).setOnClickListener(v->{
   int flags=0;for(int i=0;i<selected.length;i++)if(selected[i])flags|=Batch.flags[i];
   if(flags==0){a.note("Chọn ít nhất một phần.");return;}
   a.batch.mask=flags;d.dismiss();refresh(true);
  });
 }
 private void record(){
  undo.accept(a.source,a.draft,a.batch.editing?a.batch.mask:0);
  back.setEnabled(undo.back());back.setAlpha(undo.back()?1f:.38f);
  forward.setEnabled(undo.forward());forward.setAlpha(undo.forward()?1f:.38f);
  if(maskText!=null)maskText.setText("Đồng bộ  ·  "+Integer.bitCount(a.batch.mask)+"/5 phần    ›");
 }
 private void step(int n){
  EditLog.Record r=undo.move(n);a.draft=r.style;a.source=r.source;if(a.batch.editing)a.batch.mask=r.fields;refresh(true);
 }
 private void refresh(boolean preserveScroll){
  if(box==null)return;
  int y=preserveScroll?scroll.getScrollY():0;
  record();live.request();box.removeAllViews();
  ((TextView)bar.getChildAt(2)).setText(Themes.isGlass(a.draft)?"Kính":"Hiệu ứng");
  for(int i=0;i<4;i++){
   TextView t=(TextView)bar.getChildAt(i);t.setTextColor(i==tab?BG:SUB);t.setBackground(i==tab?a.shape(MINT,18,0):null);
  }
  if(tab==0)presets();
  if(tab==1)colors();
  if(tab==2)glass();
  if(tab==3)shape();
  ScrollView old=scroll;old.post(()->old.scrollTo(0,y));
 }
 private void presets(){
  a.gap(box,12);
  if(a.target!=null){
   String k=Publisher.component(a.target);String match=a.pub.auto.get(k);
   TextView name=a.info(a.source.startsWith("photo_")?"Ảnh riêng":a.source.isEmpty()?(match==null?"Tự ghép từ biểu tượng ứng dụng":"Thư viện   ·   "+a.pub.catalog.labels.get(match)):"Đã chọn   ·   "+a.pub.catalog.labels.get(a.source));
   a.single(name);box.addView(name);a.gap(box,8);
   a.pair(box,"Đổi mẫu",()->{a.mode=2;leave();a.tiles.leave();a.prepare();a.grid(true,"");},"Ảnh riêng",a::photo);
   a.gap(box,8);
   if(a.privacy.enabled())a.pair(box,"Xuất 1 PNG",a.privacy::ask,"Live Icon",a.actions::fromEditor);
   else a.button(box,"Live Icon",0,a.actions::fromEditor);
   if(!a.source.isEmpty()){a.gap(box,6);a.button(box,"Trở về mẫu tự động",0,()->{a.source="";refresh(true);});}
   a.gap(box,10);
  }
  int family=Themes.family(a.draft);
  boolean focused=a.gallery.inside()&&a.target==null&&!a.batch.editing;
  if(focused){
   LinearLayout header=a.row();box.addView(header);
   TextView text=a.tx(Themes.name(a.draft),17,TEXT,true);text.setMaxLines(2);a.adjustSize(text,11,17);
   a.add(header,text,0,47,1);header.addView(a.pill("48 phối màu",2,a::allColors));
  }else{
  LinearLayout title=a.row();box.addView(title);
  TextView heading=a.pill("Tìm chủ đề",0,()->ThemeFinder.open(a,g->{choose(g);if(scroll!=null)scroll.post(()->{if(scroll!=null)scroll.smoothScrollTo(0,0);});}));
  heading.setHorizontallyScrolling(false);a.adjustSize(heading,11,14);a.add(title,heading,0,41,1);a.gap(title,8);
  title.addView(a.pill("48 phối màu",2,a::allColors));a.gap(box,10);
  HorizontalScrollView rail=new HorizontalScrollView(a);rail.setHorizontalScrollBarEnabled(false);box.addView(rail);
  LinearLayout chips=a.row();rail.addView(chips);
  for(int f=0;f<Themes.all.length;f++){
   int id=f;if(id>0)a.gap(chips,6);
   TextView button=a.pill(Themes.all[id].name,f==family?1:0,()->{
    if(id!=Themes.family(a.draft))choose(a.gallery.recent(id));
   });chips.addView(button);
   if(f==family)rail.post(()->rail.scrollTo(Math.max(0,button.getLeft()-a.dp(18)),0));
  }
  }
  a.gap(box,12);
  int columns=family==Themes.GLASS?3:2;
  for(int i=0;i<Themes.size(family)/columns;i++){
   LinearLayout row=a.row();box.addView(row);
   for(int j=0;j<columns;j++){
    int k=Themes.index(family,i*columns+j);boolean selected=a.draft.material==k&&!a.draft.custom();
    GlassStyle g=GlassStyle.preset(k);
    if(j>0)a.gap(row,8);
    LinearLayout tile=a.stack();a.add(row,tile,0,-2,1);a.pad(tile,4,8);
    tile.setBackground(a.shape(selected?TEAL:CARD,18,selected?MINT:LINE));
    ImageView pic=new ImageView(a);a.add(tile,pic,-1,52,0);
    a.tiles.bind(pic,"luuly_gmail",null,null,g,true);
    a.gap(tile,5);TextView name=a.tx(g.title(),12,selected?MINT:TEXT,true);name.setGravity(Gravity.CENTER);a.single(name);a.adjustSize(name,10,12);a.add(tile,name,-1,18,0);
    tile.setContentDescription("Chọn "+g.title());tile.setOnClickListener(v->choose(g));
   }
   a.gap(box,8);
  }
  a.pair(box,"Kiểu đã lưu",a::savedLooks,"Lưu thành kiểu",a::saveLook);
  if(a.target!=null){a.gap(box,9);a.button(box,"Theo kiểu chung, giữ logo",0,()->{a.draft=a.style;refresh(true);});}
  if(a.batch.editing){a.gap(box,12);box.addView(a.info("Logo của từng ứng dụng được giữ nguyên. Bấm Đồng bộ để chọn phần thay đổi."));}
 }
 private void choose(GlassStyle g){
  if(a.batch.editing&&(a.batch.mask&Batch.GLASS)==0){fields();return;}
  GlassStyle prev=a.draft;
  GlassStyle next=Batch.merge(prev,g,Batch.GLASS|Batch.TINT|Batch.LIGHT|Batch.SHAPE);
  a.draft=a.batch.editing?Batch.merge(prev,next,a.batch.mask):next;
  refresh(true);
 }
 void openColors(){tab=1;refresh(false);}
 void previewColor(){live.request();}
 void completeColor(){live.request();record();}
 void rebuild(){refresh(true);}
 void gestureDone(){refresh(true);}
 private void colors(){
  new ColorDesk(a,box,this).mount();
  slider(13);
  a.button(box,"Theo hướng ánh sáng",a.draft.direction<0?2:0,()->{a.draft=a.draft.adjust(13,-1);refresh(true);});
  a.gap(box,9);a.button(box,"Lưu thành kiểu",0,a::saveLook);
 }
 private void glass(){
  if(!Themes.isGlass(a.draft)){
   a.gap(box,11);LinearLayout head=a.row();box.addView(head);
   TextView name=a.tx(Themes.name(a.draft),18,TEXT,true);a.add(head,name,0,-2,1);
   head.addView(a.pill("Khôi phục hiệu ứng",0,()->{
    if(a.batch.editing&&(a.batch.mask&Batch.LIGHT)==0){fields();return;}
    a.draft=Batch.merge(a.draft,GlassStyle.preset(a.draft.material),Batch.LIGHT);refresh(true);
   }));
   a.gap(box,11);for(int i:Themes.controls(Themes.family(a.draft)))slider(i);return;
  }
  a.gap(box,13);LinearLayout r=a.row();box.addView(r);
  int[][] settings={{42,81,135,138,133,36},{74,98,172,162,149,55},{85,48,63,74,87,8}};
  String[] labels={"Trong veo","Nổi sâu","Mờ dịu"};
  for(int j=0;j<3;j++){
   int n=j;if(n>0)a.gap(r,5);
   TextView preset=a.pill(labels[j],0,()->{
    int i=0;GlassStyle g=a.draft;
    for(int k:new int[]{1,7,10,11,2,8})g=g.adjust(k,settings[n][i++]);
    if(a.batch.editing&&(a.batch.mask&(Batch.GLASS|Batch.LIGHT))==0){fields();return;}
    a.draft=a.batch.editing?Batch.merge(a.draft,g,a.batch.mask):g;refresh(true);
   });a.pad(preset,5,6);a.adjustSize(preset,10,14);a.add(r,preset,0,43,1);
  }
  a.gap(box,13);
  for(int i:new int[]{1,7,10,11,8,2,9})slider(i);
 }
 private void shape(){
  a.gap(box,14);boolean sticker=Themes.family(a.draft)==Themes.STICKER;
  if(sticker)box.addView(a.info("Viền Sticker ôm theo logo. Vào Hiệu ứng để chỉnh bề rộng viền."));
  else{
  LinearLayout row=a.row();box.addView(row);
  for(int i=0;i<3;i++){
   int n=new int[]{0,4,9}[i];if(i>0)a.gap(row,7);
   a.add(row,a.pill(new String[]{"Vuông bo","Mềm","Tròn"}[i],a.draft.curve==n?2:0,()->{a.draft=a.draft.adjust(0,n);refresh(true);}),0,-2,1);
  }
  }
  a.gap(box,14);
  if(a.batch.editing&&(a.batch.mask&Batch.LAYOUT)==0){
   a.button(box,"Bật đồng bộ vị trí, cỡ và góc",2,()->{a.batch.mask|=Batch.LAYOUT;refresh(true);});a.gap(box,7);
  }
  if(!a.batch.editing||(a.batch.mask&Batch.LAYOUT)!=0){
   box.addView(a.info("Kéo logo trên bản xem trước để di chuyển. Dùng hai ngón để đổi cỡ và xoay."));a.gap(box,13);
  }
  if(!sticker)slider(0);
  for(int n:new int[]{3,12,4,5})slider(n);
  a.button(box,"Đưa logo về giữa",0,()->{a.draft=a.draft.adjust(4,0).adjust(5,0).adjust(12,0);refresh(true);});
 }
 private void slider(int idx){
  LinearLayout line=a.row();box.addView(line);String suffix=idx==0?" / 9":idx==9||idx==12||idx==13?"°":idx==4||idx==5?" px":"%";
  int n=a.draft.values()[idx];if(n<0&&idx==13)n=a.draft.angle;
  String label=Themes.label(a.draft,idx,names[idx]);a.add(line,a.tx(label,14,TEXT,true),0,-2,1);TextView value=a.tx(n+suffix,14,MINT,true);line.addView(value);
  SeekBar bar=new SeekBar(a);bar.setMax(hi[idx]-lo[idx]);bar.setProgress(n-lo[idx]);bar.setContentDescription(label);a.add(box,bar,-1,43,0);
  int bit=idx==0?Batch.SHAPE:idx==3||idx==4||idx==5||idx==12?Batch.LAYOUT:idx==1||idx==13?Batch.GLASS:Batch.LIGHT;
  if(a.batch.editing&&(a.batch.mask&bit)==0){bar.setEnabled(false);value.setText("Giữ riêng");value.setTextColor(SUB);}
  bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   boolean tracking;
   public void onStartTrackingTouch(SeekBar s){tracking=true;}
   public void onStopTrackingTouch(SeekBar s){tracking=false;record();}
   public void onProgressChanged(SeekBar s,int v,boolean user){
    if(!user||a.draft==null||!s.isEnabled())return;
    a.draft=a.draft.adjust(idx,v+lo[idx]);value.setText((v+lo[idx])+suffix);live.request();if(!tracking)record();
   }
  });
 }
}
