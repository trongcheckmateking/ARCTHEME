package vn.luuly.arcplus;

import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.widget.*;
import android.view.*;
import java.util.*;
import java.util.concurrent.*;
import static vn.luuly.arcplus.Panel.*;

/** Keep existing views and process one latest request on the render worker. */
final class LivePreview {
 private final MainActivity a;
 private final ExecutorService draw=Executors.newSingleThreadExecutor();
 private final ImageView[] slots=new ImageView[4];
 private final ArrayList<ResolveInfo> examples=new ArrayList<>();
 private int offset,material=-1;
 private LinearLayout stage;
 private TextView compare;
 private CompareSheet sheet;
 private boolean before,queued,running;
 private volatile int page;
 private final Runnable schedule=this::render;
 private static final class Item{
  String label;ResolveInfo app;Custom custom;
 }
 LivePreview(MainActivity activity){a=activity;}
 void reset(){offset=0;before=false;}
 void leave(){if(sheet!=null){sheet.close();sheet=null;}page++;a.frame.removeCallbacks(schedule);stage=null;examples.clear();queued=false;Arrays.fill(slots,null);}
 void close(){leave();draw.shutdownNow();}
 void attach(LinearLayout parent){
  leave();before=false;
  if(a.batch.editing)for(String key:a.batch.keys){ResolveInfo r=a.byKey(key);if(r!=null)examples.add(r);}
  else if(a.target!=null)examples.add(a.target);
  if(offset>=examples.size())offset=0;
  stage=a.stack();a.pad(stage,12,a.height()<590?8:13);parent.addView(stage);material=-1;
  LinearLayout cap=a.row();stage.addView(cap);
  compare=a.pill("So sánh",0,()->{
   if(a.draft==null||a.pub==null||draw.isShutdown())return;
   if(sheet!=null)sheet.close();
   sheet=new CompareSheet(a,draw,examples,offset);sheet.show();
  });
  compare.setTextSize(12);a.pad(compare,10,5);compare.setMinHeight(a.dp(36));
  compare.setContentDescription("So sánh trước và sau");
  compare.setOnLongClickListener(v->{setBefore(true);return true;});
  compare.setOnTouchListener((v,e)->{
   int action=e.getActionMasked();
   if(before&&(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL))setBefore(false);
   return false;
  });
  cap.addView(compare);
  a.add(cap,new Space(a),0,1,1);
  if(examples.size()>4){
   TextView next=a.pill("Tiếp  ›",0,()->{offset+=4;if(offset>=examples.size())offset=0;attachAgain(parent);});
   next.setTextSize(12);next.setMinHeight(a.dp(34));cap.addView(next);a.gap(cap,6);
  }
  TextView tone=a.pill(a.bright?"Nền tối":"Nền sáng",0,()->{a.bright=!a.bright;attachAgain(parent);});
  tone.setTextSize(12);tone.setMinHeight(a.dp(34));cap.addView(tone);
  int n=examples.isEmpty()?4:Math.min(4,examples.size()-offset);
  int h=a.height()<590&&!a.split()?66:(n==1?127:n==2?106:a.compact()?77:91);
  LinearLayout row=a.row();row.setMotionEventSplittingEnabled(false);stage.addView(row);a.gap(stage,3);row.setGravity(Gravity.CENTER);
  for(int i=0;i<n;i++){
   if(i>0)a.gap(row,5);
   LinearLayout cell=a.stack();cell.setGravity(Gravity.CENTER);a.add(row,cell,0,-2,1);
   slots[i]=new ImageView(a);slots[i].setScaleType(ImageView.ScaleType.FIT_CENTER);slots[i].setOnTouchListener(new LogoGesture(a));
   a.add(cell,slots[i],-1,h,0);
   if(!examples.isEmpty()&&n>1){
    String name=a.pub.label(examples.get(offset+i));TextView nameView=a.tx(name,11,a.bright?BG:TEXT,true);
    nameView.setGravity(Gravity.CENTER);a.single(nameView);a.add(cell,nameView,-1,17,0);
   }
  }
  Gleam.add(stage,a.dp(26),false);request();
 }
 private void attachAgain(LinearLayout p){p.removeAllViews();attach(p);}
 private void setBefore(boolean on){before=on;compare.setText(on?"Trước khi sửa":"So sánh");request();}
 void request(){
  if(stage==null)return;
  GlassStyle style=before?a.style:a.draft;
  if(style!=null&&style.material!=material){
   material=style.material;
   stage.setBackground(Cover.of(style,a.dp(26),a.bright));
  }
  if(!queued){queued=true;if(!running)a.frame.postOnAnimation(schedule);}
 }
 private void render(){
  if(stage==null||a.isDestroyed()||a.draft==null||running)return;
  queued=false;running=true;
  final int ticket=page;final Publisher pub=a.pub;
  final GlassStyle style=before?a.style:a.draft;
  ArrayList<Item> items=new ArrayList<>();
  for(int i=0;i<slots.length&&slots[i]!=null;i++){
   Item it=new Item();
   if(examples.isEmpty())it.label=MainActivity.demo[i];
   else{
    it.app=examples.get(offset+i);String k=Publisher.component(it.app);
    it.custom=before?a.edits.get(k):a.batch.editing?a.batch.preview(k,a.edits,a.style,a.draft):new Custom(a.source,style);
   }
   items.add(it);
  }
  final GlassStyle global=a.style;
  draw.execute(()->{
   Bitmap[] icons=new Bitmap[items.size()];
   for(int i=0;i<items.size()&&ticket==page;i++){
    Item it=items.get(i);
    try{icons[i]=it.app==null?pub.art.render(it.label,style):pub.icon(it.app,it.custom,global);}
    catch(Exception ex){try{icons[i]=pub.art.background(style);}catch(Exception ignored){}}
   }
   a.runOnUiThread(()->{
    running=false;if(a.isDestroyed()||stage==null)return;
    if(ticket==page)for(int j=0;j<icons.length;j++)slots[j].setImageBitmap(icons[j]);
    if(queued)a.frame.postOnAnimation(schedule);
   });
  });
 }
}
