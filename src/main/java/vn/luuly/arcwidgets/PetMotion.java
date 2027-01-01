package vn.luuly.arcwidgets;

import android.animation.ValueAnimator;
import android.app.*;
import android.content.*;
import android.os.PowerManager;
import android.view.View;
import android.widget.*;
import vn.luuly.arcplus.Panel;
import vn.luuly.arcplus.R;
import static vn.luuly.arcwidgets.PetState.*;

/** Animated image resources run in the host. We never send frames across Binder. */
final class PetMotion {
 static final String MOVING="animate_48", FLAGS="companions_48", TAP="vn.luuly.arcwidgets.COMPANION";
 static final int PIN=0,CLOCK=1,TODAY=2,DATE=3,COUNT=4,SPACE=5,DEFAULT=3;
 static final String[] LABELS={"Pin","Đồng hồ","Hôm nay","Lịch","Đếm ngược","Bộ nhớ máy"};
 private static final int[][][] CLIPS={
  {
   {R.drawable.move_0_0_0,R.drawable.move_0_0_1,R.drawable.move_0_0_2},
   {R.drawable.move_0_1_0,R.drawable.move_0_1_1,R.drawable.move_0_1_2},
   {R.drawable.move_0_2_0,R.drawable.move_0_2_1,R.drawable.move_0_2_2},
   {R.drawable.move_0_3_0,R.drawable.move_0_3_1,R.drawable.move_0_3_2},
   {R.drawable.move_0_4_0,R.drawable.move_0_4_1,R.drawable.move_0_4_2}
  },
  {
   {R.drawable.move_1_0_0,R.drawable.move_1_0_1,R.drawable.move_1_0_2},
   {R.drawable.move_1_1_0,R.drawable.move_1_1_1,R.drawable.move_1_1_2},
   {R.drawable.move_1_2_0,R.drawable.move_1_2_1,R.drawable.move_1_2_2},
   {R.drawable.move_1_3_0,R.drawable.move_1_3_1,R.drawable.move_1_3_2},
   {R.drawable.move_1_4_0,R.drawable.move_1_4_1,R.drawable.move_1_4_2}
  },
  {
   {R.drawable.move_2_0_0,R.drawable.move_2_0_1,R.drawable.move_2_0_2},
   {R.drawable.move_2_1_0,R.drawable.move_2_1_1,R.drawable.move_2_1_2},
   {R.drawable.move_2_2_0,R.drawable.move_2_2_1,R.drawable.move_2_2_2},
   {R.drawable.move_2_3_0,R.drawable.move_2_3_1,R.drawable.move_2_3_2},
   {R.drawable.move_2_4_0,R.drawable.move_2_4_1,R.drawable.move_2_4_2}
  },
  {
   {R.drawable.move_3_0_0,R.drawable.move_3_0_1,R.drawable.move_3_0_2},
   {R.drawable.move_3_1_0,R.drawable.move_3_1_1,R.drawable.move_3_1_2},
   {R.drawable.move_3_2_0,R.drawable.move_3_2_1,R.drawable.move_3_2_2},
   {R.drawable.move_3_3_0,R.drawable.move_3_3_1,R.drawable.move_3_3_2},
   {R.drawable.move_3_4_0,R.drawable.move_3_4_1,R.drawable.move_3_4_2}
  }
 };
 static int code(GlassWidget g){
  if(g instanceof BatteryWidget)return PIN;
  if(g instanceof ClockWidget)return CLOCK;
  if(g instanceof DayWidget)return TODAY;
  if(g instanceof DateWidget)return DATE;
  if(g instanceof CountdownWidget)return COUNT;
  if(g instanceof StorageWidget)return SPACE;
  return -1;
 }
 static boolean motionAllowed(Context c){
  if(!store(c).getBoolean(MOVING,true)||!ValueAnimator.areAnimatorsEnabled())return false;
  PowerManager m=c.getSystemService(PowerManager.class);
  return m==null||!m.isPowerSaveMode();
 }
 static boolean enabled(Context c,int index){
  return index>=0&&index<LABELS.length&&(store(c).getInt(FLAGS,DEFAULT)&(1<<index))!=0;
 }
 static int clip(PetState p,int pose){
  return clip(p,pose,p.gear());
 }
 static int clip(PetState p,int pose,int gear){
  int mood=pose==WAKE?NORMAL:pose;
  return mood<0||mood>SLEEP?0:CLIPS[p.specie][mood][gear];
 }
 static void render(Context c,RemoteViews rv,int id,PetState pet,int pose){
  int res=motionAllowed(c)?clip(pet,pose):0;
  if(res!=0){
   // Clear the previous drawable to restart the response on a repeated tap.
   rv.setImageViewResource(id,0);rv.setImageViewResource(id,res);
  }else rv.setImageViewBitmap(id,PetPortrait.get(pet.specie,pose,pet.gear()));
 }
 static int status(PetState p,int level,boolean plugged){
  if(p.asleep||p.reaction!=NORMAL)return p.pose();
  if(plugged)return FUN;
  if(level>=0&&level<=15)return TIRED;
  return p.pose();
 }
 static void bind(Context c,RemoteViews v,int widget,int type,int level,boolean plugged){
  boolean on=enabled(c,type);
  v.setViewVisibility(R.id.mini_pet,on?View.VISIBLE:View.GONE);
  if(!on){
   v.setImageViewResource(R.id.mini_pet,0);
   return;
  }
  PetState p=current(c);int mood=type==PIN?status(p,level,plugged):p.pose();
  render(c,v,R.id.mini_pet,p,mood);
  v.setContentDescription(R.id.mini_pet,(p.asleep?"Đánh thức ":"Vuốt ve ")+p.name);
  Intent tap=new Intent(c,PetWidget.class).setAction(TAP);
  v.setOnClickPendingIntent(R.id.mini_pet,PendingIntent.getBroadcast(c,widget,tap,
     PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
 }
 static GlassWidget[] mini(){
  return new GlassWidget[]{new BatteryWidget(),new ClockWidget(),new DayWidget(),new DateWidget(),new CountdownWidget(),new StorageWidget()};
 }
 static void refresh(Context c,boolean all){
  GlassWidget.update(c,new PetWidget());
  MewWidget.update(c);
  for(GlassWidget g:mini())if(all||enabled(c,code(g)))GlassWidget.update(c,g);
 }
 static void tap(Context c){PetWidget.care(c,current(c).asleep?REST:STROKE);}
 static void settings(Panel a,Runnable refresh){
  SharedPreferences prefs=store(a);
  ScrollView scroll=new ScrollView(a);LinearLayout box=a.stack();scroll.addView(box);a.pad(box,19,9);
  Switch move=new Switch(a);move.setChecked(prefs.getBoolean(MOVING,true));
  move.setText("Chuyển động tự động");move.setTextColor(Panel.TEXT);move.setTextSize(16);a.add(box,move,-1,53,0);
  box.addView(a.info("Bé tự đi dạo và đùa bóng. Khi tắt hiệu ứng hệ thống hoặc bật tiết kiệm pin, Arc chuyển sang ảnh tĩnh ở lần cập nhật tiếp theo."));
  a.title(box,"Hiện bé trên");
  CheckBox[] options=new CheckBox[LABELS.length];
  for(int i=0;i<options.length;i++){
   CheckBox opt=options[i]=new CheckBox(a);opt.setText(LABELS[i]);opt.setChecked(enabled(a,i));opt.setTextSize(16);opt.setTextColor(Panel.TEXT);
   a.add(box,opt,-1,48,0);
  }
  a.gap(box,8);
  box.addView(a.info("Chạm bé để vuốt ve hoặc đánh thức. Chạm số liệu để mở ứng dụng như cũ. Trên thẻ Pin, bé đùa bóng khi sạc và lim dim khi pin còn 15% trở xuống."));
  new AlertDialog.Builder(a).setTitle("Thú cưng trên widget").setView(scroll).setNegativeButton("Hủy",null)
   .setPositiveButton("Lưu",(d,n)->{
    int bits=0;for(int i=0;i<options.length;i++)if(options[i].isChecked())bits|=1<<i;
    prefs.edit().putInt(FLAGS,bits).putBoolean(MOVING,move.isChecked()).apply();
    refresh(a,true);refresh.run();
   }).show();
 }
}
