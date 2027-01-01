package vn.luuly.arcplus;

import android.app.AlertDialog;
import android.content.pm.ResolveInfo;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import static vn.luuly.arcplus.Panel.*;

/** Two renders per selected icon. Scrubbing clips those bitmaps without touching the editor. */
final class CompareSheet {
 private final MainActivity a;
 private final AlertDialog dialog;
 private final ArrayList<ResolveInfo> apps;
 private final int count;
 private final ExecutorService worker;
 private final GlassStyle draft,active;
 private final Split view;
 private final TextView title;
 private int index;
 private volatile int request;
 private boolean bright;
 private static final String[] names={"Zalo","ChatGPT","MoMo","YouTube"};

 CompareSheet(MainActivity a,ExecutorService pool,List<ResolveInfo> choices,int start){
  this.a=a;worker=pool;apps=new ArrayList<>(choices);active=a.style;draft=a.draft;
  count=apps.isEmpty()?MainActivity.demo.length:apps.size();index=Math.max(0,Math.min(count-1,start));
  LinearLayout root=a.stack();a.pad(root,15,14);root.setBackground(a.shape(CARD,25,LINE));
  ScrollView scroll=new ScrollView(a);scroll.addView(root);
  dialog=new AlertDialog.Builder(a).setView(scroll).create();
  LinearLayout top=a.row();root.addView(top);
  title=a.tx("",17,TEXT,true);a.single(title);a.add(top,title,0,-2,1);
  TextView tone=a.pill("Nền sáng",2,this::toggle);a.pad(tone,12,6);tone.setTextSize(13);top.addView(tone);
  bright=a.bright;tone.setText(bright?"Nền tối":"Nền sáng");
  tone.setOnClickListener(v->{toggle();tone.setText(bright?"Nền tối":"Nền sáng");});
  a.gap(root,10);view=new Split(a);a.add(root,view,-1,Math.min(286,Math.max(120,a.height()-258)),0);
  view.background(bright);
  LinearLayout label=a.row();root.addView(label);a.gap(root,2);
  TextView left=a.tx("Đang dùng",13,SUB,true),right=a.tx("Bản chỉnh",13,MINT,true);
  a.add(label,left,0,34,1);label.addView(right);
  SeekBar slider=new SeekBar(a);slider.setMax(100);slider.setProgress(50);slider.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
  slider.setContentDescription("So sánh hai kiểu icon");a.add(root,slider,-1,38,0);
  slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int pos,boolean user){view.split(pos);}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){}
  });
  view.slider=slider;left.setOnClickListener(v->slider.setProgress(100));right.setOnClickListener(v->slider.setProgress(0));
  a.gap(root,5);LinearLayout nav=a.row();root.addView(nav);
  if(count>1){
   for(int side:new int[]{-1,1}){
    TextView next=a.pill(side<0?"‹":"›",0,()->{index=(index+side+count)%count;paint();});
    next.setTextSize(24);next.setContentDescription(side<0?"Icon trước":"Icon tiếp theo");a.pad(next,4,1);
    a.add(nav,next,49,46,0);a.gap(nav,8);
   }
  }
  TextView close=a.pill("Đóng",1,dialog::dismiss);a.add(nav,close,0,46,1);
  dialog.setOnDismissListener(d->request++);
 }
 void show(){
  dialog.show();Window w=dialog.getWindow();
  if(w!=null){w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
   w.setLayout(Math.min(a.dp(460),a.getResources().getDisplayMetrics().widthPixels-a.dp(20)),WindowManager.LayoutParams.WRAP_CONTENT);}
  paint();
 }
 private void toggle(){bright=!bright;view.background(bright);}
 private void paint(){
  final int seq=++request,slot=index;Publisher pub=a.pub;
  ResolveInfo app=apps.isEmpty()?null:apps.get(slot);
  String label=app==null?names[slot]:pub.label(app);
  String key=app==null?"":Publisher.component(app);
  Custom old=a.edits.get(key);
  Custom changed=a.batch.editing?a.batch.preview(key,a.edits,active,draft):new Custom(a.source,draft);
  title.setText((count>1?(slot+1)+"/"+count+"   ":"")+label);
  view.setContentDescription("So sánh "+label);view.pair(null,null);
  worker.execute(()->{
   if(seq!=request)return;
   try{
    Bitmap first=app==null?pub.art.render(MainActivity.demo[slot],active):pub.icon(app,old,active);
    if(seq!=request)return;
    Bitmap second=app==null?pub.art.render(MainActivity.demo[slot],draft):pub.icon(app,changed,active);
    a.runOnUiThread(()->{if(valid(seq))view.pair(first,second);});
   }catch(Exception e){a.runOnUiThread(()->{if(valid(seq))title.setText("Chưa tải được icon");});}
  });
 }
 private boolean valid(int seq){return seq==request&&!a.isDestroyed()&&dialog.isShowing();}
 void close(){if(dialog.isShowing())dialog.dismiss();}

 static final class Split extends View {
  private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  private final RectF rect=new RectF();
  private Bitmap original,edited;
  private final float dp;
  private int percent=50;
  SeekBar slider;
  Split(MainActivity a){super(a);dp=a.getResources().getDisplayMetrics().density;setClickable(true);}
  void pair(Bitmap old,Bitmap next){original=old;edited=next;invalidate();}
  void background(boolean light){
   setBackground(((Panel)getContext()).shape(light?0xffe5eaf3:0xff05080f,21,LINE));invalidate();
  }
  void split(int value){percent=Math.max(0,Math.min(100,value));invalidate();}
  @Override public boolean performClick(){super.performClick();return true;}
  @Override public boolean onTouchEvent(MotionEvent e){
   int action=e.getActionMasked();
   if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_UP)getParent().requestDisallowInterceptTouchEvent(false);
   if(action==MotionEvent.ACTION_CANCEL)return true;
   if(action==MotionEvent.ACTION_DOWN)getParent().requestDisallowInterceptTouchEvent(true);
   if(action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_DOWN){
    slider.setProgress(Math.round(100*e.getX()/Math.max(getWidth(),1)));if(action==MotionEvent.ACTION_UP)performClick();
   }
   return true;
  }
  @Override protected void onDraw(Canvas c){
   if(original==null||edited==null)return;
   int w=getWidth(),h=getHeight(),x=Math.round(w*percent/100f);
   float side=Math.min(w,h)*.88f;
   rect.set((w-side)/2,(h-side)/2,(w+side)/2,(h+side)/2);
   pen.setAlpha(255);
   int st=c.save();c.clipRect(0,0,x,h);c.drawBitmap(original,null,rect,pen);c.restoreToCount(st);
   st=c.save();c.clipRect(x,0,w,h);c.drawBitmap(edited,null,rect,pen);c.restoreToCount(st);
   if(percent>0&&percent<100){
    pen.setColor(0x68030910);pen.setStrokeWidth(dp*3);c.drawLine(x,0,x,h,pen);
    pen.setColor(MINT);pen.setStrokeWidth(dp*1.5f);c.drawLine(x,0,x,h,pen);
    c.drawCircle(x,7*dp,4*dp,pen);c.drawCircle(x,h-7*dp,4*dp,pen);
   }
  }
 }
}
