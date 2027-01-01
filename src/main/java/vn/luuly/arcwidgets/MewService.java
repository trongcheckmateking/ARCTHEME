package vn.luuly.arcwidgets;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.database.ContentObserver;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.Toast;
import vn.luuly.arcplus.R;
import static vn.luuly.arcwidgets.MewOptions.*;
import static vn.luuly.arcwidgets.PetState.*;

/** Only started by the visible settings screen. There is no boot or background restart. */
public final class MewService extends Service {
 static final String STOP="vn.luuly.arcplus.MEW_STOP",CHANNEL="mew49";
 static final int ID=4901;
 static boolean active;
 final Handler ui=new Handler(Looper.getMainLooper());
 private WindowManager wm;
 private WindowManager.LayoutParams params;
 private MewFace face;
 private MewOptions o;
 private PowerManager power;
 private KeyguardManager guard;
 private AppOpsManager ops;
 private int pct=-1,taps;
 private final MewMovement travel=new MewMovement();
 private final MewMovement.Stroke stroke=new MewMovement.Stroke();
 private long tapTime,annoyedUntil;
 private boolean tickNight;
 private void petTap(boolean soothe){
  if(closing)return;
  if(!o.on(TOUCH)){refresh(false);return;}
  long now=SystemClock.uptimeMillis();
  taps=soothe?0:now-tapTime<650?taps+1:1;tapTime=now;
  if(soothe)annoyedUntil=0;
  if(taps>=4&&o.on(ROAR))annoyedUntil=now+3500;
  if(now>=annoyedUntil)PetMotion.tap(this);
  refresh(false);
 }
 private boolean plug,registered,closing,added,tracking,hold,drag,badge,placed,moving,visible;
 private float x,y,x0,y0,dx,dy,rx,ry;
 private long last;
 private final Rect area=new Rect();
 private final Runnable reload=()->refresh(false);
 private final SharedPreferences.OnSharedPreferenceChangeListener prefs=(p,k)->schedule();
 private final ContentObserver motionObserver=new ContentObserver(ui){
  @Override public void onChange(boolean self){schedule();}
 };
 private final AppOpsManager.OnOpChangedListener permission=(op,pkg)->ui.post(()->{
  if(!closing&&!Settings.canDrawOverlays(this))end();
 });
 private final PowerManager.OnThermalStatusChangedListener heat=level->schedule();
 private final BroadcastReceiver events=new BroadcastReceiver(){
  public void onReceive(Context c,Intent i){
   if(Intent.ACTION_TIME_TICK.equals(i.getAction())&&(o==null||tickNight==o.rest()))return;
   if(Intent.ACTION_SCREEN_OFF.equals(i.getAction())){hide();return;}
   if(Intent.ACTION_BATTERY_CHANGED.equals(i.getAction()))battery(i);
   schedule();
  }
 };
 private void schedule(){if(!closing){ui.removeCallbacks(reload);ui.postDelayed(reload,60);}}
 private void battery(Intent i){pct=level(i);plug=charging(i);}
 private Notification notification(){
  NotificationManager m=getSystemService(NotificationManager.class);
  NotificationChannel ch=new NotificationChannel(CHANNEL,"Mew trên màn hình",NotificationManager.IMPORTANCE_LOW);
  ch.setShowBadge(false);m.createNotificationChannel(ch);
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MewSettings.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,MewService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE);
  return new Notification.Builder(this,CHANNEL).setSmallIcon(R.drawable.ic_mew)
   .setContentTitle("Mew đang hiện trên màn hình").setContentText("Chạm để tùy chỉnh · Nhấn giữ bé để tắt")
   .setContentIntent(open).setOngoing(true).setLocalOnly(true).setShowWhen(false).setOnlyAlertOnce(true)
   .addAction(new Notification.Action.Builder((android.graphics.drawable.Icon)null,"Tắt Mew",stop).build()).build();
 }
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent intent,int flags,int startId){
  if(intent==null||STOP.equals(intent.getAction())||!Settings.canDrawOverlays(this)||read(this).mode==HOME){
   end();return START_NOT_STICKY;
  }
  try{
   if(Build.VERSION.SDK_INT>=34)startForeground(ID,notification(),ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
   else startForeground(ID,notification());
   if(face==null)setup();
   active=true;refresh(true);
  }catch(RuntimeException e){failed();}
  return START_NOT_STICKY;
 }
 private void setup(){
  power=getSystemService(PowerManager.class);guard=getSystemService(KeyguardManager.class);wm=getSystemService(WindowManager.class);
  ops=getSystemService(AppOpsManager.class);
  params=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|
    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
  params.gravity=Gravity.TOP|Gravity.LEFT;params.setTitle("Mew · Arc Studio");
  if(Build.VERSION.SDK_INT>=30)params.setFitInsetsTypes(0);
  face=new MewFace(this);
  face.setOnClickListener(v->{
   petTap(false);
  });
  face.setOnLongClickListener(v->{hold=true;end();return true;});
  face.setOnTouchListener(this::touch);
  IntentFilter filter=new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
  for(String action:new String[]{Intent.ACTION_TIME_TICK,Intent.ACTION_TIME_CHANGED,Intent.ACTION_TIMEZONE_CHANGED,Intent.ACTION_SCREEN_OFF,Intent.ACTION_SCREEN_ON,Intent.ACTION_USER_PRESENT,PowerManager.ACTION_POWER_SAVE_MODE_CHANGED})filter.addAction(action);
  Intent i=Build.VERSION.SDK_INT>=33?registerReceiver(events,filter,Context.RECEIVER_NOT_EXPORTED):registerReceiver(events,filter);
  registered=true;battery(i);
  store(this).registerOnSharedPreferenceChangeListener(prefs);
  getSharedPreferences("local",0).registerOnSharedPreferenceChangeListener(prefs);
  getContentResolver().registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),false,motionObserver);
  if(power!=null)power.addThermalStatusListener(heat);
  if(ops!=null)ops.startWatchingMode(AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW,getPackageName(),permission);
 }
 private void limit(){
  int margin=face.dp(6);
  if(Build.VERSION.SDK_INT>=30){
   WindowMetrics metrics=wm.getCurrentWindowMetrics();
   Insets safe=metrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   Rect b=metrics.getBounds();
   area.set(safe.left+margin,safe.top+margin,b.width()-safe.right-margin,b.height()-safe.bottom-margin);
  }else{
   Point s=new Point();wm.getDefaultDisplay().getRealSize(s);
   area.set(margin,face.dp(40),s.x-margin,s.y-face.dp(56));
  }
  face.measure(View.MeasureSpec.makeMeasureSpec(Math.max(1,area.width()),View.MeasureSpec.AT_MOST),
    View.MeasureSpec.makeMeasureSpec(Math.max(1,area.height()),View.MeasureSpec.AT_MOST));
  area.right=Math.max(area.left,area.right-face.getMeasuredWidth());
  area.bottom=Math.max(area.top,area.bottom-face.getMeasuredHeight());
 }
 private void refresh(boolean reset){
  if(closing||face==null)return;
  if(!Settings.canDrawOverlays(this)){end();return;}
  if(power!=null&&!power.isInteractive()||guard!=null&&guard.isKeyguardLocked()){hide();return;}
  try{
   o=read(this);if(o.mode==HOME){end();return;}
   PetState p=current(this);
   boolean next=o.badge(pct,plug),motion=o.move&&animations(this);
   tickNight=o.rest();
   long annoyed=annoyedUntil-SystemClock.uptimeMillis();
   int mood=annoyed>0?TIRED:o.mood(p,pct,plug);
   face.expression(annoyed>0?1:0);
   face.show(o,p,pct,plug,next,mood,motion);
   limit();
   if(reset||!placed||badge!=next){
    if(tracking){tracking=false;ui.removeCallbacks(press);}
    x=area.left+position(this,next,true)*area.width();y=area.top+position(this,next,false)*area.height();
    placed=true;
    if(!next){travel.home(area,x,y,o);y=travel.y;}else travel.falling=false;
   }
   if(!motion||mood==SLEEP)travel.falling=false;
   badge=next;moving=motion&&!badge&&(travel.falling||o.speed>0&&mood==NORMAL);
   visible=true;face.visible(true);place();
   last=SystemClock.uptimeMillis();ui.removeCallbacks(frame);
   if(moving&&!tracking)ui.postDelayed(frame,33);
   ui.removeCallbacks(reload);
   if(annoyed>0)ui.postDelayed(reload,annoyed+1);
   else if(p.reaction!=NORMAL&&!p.asleep)ui.postDelayed(reload,Math.max(90,Math.min(REPLY_MS,p.until-System.currentTimeMillis()+65)));
  }catch(RuntimeException unavailable){failed();}
 }
 private void place(){
  x=Math.min(area.right,Math.max(x,area.left));y=Math.min(area.bottom,Math.max(y,area.top));
  int a=Math.round(x),b=Math.round(y);
  if(added&&params.x==a&&params.y==b)return;
  params.x=a;params.y=b;
  if(!added){wm.addView(face,params);added=true;}else wm.updateViewLayout(face,params);
 }
 private final Runnable frame=new Runnable(){
  public void run(){
   if(!visible||closing||tracking||!moving||!added)return;
   long now=SystemClock.uptimeMillis();float dt=Math.min(80,Math.max(0,now-last))*.001f;last=now;
   boolean wasFalling=travel.falling;
   travel.step(area,getResources().getDisplayMetrics().density,dt,o);
   x=travel.x;y=travel.y;
   if(face.crew.expression!=(travel.phase==2?2:0))face.expression(travel.phase==2?2:0);
   try{
    place();
    if(wasFalling&&!travel.falling){saveHere();refresh(false);return;}
    ui.postDelayed(this,33);
   }catch(RuntimeException e){failed();}
  }
 };
 private void saveHere(){
  remember(this,badge,(x-area.left)/Math.max(1,area.width()),(y-area.top)/Math.max(1,area.height()));
 }
 private final Runnable press=()->{if(tracking&&!drag&&!closing)face.performLongClick();};
 private boolean touch(View view,MotionEvent ev){
  if(closing)return false;
  int action=ev.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){
   tracking=true;hold=false;drag=false;ui.removeCallbacks(frame);
   x0=ev.getRawX();y0=ev.getRawY();stroke.start(x0);dx=x;dy=y;
   ui.postDelayed(press,750);return true;
  }
  if(!tracking)return true;
  if(action==MotionEvent.ACTION_MOVE){
   stroke.move(ev.getRawX(),face.dp(13));rx=ev.getRawX()-x0;ry=ev.getRawY()-y0;
   if(Math.hypot(rx,ry)>ViewConfiguration.get(this).getScaledTouchSlop())drag=true;
   if(drag){
    ui.removeCallbacks(press);x=dx+rx;y=dy+ry;
    try{place();}catch(RuntimeException e){failed();}
   }
  }else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN){
   tracking=false;ui.removeCallbacks(press);
   if(action==MotionEvent.ACTION_UP&&!hold){
    if(!drag){face.performClick();return true;}
    if(stroke.soothing()&&o.on(TOUCH)){
     x=dx;y=dy;petTap(true);return true;
    }
    if(!badge){
     boolean fall=o.move&&animations(this)&&o.on(FALL);
     travel.home(area,x,y,o);
     if(fall){travel.y=y;travel.drop();}else y=travel.y;
    }
    saveHere();
   }else if(drag){x=dx;y=dy;}
   refresh(false);
  }
  return true;
 }
 public void onConfigurationChanged(android.content.res.Configuration config){super.onConfigurationChanged(config);refresh(true);}
 private void failed(){
  Toast.makeText(this,"Không thể hiển thị Mew. Kiểm tra quyền cửa sổ nổi của Arc.",Toast.LENGTH_LONG).show();end();
 }
 private void hide(){
  visible=false;tracking=false;ui.removeCallbacks(frame);ui.removeCallbacks(press);ui.removeCallbacks(reload);
  if(face!=null)face.visible(false);
  if(added){try{wm.removeViewImmediate(face);}catch(RuntimeException ignored){}added=false;}
 }
 private void end(){closing=true;active=false;hide();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
 public void onDestroy(){
  closing=true;active=false;hide();ui.removeCallbacksAndMessages(null);
  if(registered)unregisterReceiver(events);
  store(this).unregisterOnSharedPreferenceChangeListener(prefs);
  getSharedPreferences("local",0).unregisterOnSharedPreferenceChangeListener(prefs);
  getContentResolver().unregisterContentObserver(motionObserver);
  if(power!=null)try{power.removeThermalStatusListener(heat);}catch(RuntimeException ignored){}
  if(ops!=null)ops.stopWatchingMode(permission);
  stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();
 }
}
