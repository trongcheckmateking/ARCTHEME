package vn.luuly.arcplus;

import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.util.*;
import static vn.luuly.arcplus.Panel.*;

/** Browsing a collection is a draft. The launcher and persisted look change only after a save. */
final class Gallery {
 // Presentation order stays separate from the public identifiers used by installed APKs.
 static final int[] ORDER=order();
 private static int[] order(){
  int[] out=new int[Themes.all.length];int at=0;out[at++]=Themes.GLASS;
  for(int i=0;i<4;i++)for(int j=0;j<3;j++)out[at++]=Atlas.NONLA+j*4+i;
  for(int i=0;i<4;i++)for(int j=0;j<6;j++)out[at++]=Atlas.ASTRONAUT+j*4+i;
  for(int i=0;i<4;i++){
   out[at++]=Atlas.BITCASTLE+i;out[at++]=Atlas.JELLYFISH+i;
   out[at++]=Atlas.BOT+i;out[at++]=Atlas.SPRING+i;
  }
  for(int i=0;i<Atlas.BOBA-Atlas.SHIBA;i++){
   out[at++]=Atlas.SHIBA+i;out[at++]=Atlas.BOBA+i;out[at++]=Atlas.WYRM+i;
  }
  for(int i=0;i<Atlas.STAINED-Atlas.CLOISON;i++){
   out[at++]=Atlas.CLOISON+i;out[at++]=Atlas.STAINED+i;
  }
  for(int i=Atlas.COTTON;i<Atlas.CLOISON;i++)out[at++]=i;
  for(int i=1;i<Atlas.COTTON;i++)out[at++]=i;
  return out;
 }
 final MainActivity a;
 private int filter,scroll,step,section=-1;
 private boolean own,bright,compare,directPick;
 private GlassStyle preview;
 private final String[] names={"Tất cả","Tối","Sáng","Yêu thích"};
 final LogoSampler sampler;
 Gallery(MainActivity host){a=host;sampler=new LogoSampler(host);}
 private boolean liked(int k){return a.prefs.getBoolean("star."+k,false);}
 private void flip(int k){a.prefs.edit().putBoolean("star."+k,!liked(k)).apply();}
 void state(Bundle b){
  sampler.save(b);
  b.putInt("catalogFilter",filter);b.putInt("section41",section);b.putInt("catalogY",scroll);
  if(preview!=null){
   b.putBoolean("compare42",compare);b.putBoolean("direct42",directPick);
   b.putInt("variants42",variants==null?variantsScroll:variants.getScrollY());
   b.putString("testStyle",preview.encode());b.putBoolean("ownPreview",own);b.putBoolean("white",bright);b.putInt("startApp",step);
  }
 }
 void restore(Bundle b){
  sampler.restore(b);
  if(b==null)return;
  section=b.getInt("section41",-1);filter=b.getInt("catalogFilter",0);scroll=b.getInt("catalogY",0);
  if(b.containsKey("testStyle")){
   compare=b.getBoolean("compare42");directPick=b.getBoolean("direct42");variantsScroll=b.getInt("variants42");
   preview=GlassStyle.decode(b.getString("testStyle"));own=b.getBoolean("ownPreview");bright=b.getBoolean("white");step=b.getInt("startApp",0);
  }
 }
 boolean inside(){return preview!=null;}
 GlassStyle look(){return preview;}
 boolean pending(){return inside()&&!same(a.style,preview);}
 boolean returnFromPick(){boolean direct=directPick;finishPick();return direct;}
 void finishPick(){directPick=false;}
 void detach(){
  if(variants!=null){variantsScroll=variants.getScrollY();variants=null;}
 }
 private String personal(int k){return "theme.studio."+k;}
 void store(GlassStyle edited){
  a.prefs.edit().putString(personal(Themes.family(edited)),edited.encode()).apply();
  preview=edited;variantsScroll=0;
 }
 void crumb(){
  a.gap(a.body,7);
  TextView t=a.pill("‹   "+Themes.name(preview)+"   /   "+preview.title(),2,()->a.show(0));
  t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);t.setContentDescription("Về chủ đề "+Themes.name(preview));
  t.setHorizontallyScrolling(false);a.adjustSize(t,11,14);a.add(a.body,t,-1,48,0);
 }
 void apply(){
  if(!a.actions.usePersonal())return;
  if(!pending()){a.show(4);return;}
  final GlassStyle chosen=preview;
  new android.app.AlertDialog.Builder(a).setTitle("Chọn kiểu chung")
   .setMessage("Dùng "+Themes.name(chosen)+" · "+chosen.title()+" cho các app chưa chỉnh riêng? Giữ kiểu chung nếu chỉ muốn áp dụng những app hoặc nhóm đã lưu.")
   .setPositiveButton("Dùng kiểu này",(d,w)->{a.saveGlobal(chosen);a.show(4);})
   .setNeutralButton("Giữ kiểu chung",(d,w)->a.show(4))
   .setNegativeButton("Hủy",null).show();
 }
 private void select(){
  directPick=true;a.tab=1;a.query="";a.filter=0;a.topItem=0;a.batch.clear();
  a.batch.enter();a.batch.mask|=Batch.GLASS;a.show(1);
 }
 private String code(int k){return "theme.last."+k;}
 void record(GlassStyle old,GlassStyle next){
  a.prefs.edit().putString(code(Themes.family(old)),old.encode()).putString(code(Themes.family(next)),next.encode()).apply();
 }
 GlassStyle recent(int k){
  if(a.prefs.contains(personal(k))){
   GlassStyle g=GlassStyle.decode(a.prefs.getString(personal(k),""));if(Themes.family(g)==k)return g;
  }
  if(Themes.family(a.style)==k)return a.style;
  if(a.prefs.contains(code(k))){
   GlassStyle g=GlassStyle.decode(a.prefs.getString(code(k),""));if(Themes.family(g)==k)return g;
  }
  return GlassStyle.preset(Themes.first(k));
 }
 private static boolean same(GlassStyle one,GlassStyle two){return one.encode().equals(two.encode());}
 void back(){preview=null;variants=null;variantsScroll=0;compare=directPick=false;a.show(0);}
 void home(){
  LinearLayout head=a.row();a.body.addView(head);
  ImageView logo=a.glyph(R.drawable.arc_badge,MINT);logo.clearColorFilter();a.add(head,logo,36,36,0);a.gap(head,8);
  TextView title=a.headline("Arc Studio");title.setHorizontallyScrolling(false);a.adjustSize(title,14,29);a.add(head,title,0,46,1);
  a.add(head,new ToolIcon(a,ToolIcon.SEARCH,"Tìm chủ đề",()->ThemeFinder.open(a,this::open)),48,48,0);a.gap(head,7);
  a.add(head,new ToolIcon(a,ToolIcon.BOOK,"Kiểu đã lưu",a::savedLooks),48,48,0);a.gap(head,7);
  a.add(head,new ToolIcon(a,ToolIcon.SETTINGS,"Hiển thị trong Arc",a::preferences),48,48,0);
  a.gap(a.body,13);ScrollView panel=a.scroller(a.body);LinearLayout page=a.stack();panel.addView(page);
  boolean featured=filter==0&&section<0;
  if(featured){hero(page);a.gap(page,20);}
  LinearLayout label=a.row();page.addView(label);
  LinearLayout summary=a.stack();a.add(label,summary,0,-2,1);
  TextView h=a.tx(section<0?"Chủ đề":Atlas.sections[section],21,TEXT,true);
  a.adjustSize(h,13,21);a.add(summary,h,-1,28,0);
  TextView total=a.tx("",13,SUB,false);a.adjustSize(total,10,13);a.add(summary,total,-1,22,0);
  sampler.header(label);
  a.gap(page,10);
  LinearLayout filters=a.row();page.addView(filters);
  for(int j=0;j<names.length;j++){
   int n=j;if(j>0)a.gap(filters,6);
   TextView t=a.pill(names[n],filter==n?1:0,()->{filter=n;if(n==0)section=-1;scroll=0;a.show(0);});a.pad(t,3,5);
   a.adjustSize(t,10,14);t.setHorizontallyScrolling(false);t.setSelected(filter==n);a.add(filters,t,0,48,n==3?13:n==0?10:8);
  }
  a.gap(page,7);
  HorizontalScrollView rail=new HorizontalScrollView(a);rail.setHorizontalScrollBarEnabled(false);page.addView(rail);
  LinearLayout tags=a.row();rail.addView(tags);
  for(int j=0;j<Atlas.sections.length;j++){
   // Keep stable category IDs while placing local styles next to the new releases.
   final int ix=Atlas.navigation[j];
   boolean picked=ix==section;
   if(j>0)a.gap(tags,6);
   TextView tag=a.pill(Atlas.sections[ix],picked?2:0,()->{section=section==ix?-1:ix;scroll=0;a.show(0);});
   tag.setTextSize(13);a.pad(tag,13,5);tag.setMinHeight(a.dp(48));tags.addView(tag);tag.setSelected(picked);
   tag.setContentDescription("Lọc "+Atlas.sections[ix]);
   if(picked)rail.post(()->rail.scrollTo(Math.max(0,tag.getLeft()-a.dp(12)),0));
  }
  a.gap(page,12);
  ArrayList<Thumbnail> thumbnails=new ArrayList<>();
  int count=0,styleCount=0,cols=a.width()>730?4:a.width()>540?3:2;
  LinearLayout row=null;
  for(int k:ORDER){
   if(featured&&k==Themes.family(a.style)){styleCount+=Themes.size(k);continue;}
   if(!Atlas.in(k,section))continue;
   if(filter==3&&!liked(k))continue;
   GlassStyle look=recent(k);
   if(filter==1&&look.pale()||filter==2&&!look.pale()){
    int id=Themes.featured(k,filter);if(id<0)continue;look=GlassStyle.preset(id);
   }
   if(count%cols==0){row=a.row();page.addView(row);}
   else a.gap(row,10);
   card(row,panel,k,look,thumbnails);count++;styleCount+=Themes.size(k);
   if(count%cols==0)a.gap(page,11);
  }
  total.setText((count+(featured?1:0))+" bộ  ·  "+styleCount+" kiểu");
  if(count==0){
   LinearLayout box=a.panel(page);box.addView(a.tx(filter==3?"Chưa có chủ đề yêu thích":"Chưa có kiểu phù hợp",16,TEXT,true));
   a.gap(box,8);box.addView(a.info(filter==3?"Chạm trái tim cạnh tên một bộ để giữ ở đây.":"Thử đổi nhóm hoặc xem cả hai tông sáng và tối."));
   a.gap(box,11);a.button(box,"Xem tất cả",2,()->{filter=0;section=-1;scroll=0;a.show(0);});
  }
  while(count%cols!=0){a.gap(row,10);a.add(row,new Space(a),0,1,1);count++;}
  a.gap(page,14);
  int offset=scroll;
  Runnable update=()->{
   if(!panel.isAttachedToWindow()||panel.getHeight()<=0||a.mode!=0||a.tab!=0)return;
   int top=panel.getScrollY()-a.dp(180),bottom=panel.getScrollY()+panel.getHeight()+a.dp(180);
   for(Thumbnail thumb:thumbnails)thumb.display(thumb.row.getBottom()>=top&&thumb.row.getTop()<=bottom);
  };
  panel.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->update.run());
  panel.post(()->{panel.scrollTo(0,offset);update.run();});
  panel.setOnScrollChangeListener((v,x,y,ox,oy)->{if(v.isAttachedToWindow()&&a.mode==0&&a.tab==0){scroll=y;update.run();}});
 }
 private void hero(LinearLayout root){
  GlassStyle g=a.style;int k=Themes.family(g);
  LinearLayout group=a.stack();root.addView(group);a.pad(group,a.compact()?14:18,16);
  group.setBackground(Cover.of(g,a.dp(27),false));
  group.setContentDescription("Xem bộ "+Themes.name(g));group.setFocusable(true);
  group.setOnClickListener(v->open(g));
  LinearLayout top=a.row();group.addView(top);
  LinearLayout title=a.stack();a.add(top,title,0,-2,1);
  TextView kicker=a.tx("KIỂU CHUNG",11,0xffcce5ff,true);kicker.setLetterSpacing(.12f);
  title.addView(kicker);a.gap(title,3);
  TextView header=a.headline(Themes.name(g));header.setShadowLayer(6,0,2,0x60000000);
  header.setHorizontallyScrolling(false);a.adjustSize(header,15,30);a.add(title,header,-1,38,0);
  a.add(top,heart(k,null),48,48,0);
  a.gap(group,11);
  LinearLayout strip=a.row();group.addView(strip);
  a.samples(strip,g,a.compact()?68:82,4);a.gap(group,13);
  LinearLayout bottom=a.row();group.addView(bottom);
  TextView sub=a.tx(g.title()+"   ·   "+Themes.size(k)+" kiểu",14,TEXT,true);
  a.single(sub);sub.setHorizontallyScrolling(false);a.adjustSize(sub,10,14);a.add(bottom,sub,0,34,1);
  TextView open=a.tx("Mở chủ đề  ›",14,BG,true);a.pad(open,15,9);open.setBackground(a.shape(MINT,24,0));
  bottom.addView(open);
  if(Themes.isGlass(g))Gleam.add(group,a.dp(27),true);
 }
 private ToolIcon heart(int k,Runnable removed){
  String label=Themes.all[k].name;
  ToolIcon button=new ToolIcon(a,ToolIcon.HEART,label,()->{});
  button.heart(liked(k),label);
  button.setOnClickListener(v->{
   flip(k);button.heart(liked(k),label);
   if(removed!=null&&filter==3&&!liked(k))removed.run();
  });
  return button;
 }
 void open(GlassStyle g){preview=g;step=variantsScroll=0;variants=null;bright=own=compare=directPick=false;a.show(0);}
 // Only schedule bitmaps for rows that are visible or about to enter the viewport.
 private final class Thumbnail{
  final View row;final GlassStyle style;final ImageView[] slots=new ImageView[3];boolean showing;
  Thumbnail(LinearLayout strip,View row,GlassStyle g){
   this.row=row;style=g;
   for(int j=0;j<3;j++)slots[j]=a.icon(strip,a.compact()?42:52);
  }
  void display(boolean show){
   if(show==showing)return;showing=show;
   for(int j=0;j<3;j++){
    ImageView v=slots[j];
    if(show){
     String mark=sampler.key(j);v.setContentDescription(a.pub.catalog.labels.get(mark));
     a.tiles.bind(v,mark,null,null,style,true);
    }
    else{a.tiles.cancel(v);v.setImageDrawable(null);v.setTag(null);}
   }
  }
 }
 private void card(LinearLayout row,ScrollView panel,int k,GlassStyle g,List<Thumbnail> thumbnails){
  boolean active=Themes.family(a.style)==k;
  LinearLayout tile=a.stack();a.add(row,tile,0,-2,1);a.pad(tile,6,6);
  tile.setBackground(a.shape(active?0xff0a211f:CARD,21,active?MINT:LINE));
  LinearLayout strip=a.row();tile.addView(strip);a.pad(strip,4,13);
  strip.setBackground(Cover.of(g,a.dp(16),false));
  thumbnails.add(new Thumbnail(strip,row,g));
  a.gap(tile,4);LinearLayout caption=a.row();tile.addView(caption);a.gap(caption,6);
  LinearLayout name=a.stack();a.add(caption,name,0,-2,1);
  TextView title=a.tx(Themes.all[k].name,16,active?MINT:TEXT,true);title.setMaxLines(2);title.setHorizontallyScrolling(false);a.adjustSize(title,10,16);a.add(name,title,-1,a.compact()?37:31,0);
  TextView sub=a.tx(Themes.size(k)+" kiểu",12,SUB,false);a.single(sub);a.add(name,sub,-1,18,0);
  a.add(caption,heart(k,()->{scroll=panel.getScrollY();a.show(0);}),48,48,0);
  tile.setFocusable(true);tile.setContentDescription("Xem bộ "+Themes.all[k].name);
  tile.setOnClickListener(v->{scroll=panel.getScrollY();open(g);});
 }

 private int variantsScroll;
 private ScrollView variants;
 private TextView action(LinearLayout line,String name,int style,int weight,Runnable act){
  TextView t=a.pill(name,style,act);a.pad(t,2,4);t.setHorizontallyScrolling(false);
  a.adjustSize(t,10,a.compact()?13:14);a.add(line,t,0,48,weight);return t;
 }
 private void drawPreview(LinearLayout stage){
  a.pad(stage,10,12);stage.setBackground(Cover.of(preview,a.dp(25),bright));
  LinearLayout controls=a.row();stage.addView(controls);
  action(controls,own?"Xem mẫu":"App trên máy",0,13,()->{own=!own;step=0;detail();});
  a.gap(controls,6);
  action(controls,compare?"Xem đủ":"So sánh",compare?1:0,10,()->{compare=!compare;step=0;detail();}).setSelected(compare);
  a.gap(controls,6);action(controls,bright?"Nền tối":"Nền sáng",0,10,()->{bright=!bright;detail();});
  int h=a.height()<745||a.compact()?51:65;
  if(step>=a.pub.installed.size())step=0;
  if(own&&a.pub.installed.isEmpty()){a.gap(stage,10);stage.addView(a.tx("Chưa tìm thấy ứng dụng.",14,bright?BG:TEXT,false));return;}
  for(int i=0;i<2;i++){
   int offset=compare?0:i*4;
   if(own&&step+offset>=a.pub.installed.size())break;
   GlassStyle g=compare&&i==0?a.style:preview;
   a.gap(stage,compare?6:11);
   if(compare){
    String caption=(i==0?"Chung":"Đang thử")+"   ·   "+Themes.name(g)+"   /   "+g.title();
    TextView t=a.tx(caption,13,bright?BG:TEXT,true);a.single(t);t.setHorizontallyScrolling(false);
    a.adjustSize(t,10,13);a.add(stage,t,-1,23,0);a.gap(stage,2);
   }
   LinearLayout row=a.row();stage.addView(row);
   for(int j=offset;j<offset+4;j++){
    LinearLayout unit=a.stack();a.add(row,unit,0,-2,1);
    if(own&&step+j>=a.pub.installed.size())continue;
    ImageView iv=new ImageView(a);a.add(unit,iv,-1,h,0);
    String name;
    if(own){
     ResolveInfo info=a.pub.installed.get(step+j);String key=Publisher.component(info);
     Custom old=a.edits.get(key);name=a.pub.label(info);
     a.tiles.bind(iv,key,info,old,g,false);
     if(old!=null&&old.own!=null)name+=" •";
    }else{
     String key=sampler.key(j);name=a.pub.catalog.labels.get(key);
     a.tiles.bind(iv,key,null,null,g,true);
    }
    iv.setContentDescription(name);
    if(!compare){
     TextView label=a.tx(name,11,bright?BG:TEXT,true);label.setGravity(Gravity.CENTER);a.single(label);
     if(!bright)label.setShadowLayer(4,0,2,0xaa050810);a.add(unit,label,-1,16,0);
    }
   }
  }
  int per=compare?4:8;
  if(own&&a.pub.installed.size()>per){
   a.gap(stage,5);LinearLayout footer=a.row();stage.addView(footer);
   TextView range=a.tx((step+1)+" – "+Math.min(step+per,a.pub.installed.size())+"   /   "+a.pub.installed.size(),13,bright?BG:TEXT,true);
   a.gap(footer,8);a.add(footer,range,0,37,2);
   action(footer,"Tiếp  ›",0,1,()->{step+=per;if(step>=a.pub.installed.size())step=0;detail();});
  }
 }
 private void workspaceTools(LinearLayout left){
  LinearLayout stage=a.stack();left.addView(stage);drawPreview(stage);
  a.gap(left,10);LinearLayout tools=a.row();left.addView(tools);
  action(tools,"Tùy chỉnh",2,11,()->a.startEditor(null));a.gap(tools,6);
  action(tools,"Pha màu",0,10,()->{a.startEditor(null);a.studio.openColors();});a.gap(tools,6);
  action(tools,"Chỉnh nhóm",0,12,this::select);
  a.gap(left,9);
  a.button(left,"Tạo APK riêng",1,()->a.actions.openPack(preview));
  a.gap(left,8);LinearLayout save=a.row();left.addView(save);
  if(a.prefs.contains("previous")){
   a.add(save,new ToolIcon(a,ToolIcon.BACK,"Hoàn tác kiểu chung",()->{
    GlassStyle prev=GlassStyle.decode(a.prefs.getString("previous",""));
    a.saveGlobal(prev);preview=prev;variantsScroll=0;variants=null;detail();
   }),48,48,0);a.gap(save,8);
  }
  if(pending())action(save,"Dùng làm kiểu chung",2,1,()->{
   a.saveGlobal(preview);detail();a.note("Đã lưu kiểu chung. Chọn Áp dụng để đổi icon trên máy.");
  });
  else action(save,"Chọn cách áp dụng  ›",0,1,this::apply);
 }
 void detail(){
  if(preview==null){a.show(0);return;}
  detach();
  a.mode=4;a.tiles.leave();a.prepare();a.navigation();
  int k=Themes.family(preview);Themes.Set family=Themes.all[k];
  LinearLayout title=a.row();a.body.addView(title);
  TextView back=a.pill("‹",0,this::back);back.setTextSize(26);back.setContentDescription("Về chủ đề");a.pad(back,5,0);a.add(title,back,48,48,0);
  a.gap(title,12);LinearLayout names=a.stack();a.add(title,names,0,-2,1);
  TextView heading=a.headline(family.name);heading.setHorizontallyScrolling(false);a.adjustSize(heading,13,24);a.add(names,heading,-1,31,0);
  TextView sub=a.tx(preview.title()+(pending()?"   ·   Đang thử":"   ·   Kiểu chung"),13,pending()?SUB:MINT,false);a.single(sub);a.adjustSize(sub,10,13);a.add(names,sub,-1,19,0);
  a.add(title,heart(k,null),48,48,0);
  a.gap(a.body,13);
  int available=a.frame.getHeight()-a.frame.getPaddingTop()-a.frame.getPaddingBottom();
  int minimum=(own?795:737)+(a.compact()?22:0);
  boolean shortWindow=a.height()<minimum||available>0&&available<a.dp(minimum);
  LinearLayout root=shortWindow&&!a.split()?a.page():a.body;
  LinearLayout host=a.split()?a.row():a.stack();a.add(root,host,-1,root==a.body?0:-2,root==a.body?1:0);
  LinearLayout left=a.stack();
  if(a.split()){
   ScrollView tools=new ScrollView(a);tools.setVerticalScrollBarEnabled(false);tools.addView(left);
   a.add(host,tools,0,-1,1);a.gap(host,14);
  }else host.addView(left);
  workspaceTools(left);
  if(!a.split())a.gap(host,10);
  variants=new ScrollView(a);variants.setVerticalScrollBarEnabled(false);
  if(a.split())a.add(host,variants,0,-1,1);
  else a.add(host,variants,-1,root==a.body?0:-2,root==a.body?1:0);
  LinearLayout page=a.stack();variants.addView(page);
  if(own&&!a.edits.isEmpty()){page.addView(a.info("Dấu • chỉ app đang giữ kiểu riêng."));a.gap(page,6);}
  LinearLayout row=a.row();page.addView(row);
  a.add(row,a.tx("Chọn kiểu",18,TEXT,true),0,45,1);
  GlassStyle memory=recent(k);
  if(a.prefs.contains(personal(k))||!same(memory,GlassStyle.preset(memory.material))){
   TextView last=a.pill("Bản đã chỉnh",same(memory,preview)?2:0,()->{preview=memory;detail();});row.addView(last);
  }
  if(Themes.family(a.style)==k&&!same(a.style,memory)&&pending()&&!same(a.style,GlassStyle.preset(a.style.material))){
   TextView restore=a.pill("Xem lại kiểu chung",0,()->{preview=a.style;detail();});a.add(page,restore,-1,48,0);a.gap(page,8);
  }
  for(int i=0;i<Themes.size(k);i+=2){
   LinearLayout r=a.row();page.addView(r);
   for(int j=i;j<i+2;j++){
    GlassStyle g=GlassStyle.preset(Themes.index(k,j));boolean selected=same(g,preview);
    if(j>i)a.gap(r,9);
    LinearLayout item=a.stack();a.add(r,item,0,-2,1);a.pad(item,7,8);
    item.setBackground(a.shape(selected?TEAL:CARD,18,selected?MINT:LINE));
    LinearLayout art=a.row();item.addView(art);a.samples(art,g,a.compact()?37:47,3);a.gap(item,6);
    LinearLayout text=a.row();item.addView(text);a.gap(text,3);
    TextView name=a.tx(g.title(),14,selected?MINT:TEXT,true);a.adjustSize(name,10,14);a.single(name);name.setHorizontallyScrolling(false);a.add(text,name,0,21,1);
    if(selected)a.add(text,a.glyph(R.drawable.nav_done,MINT),17,17,0);
    item.setSelected(selected);item.setContentDescription("Thử "+g.title());
    item.setOnClickListener(v->{preview=g;detail();});
   }
   a.gap(page,10);
  }
  ScrollView old=variants;int y=variantsScroll;old.post(()->old.scrollTo(0,y));
 }
}
