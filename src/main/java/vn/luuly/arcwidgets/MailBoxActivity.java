package vn.luuly.arcwidgets;

import android.appwidget.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import vn.luuly.arcplus.Panel;

/** Optional, user-approved preview of a mail provider's own widget. No account tokens. */
public final class MailBoxActivity extends Panel {
 private static final int HOST=0x4c4c31,BIND=181,CONFIG=182;
 private static final String CHOSEN="native_box";
 private AppWidgetHost host;
 private AppWidgetManager manager;
 private int pending=-1;
 private ComponentName expected;
 private SharedPreferences prefs;
 private boolean supported=true;
 static void forget(Context c){
  SharedPreferences p=GlassWidget.prefs(c);int id=p.getInt(CHOSEN,-1);
  if(id>0)try{new AppWidgetHost(c,HOST).deleteAppWidgetId(id);}catch(RuntimeException ignored){}
  p.edit().remove(CHOSEN).apply();
 }
 public void onCreate(Bundle state){
  super.onCreate(state);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  prefs=GlassWidget.prefs(this);
  try{manager=AppWidgetManager.getInstance(this);host=new AppWidgetHost(this,HOST);supported=manager!=null;}catch(RuntimeException err){supported=false;}
  if(state!=null){pending=state.getInt("new",-1);String name=state.getString("component");if(name!=null)expected=ComponentName.unflattenFromString(name);}
  display();
 }
 @Override protected void onStart(){
  super.onStart();
  if(supported)try{host.startListening();}catch(RuntimeException err){supported=false;display();}
 }
 @Override protected void onStop(){
  if(host!=null)try{host.stopListening();}catch(RuntimeException ignored){}
  super.onStop();
 }
 @Override protected void onSaveInstanceState(Bundle out){
  super.onSaveInstanceState(out);out.putInt("new",pending);if(expected!=null)out.putString("component",expected.flattenToString());
 }
 @Override protected void onDestroy(){if(isFinishing())discard();super.onDestroy();}
 private boolean valid(AppWidgetProviderInfo i){
  return i!=null&&i.provider!=null&&MailListener.pkg(this).equals(i.provider.getPackageName())&&android.os.Process.myUserHandle().equals(i.getProfile());
 }
 private void client(){startActivity(new Intent(this,WidgetActionActivity.class).setAction("vn.luuly.arcwidgets.MAIL"));}
 private void display(){
  prepare();String label=prefs.getString("mail_name","Mail");
  pair(body,"‹  Quay lại",this::finish,"Mở "+label,this::client);gap(body,18);
  heading("Hộp thư gốc",null);
  int id=prefs.getInt(CHOSEN,-1);
  if(supported&&id>0)try{
   AppWidgetProviderInfo info=manager.getAppWidgetInfo(id);
   if(valid(info)){
    AppWidgetHostView view=host.createView(this,id,info);
    add(body,view,-1,0,1);
    view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
     if(r==l||b==t||(r-l==or-ol&&b-t==ob-ot))return;
     int w=Math.round((r-l)/getResources().getDisplayMetrics().density),h=Math.round((b-t)/getResources().getDisplayMetrics().density);
     try{view.updateAppWidgetSize(new Bundle(),w,h,w,h);}catch(RuntimeException ignored){}
    });
    gap(body,9);button(body,"Gỡ tiện ích trong Arc",0,()->{forget(this);display();});gap(body,10);return;
   }
  }catch(RuntimeException ignored){}
  LinearLayout stream=page();
  stream.addView(info("Chọn tiện ích của "+label+" để xem thư ngay trong Arc. Nếu được hỏi, hãy chọn tài khoản và thư mục trong ứng dụng mail. Arc không hỏi mật khẩu."));gap(stream,16);
  int n=0;
  if(supported)try{
   for(AppWidgetProviderInfo i:manager.getInstalledProviders()){
    if(!valid(i)||(i.widgetCategory&AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN)==0)continue;
    String title=i.loadLabel(getPackageManager());
    button(stream,"Thêm  ·  "+(title==null?label:title),2,()->bind(i));gap(stream,10);n++;
   }
  }catch(RuntimeException ignored){}
  if(n==0)stream.addView(info("Máy chưa cung cấp tiện ích phù hợp cho Arc. Bấm nút phía trên để mở ứng dụng mail hoặc thêm tiện ích của ứng dụng đó từ màn hình chính."));
  else stream.addView(info("Android có thể yêu cầu cho phép tạo tiện ích. Dữ liệu và thao tác trong khung này do ứng dụng mail cung cấp."));
  if(id>0){gap(stream,12);button(stream,"Xóa liên kết cũ",0,()->{forget(this);display();});}
 }
 private void discard(){
  if(pending>0&&host!=null)try{host.deleteAppWidgetId(pending);}catch(RuntimeException ignored){}
  pending=-1;expected=null;
 }
 private void bind(AppWidgetProviderInfo info){
  if(pending>0)return;
  try{
   expected=info.provider;pending=host.allocateAppWidgetId();if(pending<=0)throw new IllegalStateException();
   Bundle options=new Bundle();options.putInt(AppWidgetManager.OPTION_APPWIDGET_HOST_CATEGORY,AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN);
   options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,310);options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,380);
   options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,430);options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,680);
   if(manager.bindAppWidgetIdIfAllowed(pending,expected,options)){proceed(true);return;}
   Intent i=new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,pending)
    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER,expected).putExtra(AppWidgetManager.EXTRA_APPWIDGET_OPTIONS,options);
   startActivityForResult(i,BIND);
  }catch(RuntimeException failed){fallback();}
 }
 private void fallback(){discard();note("Máy chưa cho phép thêm tiện ích. Bạn có thể mở ứng dụng mail trực tiếp.");}
 private void proceed(boolean setup){
  try{
   AppWidgetProviderInfo i=manager.getAppWidgetInfo(pending);if(!valid(i)||!i.provider.equals(expected)){fallback();return;}
   if(setup&&i.configure!=null){host.startAppWidgetConfigureActivityForResult(this,pending,0,CONFIG,null);return;}
   if(prefs.getInt(CHOSEN,-1)>0)forget(this);
   prefs.edit().putInt(CHOSEN,pending).apply();pending=-1;expected=null;display();
  }catch(RuntimeException failed){fallback();}
 }
 @Override protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if(pending<1||(code!=BIND&&code!=CONFIG))return;
  if(result!=RESULT_OK)discard();else proceed(code==BIND);
 }
}
