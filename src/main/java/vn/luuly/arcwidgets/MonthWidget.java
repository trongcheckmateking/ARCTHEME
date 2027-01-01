package vn.luuly.arcwidgets;
import android.content.*;
import android.graphics.*;
import android.widget.RemoteViews;
import java.util.Calendar;
import vn.luuly.arcplus.R;

public final class MonthWidget extends GlassWidget {
 @Override int layout(){return R.layout.widget_month;}
 @Override boolean wide(){return true;}
 @Override RemoteViews views(Context c,int id){
  RemoteViews v=super.views(c,id);Calendar now=Calendar.getInstance();
  int day=now.get(Calendar.DAY_OF_MONTH),month=1+now.get(Calendar.MONTH),year=now.get(Calendar.YEAR);
  String name="Tháng "+month+" · "+year;
  v.setTextViewText(R.id.value,name);v.setTextViewText(R.id.label,"Hôm nay  "+day+"/"+month);
  v.setContentDescription(R.id.grid_month,"Hôm nay, ngày "+day+" "+name);
  v.setOnClickPendingIntent(R.id.widget_root,WidgetActions.open(c,id,"DATE"));
  v.setImageViewBitmap(R.id.grid_month,grid(now,light(c)));return v;
 }
 static Bitmap grid(Calendar now,boolean light){
  Calendar start=(Calendar)now.clone();start.set(Calendar.DAY_OF_MONTH,1);
  int offset=(start.get(Calendar.DAY_OF_WEEK)+5)%7,n=start.getActualMaximum(Calendar.DAY_OF_MONTH);
  Bitmap b=Bitmap.createBitmap(630,336,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(b);
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setTypeface(Typeface.create("sans-serif-medium",0));p.setTextAlign(Paint.Align.CENTER);
  int ink=light?0xff122338:0xfff5fbff,accent=light?0xff00615e:0xff8bf8de;
  p.setTextSize(24);String[] days={"T2","T3","T4","T5","T6","T7","CN"};
  for(int j=0;j<7;j++){p.setColor(j<5?ink:accent);canvas.drawText(days[j],45+90*j,27,p);}
  p.setTextSize(27);float dy=292f/((offset+n+6)/7);
  for(int i=1;i<=n;i++){
   int z=offset+i-1;float x=45+90*(z%7),y=40+dy*(.5f+z/7);boolean today=i==now.get(Calendar.DAY_OF_MONTH);
   if(today){p.setColor(accent);canvas.drawCircle(x,y,23,p);}
   p.setColor(today?(light?0xffffffff:0xff142438):z%7>4?accent:ink);
   canvas.drawText(""+i,x,y+9,p);
  }
  return b;
 }
}
