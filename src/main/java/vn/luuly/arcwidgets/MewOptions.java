package vn.luuly.arcwidgets;

import android.content.*;
import android.os.*;
import android.graphics.Color;
import static vn.luuly.arcwidgets.PetState.*;

/** Persist choices, never a grant or a request to start automatically. */
final class MewOptions {
 static final int HOME=0,WALK=1,POWER=2,AUTO=3;
 static final String[] TITLES={"Màn hình chính","Đi dạo","Kèm pin","Tự đổi"};
 static final String[] NOTES={
  "Ghim một dải trong suốt. Bé đi trong vùng widget và không cần quyền nổi.",
  "Kéo bé đến độ cao bạn thích. Bé đi qua lại trên các ứng dụng cho phép.",
  "Kéo thẻ phần trăm pin đến nơi bạn thích. Biểu tượng pin hệ thống vẫn giữ nguyên.",
  "Bé đi dạo và tự chuyển sang thẻ pin khi đang sạc hoặc còn 15% trở xuống."
 };
 static final String[] COLORS={"Bạc hà","Đào","Tím","Băng"};
 static final int[] TINT={0xff94ffe1,0xffffbe9e,0xffd8b5ff,0xffa1d2ff};
 int mode=HOME,size=64,speed=42,alpha=100,tint=0;
 boolean move=true,charge=true;
 static final String[] SKINS={"Kính lỏng","Đuôi mèo","Hồ cá","Pixel","Pha lê","Nhịp tim","Ngân hà","Ôm pin","Dấu chân","Trà sữa","Hoa sen","Mặt trăng"};
 static final String[] CHARACTERS={"Dịu dàng","Tinh nghịch","Mơ màng"};
 static final String[] OUTFITS={"Theo cấp","Cơ bản","Vòng cổ","Vương miện"};
 static final String[] ROUTES={"Đi ngang","Leo mép","Sát đáy"};
 static final int SKIN=0,LOW=1,WAVE=2,DIGITS=3,PET=4,HUE=5,CHAR=6,GEAR=7,FRIENDS=8,PATH=9,
    FALL=10,NIGHT=11,FROM=12,UNTIL=13,TOUCH=14,PLAYFUL=15,EXTRA=16,WIDGET=17,FX=18,BALL=19,ROAR=20;
 static final int[] DEFAULT={0,15,55,1,1,-1,0,0,0,0,0,0,23,7,1,1,0,0,1,1,1};
 static final int[] MAX={SKINS.length-1,50,100,1,1,359,2,3,15,2,1,1,23,23,1,1,3,1,1,1,1};
 final int[] cfg=DEFAULT.clone();
 int get(int n){return cfg[n];}
 boolean on(int n){return cfg[n]!=0;}
 void set(int n,int v){cfg[n]=clamp(v,n==HUE?-1:n==LOW?5:0,MAX[n]);}
 void restore(int[] a){if(a!=null)for(int i=0;i<Math.min(a.length,cfg.length);i++)set(i,a[i]);}
 int color(){return cfg[HUE]<0?TINT[tint]:Color.HSVToColor(new float[]{cfg[HUE],.52f,1f});}
 int gear(PetState p){return cfg[GEAR]==0?p.gear():cfg[GEAR]-1;}
 boolean night(int h){
  int a=cfg[FROM],b=cfg[UNTIL];
  return on(NIGHT)&&a!=b&&(a<b?h>=a&&h<b:h>=a||h<b);
 }
 boolean rest(){return night(java.time.LocalTime.now().getHour());}
 boolean low(int pct){return pct>=0&&pct<=cfg[LOW];}
 float tempo(){return cfg[CHAR]==1?1.32f:cfg[CHAR]==2?.68f:1;}
 int crew(int id){return (cfg[FRIENDS]|1<<id)&15;}
 
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("arc_mew49",0);}
 static int clamp(int n,int lo,int hi){return Math.max(lo,Math.min(n,hi));}
 static float fit(float n){return Float.isNaN(n)?.5f:Math.min(1,Math.max(0,n));}
 static MewOptions read(Context c){
  SharedPreferences p=prefs(c);MewOptions o=new MewOptions();
  o.mode=clamp(p.getInt("mode",HOME),HOME,AUTO);o.size=clamp(p.getInt("size",64),48,100);
  o.speed=clamp(p.getInt("speed",42),0,90);o.alpha=clamp(p.getInt("alpha",100),40,100);
  o.tint=clamp(p.getInt("tint",0),0,3);o.move=store(c).getBoolean(PetMotion.MOVING,true);
  o.charge=p.getBoolean("charge",true);
  for(int i=0;i<o.cfg.length;i++)o.set(i,p.getInt("v50."+i,DEFAULT[i]));
  return o;
 }
 void save(Context c){
  SharedPreferences.Editor e=prefs(c).edit();
  for(int i=0;i<cfg.length;i++)e.putInt("v50."+i,cfg[i]);
  e.putInt("mode",mode).putInt("size",size).putInt("speed",speed)
   .putInt("alpha",alpha).putInt("tint",tint).putBoolean("charge",charge).apply();
  store(c).edit().putBoolean(PetMotion.MOVING,move).apply();
 }
 boolean badge(int pct,boolean plugged){
  return mode==POWER||mode==AUTO&&(plugged||low(pct));
 }
 int mood(PetState p,int pct,boolean plugged){
  if(p.asleep||p.reaction!=NORMAL)return p.pose();
  if(rest())return SLEEP;
  if(charge&&badge(pct,plugged)){
   if(plugged)return FUN;
   if(low(pct))return TIRED;
  }
  return NORMAL;
 }
 static boolean animations(Context c){
  PowerManager pm=c.getSystemService(PowerManager.class);
  return android.animation.ValueAnimator.areAnimatorsEnabled()&&!c.getSharedPreferences("local",0).getBoolean("still",false)
    &&(pm==null||!pm.isPowerSaveMode()&&pm.getCurrentThermalStatus()<PowerManager.THERMAL_STATUS_MODERATE);
 }
 static int level(Intent i){
  return i==null?-1:BatteryReading.percentage(i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),i.getIntExtra(BatteryManager.EXTRA_SCALE,-1));
 }
 static boolean charging(Intent i){return i!=null&&i.getIntExtra(BatteryManager.EXTRA_STATUS,0)==BatteryManager.BATTERY_STATUS_CHARGING;}
 static float position(Context c,boolean badge,boolean x){
  String key=(c.getResources().getConfiguration().orientation==2?"wide.":"")+(badge?"badge":"walk")+(x?"X":"Y");
  return fit(prefs(c).getFloat(key,badge?(x?1:0):(x?.12f:.82f)));
 }
 static void remember(Context c,boolean badge,float x,float y){
  String key=(c.getResources().getConfiguration().orientation==2?"wide.":"")+(badge?"badge":"walk");prefs(c).edit().putFloat(key+"X",fit(x)).putFloat(key+"Y",fit(y)).apply();
 }
 static void resetPosition(Context c){
  prefs(c).edit().remove("badgeX").remove("badgeY").remove("walkX").remove("walkY").remove("wide.walkX").remove("wide.walkY").remove("wide.badgeX").remove("wide.badgeY").apply();
 }
}
