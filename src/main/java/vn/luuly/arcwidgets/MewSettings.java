package vn.luuly.arcwidgets;

import android.Manifest;
import android.animation.*;
import android.app.*;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.animation.LinearInterpolator;
import android.widget.*;
import vn.luuly.arcplus.Panel;
import static vn.luuly.arcwidgets.MewOptions.*;
import static vn.luuly.arcwidgets.PetState.*;

public final class MewSettings extends Panel {
 MewOptions options;
 private MewFace face;
 private FrameLayout stage;
 private LinearLayout page,detail,sim;
 private TextView label,summary,selectedName,cta,stop,notice;
 private final TextView[] modes=new TextView[4],scenes=new TextView[3];
 private ValueAnimator stroll;
 int demo,manual=50; private int taps; private long lastTap;
 private ScrollView scroll;
 private final MewLab lab=new MewLab(this);
 private boolean live,showLove,reset;
 private int deviceLevel=-1;
 private boolean deviceCharge;
 private final Runnable finishLove=()->{showLove=false;face.expression(0);paint();};
 public static void open(Activity a){a.startActivity(new Intent(a,MewSettings.class));}
 @Override public void onCreate(Bundle saved){
  super.onCreate(saved);prepare();options=read(this);
  if(saved!=null){
   options.mode=saved.getInt("mode");options.size=saved.getInt("size");options.speed=saved.getInt("speed");
   options.alpha=saved.getInt("alpha");options.tint=saved.getInt("tint");
   options.move=saved.getBoolean("move");options.charge=saved.getBoolean("charge");
   options.restore(saved.getIntArray("v50"));manual=saved.getInt("percent",50);demo=saved.getInt("demo");reset=saved.getBoolean("reset");
  }
  boolean sticky=height()>=650&&height()>width();
  if(sticky)page=body;else {scroll=scroller(body);page=stack();scroll.addView(page);}
  LinearLayout head=row();page.addView(head);
  TextView back=pill("‹",0,this::finish);back.setTextSize(24);back.setContentDescription("Quay lại");add(head,back,46,46,0);
  gap(head,12);add(head,tx("Mew 2.0",compact()?22:27,TEXT,true),0,-2,1);
  selectedName=pill("",2,()->PetPicker.show(this,()->{detail();paint();}));selectedName.setContentDescription("Chọn bé");add(head,selectedName,-2,-2,0);
  gap(page,10);stage=new FrameLayout(this);
  GradientDrawable night=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff16394b,0xff0b192b,0xff1c1e42});
  night.setCornerRadius(dp(26));night.setStroke(dp(1),0x407ad6ff);stage.setBackground(night);
  add(page,stage,-1,compact()?144:169,0);
  label=tx("",12,0xffb8d3ee,true);
  FrameLayout.LayoutParams tag=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.START);
  tag.setMargins(dp(18),dp(12),0,0);stage.addView(label,tag);
  face=new MewFace(this);stage.addView(face,new FrameLayout.LayoutParams(-2,-2,Gravity.CENTER));
  face.setOnClickListener(v->{
   long now=SystemClock.uptimeMillis();taps=now-lastTap<620?taps+1:1;lastTap=now;
   face.expression(taps>=4&&options.on(ROAR)?1:0);showLove=true;
   face.removeCallbacks(finishLove);paint();face.postDelayed(finishLove,1500);
  });
  TextView hint=tx("Chạm bé để thử",12,0xffbdc8db,false);
  FrameLayout.LayoutParams bottom=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
  bottom.bottomMargin=dp(10);stage.addView(hint,bottom);
  stage.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(r-l!=or-ol)stage.post(()->{if(live)paint();});});
  gap(page,10);sim=row();page.addView(sim);
  for(int i=0;i<3;i++){
   int j=i;if(i>0)gap(sim,6);
   TextView s=scenes[i]=pill(new String[]{"Pin máy","Pin yếu","Đang sạc"}[i],0,()->{demo=j;showLove=false;paint();});
   add(sim,s,0,43,1);adjustSize(s,10,14);
  }
  if(sticky){gap(body,6);scroll=scroller(body);page=stack();scroll.addView(page);}
  page.setPadding(0,0,0,dp(22));gap(page,8);
  LinearLayout shortcuts=row();page.addView(shortcuts);
  TextView care=pill("Chăm bé",2,lab::care);adjustSize(care,10,14);add(shortcuts,care,0,44,1);
  gap(shortcuts,7);
  TextView test=pill("Thử pin động",2,()->{options.mode=POWER;demo=2;refreshUI();scroll.scrollTo(0,0);});
  adjustSize(test,10,14);add(shortcuts,test,0,44,1);
  title(page,"Vị trí của bé");
  for(int r=0;r<2;r++){
   LinearLayout strip=row();page.addView(strip);
   for(int k=0;k<2;k++){
    int j=r*2+k;if(k>0)gap(strip,8);
    TextView t=modes[j]=tap(TITLES[j],0,()->{if(j!=options.mode){options.mode=j;detail();paint();}});
    pad(t,6,10);adjustSize(t,11,15);add(strip,t,0,49,1);
   }
   gap(page,8);
  }
  summary=info("");page.addView(summary);gap(page,14);
  detail=stack();page.addView(detail);
  notice=info("");gap(page,14);page.addView(notice);
  stop=button(page,"Tắt Mew nổi",0,()->{stopMew();note("Đã tắt Mew nổi");paint();});
  stop.setTextColor(0xffffaeae);
  pad(nav,16,11);cta=tap("Ghim Mew",1,this::apply);add(nav,cta,0,52,1);adjustSize(cta,12,16);
  detail();paint();
 }
 @Override protected void onSaveInstanceState(Bundle b){
  b.putInt("mode",options.mode);b.putInt("size",options.size);b.putInt("speed",options.speed);
  b.putInt("alpha",options.alpha);b.putInt("tint",options.tint);b.putInt("demo",demo);b.putInt("percent",manual);b.putIntArray("v50",options.cfg.clone());
  b.putBoolean("move",options.move);b.putBoolean("charge",options.charge);b.putBoolean("reset",reset);
  super.onSaveInstanceState(b);
 }
 void select(TextView t,boolean on){
  t.setSelected(on);t.setTextColor(on?MINT:TEXT);t.setBackground(shape(on?TEAL:0xff141820,17,on?MINT:LINE));
 }
 void detail(){
  detail.removeAllViews();boolean home=options.mode==HOME,walking=options.mode==WALK||options.mode==AUTO,mark=options.mode==POWER||options.mode==AUTO;
  if(mark)lab.battery(detail);
  LinearLayout controls=panel(detail);
  toggle(controls,"Chuyển động của bé",options.move,v->options.move=v);
  if(home){
   controls.addView(info("Cỡ 4 × 1 ô. Có thể kéo giãn trên launcher hỗ trợ. Chạm để vuốt ve hoặc gọi bé dậy."));
   gap(controls,10);button(controls,"Lưu cho widget đã ghim",2,()->{save();stopMew();paint();note("Đã lưu cho màn hình chính");});
  }else{
   slide(controls,"Kích thước",48,100,options.size," dp",v->options.size=v);
   if(walking)slide(controls,"Tốc độ",0,90,options.speed," dp/s",v->options.speed=v);
   slide(controls,"Độ đậm",40,100,options.alpha,"%",v->options.alpha=v);
   if(mark){
    toggle(controls,"Phản ứng theo pin",options.charge,v->options.charge=v);
    lab.meterOptions(controls);
    gap(controls,8);controls.addView(tx("Màu số pin",14,TEXT,true));gap(controls,7);
    LinearLayout hues=row();controls.addView(hues);
    for(int i=0;i<TINT.length;i++){
     int j=i;FrameLayout cell=new FrameLayout(this);add(hues,cell,0,50,1);
     cell.setContentDescription(COLORS[j]);cell.setSelected(options.get(HUE)<0&&options.tint==j);
     TextView dot=tx(options.get(HUE)<0&&options.tint==j?"✓":"",17,BG,true);dot.setGravity(Gravity.CENTER);dot.setBackground(shape(TINT[j],24,0));
     cell.addView(dot,new FrameLayout.LayoutParams(dp(34),dp(34),Gravity.CENTER));
     cell.setOnClickListener(v->{options.tint=j;options.set(HUE,-1);detail();paint();});
    }
   }
   lab.behavior(detail,walking);
   gap(detail,10);button(detail,reset?"Sẽ đặt lại khi lưu":"Đặt lại vị trí",0,()->{reset=!reset;detail();});
   if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
    gap(detail,9);button(detail,"Cho phép nút tắt ở thông báo",2,()->requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},49));
   }
   gap(detail,11);detail.addView(info("Kéo để đặt vị trí. Nhấn giữ bé để tắt. Mew ẩn khi khóa màn hình. Một số ứng dụng có thể chặn cửa sổ nổi."));
  }
 }
 void refreshUI(){detail();paint();}
 interface Bool{void accept(boolean value);}
 interface Num{void accept(int value);}
 void toggle(LinearLayout box,String text,boolean on,Bool setter){
  Switch s=new Switch(this);s.setTextColor(TEXT);s.setTextSize(15);s.setText(text);s.setChecked(on);s.setMinHeight(dp(50));
  s.setOnCheckedChangeListener((v,b)->{setter.accept(b);paint();});add(box,s,-1,-2,0);
 }
 void slide(LinearLayout box,String name,int lo,int hi,int value,String unit,Num setter){
  gap(box,10);LinearLayout row=row();box.addView(row);add(row,tx(name,15,TEXT,false),0,-2,1);
  TextView num=tx(value+unit,14,MINT,true);row.addView(num);
  SeekBar seek=new SeekBar(this);seek.setContentDescription(name);seek.setMax(hi-lo);seek.setProgress(value-lo);
  seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar s,int p,boolean user){setter.accept(p+lo);num.setText((p+lo)+unit);paint();}
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){}
  });add(box,seek,-1,43,0);
 }
 private void halt(){if(stroll!=null){stroll.cancel();stroll=null;}}
 void paint(){
  if(face==null||isDestroyed())return;
  boolean home=options.mode==HOME,mark=options.mode==POWER||options.mode==AUTO;
  int level=demo==1?Math.min(options.get(LOW),12):demo==2?63:demo==3?manual:deviceLevel;boolean charging=demo==2||demo==0&&deviceCharge;
  boolean badge=options.badge(level,charging);
  boolean can=Settings.canDrawOverlays(this),running=MewService.active&&can;
  label.setText(demo>0&&mark?"MÔ PHỎNG":"XEM TRƯỚC");
  sim.setVisibility(mark?View.VISIBLE:View.GONE);
  for(int k=0;k<3;k++)select(scenes[k],demo==k);
  for(int k=0;k<4;k++)select(modes[k],options.mode==k);
  summary.setText(NOTES[options.mode].replace("15%",options.get(LOW)+"%"));
  selectedName.setText(current(this).name+"  ›");selectedName.setMaxWidth(dp(compact()?112:155));
  notice.setText(home?(running?"Áp dụng chế độ này sẽ tắt Mew nổi.":"Không cần quyền hiển thị nổi."):
    !can?"Cho phép Arc hiển thị trên ứng dụng khác, rồi quay lại nhấn Bật Mew.":running?"Mew đang bật. Nhấn lưu để cập nhật.":"Mew đang tắt. Chỉ bật khi bạn yêu cầu.");
  stop.setVisibility(running?View.VISIBLE:View.GONE);
  cta.setText(home?"Ghim Mew ra màn hình":!can?"Mở quyền hiển thị nổi":running?"Lưu thay đổi":"Bật Mew");
  PetState p=current(this);boolean moving=options.move&&animations(this);
  int mood=showLove?(p.asleep?WAKE:LOVE):options.mood(p,level,charging);
  if(home&&!showLove)mood=p.pose();
  if(!showLove&&demo>0&&badge&&options.charge)mood=charging?FUN:options.low(level)?TIRED:NORMAL;
  MewOptions view=options;
  if(home){view=new MewOptions();view.size=70;}
  face.show(view,p,level,charging,badge,mood,moving);
  halt();
  if(live&&moving&&!badge&&mood==NORMAL&&(home||options.speed>0)&&stage.getWidth()>0){
   float dx=Math.max(0,(stage.getWidth()-(home?dp(view.size):Math.max(dp(view.size),face.crew.getLayoutParams().width))-dp(26))/2f);
   float start=Math.max(-dx,Math.min(dx,face.getTranslationX()));
   stroll=ValueAnimator.ofFloat(-dx,dx);stroll.setInterpolator(new LinearInterpolator());
   long duration=(long)Math.max(1200,home?2800:2000*dx/(dp(Math.max(1,options.speed))*options.tempo()));
   stroll.setDuration(duration);stroll.setRepeatCount(ValueAnimator.INFINITE);stroll.setRepeatMode(ValueAnimator.REVERSE);
   stroll.addUpdateListener(v->face.setTranslationX((Float)v.getAnimatedValue()));stroll.start();
   if(dx>0)stroll.setCurrentPlayTime((long)(duration*(start+dx)/(2*dx)));
  }else if(!showLove)face.setTranslationX(0);
 }
 private void save(){
  if(reset){resetPosition(this);reset=false;}
  options.save(this);PetMotion.refresh(this,true);
 }
 private void stopMew(){stopService(new Intent(this,MewService.class));MewService.active=false;}
 private void apply(){
  if(options.mode==HOME){
   save();stopMew();paint();
   try{
    AppWidgetManager manager=getSystemService(AppWidgetManager.class);
    if(manager!=null&&manager.isRequestPinAppWidgetSupported()&&manager.requestPinAppWidget(new ComponentName(this,MewWidget.class),null,null))return;
   }catch(RuntimeException ignored){}
   new AlertDialog.Builder(this).setTitle("Ghim Mew").setMessage("Nhấn giữ vùng trống trên màn hình chính → Tiện ích (小部件) → Arc → Mew đi dạo.").setPositiveButton("Đã hiểu",null).show();
   return;
  }
  if(!Settings.canDrawOverlays(this)){
   try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}
   catch(RuntimeException e){
    try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));}
    catch(RuntimeException blocked){note("Trong Cài đặt máy, tìm Cửa sổ nổi (悬浮窗) và chọn Arc Studio.");}
   }
   return;
  }
  save();
  try{startForegroundService(new Intent(this,MewService.class));finish();}
  catch(RuntimeException e){note("Máy chưa cho phép mở Mew. Kiểm tra quyền cửa sổ nổi của Arc.");}
 }
 @Override public void onResume(){
  super.onResume();live=true;Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
  deviceLevel=level(b);deviceCharge=charging(b);face.visible(true);detail();paint();
 }
 @Override public void onPause(){
  live=false;halt();face.removeCallbacks(finishLove);showLove=false;face.visible(false);face.expression(0);super.onPause();
 }
}
