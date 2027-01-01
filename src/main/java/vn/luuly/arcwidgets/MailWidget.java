package vn.luuly.arcwidgets;
import vn.luuly.arcplus.R;
import android.content.Context;
import android.widget.RemoteViews;

public final class MailWidget extends ActionCard {
 @Override RemoteViews views(Context c,int id){
  String name=prefs(c).getString("mail_name","Mail");
  MailListener.Snapshot a=MailListener.now(c);
  String title=name,detail="Chạm để mở hộp thư",eyebrow="HỘP THƯ";
  if(a!=null){
   eyebrow=name.toUpperCase(java.util.Locale.ROOT);
   title=a.count==0?"Không có thông báo":a.count+" thông báo";
   detail=a.count==0?"Chạm để mở hộp thư":"Mới nhất lúc "+a.time();
   if(!a.title.isEmpty()&&prefs(c).getBoolean("mail_title",false))detail=a.time()+"   "+a.title;
  }else if(MailListener.enabled(c))detail=MailListener.granted(c)?"Chờ dịch vụ kết nối":"Chưa cấp quyền thông báo";
  int icon=MailListener.pkg(c).equals("com.google.android.gm")?R.drawable.luuly_gmail:MailListener.pkg(c).equals("com.microsoft.office.outlook")?R.drawable.luuly_outlook:R.drawable.widget_mail_icon;
  MailListener.Row row=a!=null&&!a.rows.isEmpty()?a.rows.get(0):null;
  if(row!=null&&prefs(c).getBoolean("mail_body",false)){
   eyebrow=name+"   ·   "+MailListener.at(row.time);title=row.title;detail=row.text.isEmpty()?"Chạm để mở thư":row.text;
  }
  RemoteViews v=card(c,id,icon,eyebrow,title,detail,"Soạn thư");
  v.setOnClickPendingIntent(R.id.widget_root,row!=null&&row.open!=null&&prefs(c).getBoolean("mail_body",false)?row.open:WidgetActions.open(c,id,"MAIL"));
  v.setOnClickPendingIntent(R.id.action_button,WidgetActions.open(c,id,"COMPOSE"));return v;
 }
}
