package vn.luuly.arcwidgets;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.view.View;
import android.widget.RemoteViews;
import vn.luuly.arcplus.R;

public final class InboxWidget extends GlassWidget {
 static final int[] ROW={R.id.mrow0,R.id.mrow1,R.id.mrow2},WHO={R.id.msender0,R.id.msender1,R.id.msender2},
  WHEN={R.id.mtime0,R.id.mtime1,R.id.mtime2},BODY={R.id.mbody0,R.id.mbody1,R.id.mbody2};
 static final String NEXT="vn.luuly.arcwidgets.PAGE_MAIL";
 @Override int layout(){return R.layout.widget_inbox;}
 @Override boolean wide(){return true;}
 @Override RemoteViews views(Context c,int id){return render(c,id,MailListener.now(c),0);}
 @Override public void onReceive(Context c,Intent i){
  if(!NEXT.equals(i.getAction())){super.onReceive(c,i);return;}
  int id=i.getIntExtra("id",-1);
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  for(int owned:m.getAppWidgetIds(new ComponentName(c,InboxWidget.class)))if(id==owned){
   m.updateAppWidget(id,render(c,id,MailListener.now(c),i.getIntExtra("page",0)));return;
  }
 }
 RemoteViews render(Context c,int id,MailListener.Snapshot a,int page){
  RemoteViews v=super.views(c,id);
  boolean light=light(c);
  int ink=light?0xff102034:0xffffffff,sub=light?0xe9142c40:0xe6ebf7ff;
  PendingIntent mail=WidgetActions.open(c,id,"MAIL"),setup=WidgetActions.open(c,id,"MAILSETUP");
  boolean configured=!MailListener.pkg(c).isEmpty();
  v.setOnClickPendingIntent(R.id.widget_root,mail);
  v.setOnClickPendingIntent(R.id.action_button,WidgetActions.open(c,id,"COMPOSE"));
  v.setOnClickPendingIntent(R.id.mbox,configured?WidgetActions.open(c,id,"BOX"):setup);
  v.setTextColor(R.id.action_button,ink);v.setTextColor(R.id.mbox,ink);v.setTextColor(R.id.empty,sub);
  String pkg=MailListener.pkg(c);
  v.setImageViewResource(R.id.symbol,pkg.equals("com.google.android.gm")?R.drawable.luuly_gmail:pkg.equals("com.microsoft.office.outlook")?R.drawable.luuly_outlook:R.drawable.widget_mail_icon);
  v.setTextViewText(R.id.value,prefs(c).getString("mail_name","Mail"));
  v.setOnClickPendingIntent(R.id.value,mail);
  int count=a==null?0:a.rows.size(),pages=(count+2)/3;
  if(page<0||page>=pages)page=0;
  String label=a==null?"Thông báo gần đây":a.count+" thông báo"+(a.count>0?"   ·   "+a.time():"");
  if(pages>1){
   label=a.count+" thông báo    ·    Trang "+(page+1)+"/"+pages+"    ›    Tiếp";
   Intent turn=new Intent(c,InboxWidget.class).setAction(NEXT).putExtra("id",id).putExtra("page",(page+1)%pages);
   v.setOnClickPendingIntent(R.id.label,PendingIntent.getBroadcast(c,id,turn,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
  }else v.setOnClickPendingIntent(R.id.label,mail);
  v.setTextViewText(R.id.label,label);
  String empty=a==null?(MailListener.enabled(c)&&MailListener.granted(c)?"Đang kết nối với Android…":"Chạm để chọn ứng dụng mail và bật xem trước."):
    a.count==0?"Chưa có thông báo mới.\nChạm để mở ứng dụng mail.":prefs(c).getBoolean("mail_title",false)?"Ứng dụng đã ẩn nội dung.\nChạm để mở thư.":"Nội dung đang ẩn.\nChạm để chọn cách hiển thị.";
  v.setViewVisibility(R.id.empty,count==0?View.VISIBLE:View.GONE);
  v.setTextViewText(R.id.empty,empty);
  v.setOnClickPendingIntent(R.id.empty,a==null||(a.count>0&&!prefs(c).getBoolean("mail_title",false))?setup:mail);
  for(int i=0;i<3;i++){
   int index=page*3+i;
   MailListener.Row r=index<count?a.rows.get(index):null;
   v.setViewVisibility(ROW[i],r==null?View.INVISIBLE:View.VISIBLE);
   if(count==0)v.setViewVisibility(ROW[i],View.GONE);
   v.setTextViewText(WHO[i],r==null?"":r.title);v.setTextViewText(WHEN[i],r==null?"":MailListener.at(r.time));
   v.setTextViewText(BODY[i],r==null?"":r.text);v.setViewVisibility(BODY[i],r==null||r.text.isEmpty()?View.GONE:View.VISIBLE);
   v.setTextColor(WHO[i],ink);v.setTextColor(WHEN[i],sub);v.setTextColor(BODY[i],sub);
   v.setOnClickPendingIntent(ROW[i],r!=null&&r.open!=null?r.open:mail);
  }
  return v;
 }
}
