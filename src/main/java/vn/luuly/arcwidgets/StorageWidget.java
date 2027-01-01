package vn.luuly.arcwidgets;

import android.content.*;
import android.app.PendingIntent;
import android.os.StatFs;
import android.os.Environment;
import android.text.format.Formatter;
import android.widget.RemoteViews;
import vn.luuly.arcplus.R;

public final class StorageWidget extends GlassWidget {
 static final String REFRESH="vn.luuly.arcwidgets.REFRESH_STORAGE";
 @Override int layout(){return R.layout.widget_storage;}
 @Override boolean wide(){return true;}
 static int percent(long free,long total){
  return total<=0?0:Math.min(100,Math.max(0,(int)Math.round(100.0*(total-free)/total)));
 }
 @Override RemoteViews views(Context c,int id){
  RemoteViews v=super.views(c,id);
  long free=-1,total=0;
  try{
   StatFs d=new StatFs(Environment.getDataDirectory().getAbsolutePath());
   free=d.getAvailableBytes();total=d.getTotalBytes();
  }catch(RuntimeException unavailable){ /* The settings shortcut still works. */ }
  if(total>0&&free>=0&&free<=total){
   int used=percent(free,total);
   v.setTextViewText(R.id.value,Formatter.formatShortFileSize(c,free)+" trống");
   v.setTextViewText(R.id.detail,"Đã dùng "+used+"%  ·  Làm mới");
   v.setViewVisibility(R.id.progress,android.view.View.VISIBLE);
   v.setProgressBar(R.id.progress,100,used,false);
  }else{
   v.setTextViewText(R.id.value,"Mở cài đặt");
   v.setViewVisibility(R.id.progress,android.view.View.INVISIBLE);
  }
  v.setTextColor(R.id.detail,light(c)?0xff18484a:0xffc8ffee);
  v.setOnClickPendingIntent(R.id.widget_root,WidgetActions.open(c,id,"STORAGE"));
  v.setOnClickPendingIntent(R.id.detail,PendingIntent.getBroadcast(c,id,new Intent(c,StorageWidget.class).setAction(REFRESH),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
  return v;
 }
 @Override public void onReceive(Context c,Intent i){
  if(REFRESH.equals(i.getAction())){update(c,this);return;}super.onReceive(c,i);
 }
}
