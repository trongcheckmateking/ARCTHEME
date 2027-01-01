package vn.luuly.arcplus;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.content.Context;
import static vn.luuly.arcplus.Panel.*;
final class ToolIcon extends View {
 static final int BACK=1,FORWARD=2,SETTINGS=3,BOOK=4,RESET=5,HEART=6,LIKED=7,SEARCH=8;
 private int type;
 void heart(boolean liked,String label){
  type=liked?LIKED:HEART;setSelected(liked);setFocusable(true);
  setContentDescription((liked?"Bỏ thích ":"Yêu thích ")+label);invalidate();
 }private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 ToolIcon(Panel a,int id,String label,Runnable onTap){
  super(a);type=id;setContentDescription(label);setBackground(a.shape(CARD,22,LINE));setOnClickListener(v->onTap.run());
  p.setColor(TEXT);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
 }
 @Override protected void onDraw(Canvas c){
  c.scale(getWidth()/42f,getHeight()/42f);c.translate(9,9);
  if(type==SEARCH){c.drawCircle(10,10,6.8f,p);c.drawLine(15,15,21,21,p);}
  else if(type==HEART||type==LIKED){
   p.setStyle(type==LIKED?Paint.Style.FILL:Paint.Style.STROKE);p.setColor(type==LIKED?0xffff83ac:0xffaeb8ca);
   Path h=new Path();h.moveTo(12,20);h.cubicTo(9,18,2,13,2,8);h.cubicTo(2,2,9,1,12,6);
   h.cubicTo(15,1,22,2,22,8);h.cubicTo(22,13,15,18,12,20);c.drawPath(h,p);
  }else if(type==SETTINGS){
   for(int j=0;j<3;j++){
    int y=5+7*j,x=j==1?8:16;
    c.drawLine(2,y,x-2.7f,y,p);c.drawLine(x+2.7f,y,22,y,p);c.drawCircle(x,y,2.65f,p);
   }
  }else if(type==BOOK){
    Path t=new Path();t.moveTo(5,21);t.lineTo(5,5);t.quadTo(5,3,7,3);t.lineTo(17,3);t.quadTo(19,3,19,5);
    t.lineTo(19,21);t.lineTo(12,16);t.close();c.drawPath(t,p);
  }else{
    if(type==FORWARD)c.scale(-1,1,12,12);
    c.drawLine(3,9,8,4,p);c.drawLine(3,9,8,14,p);
    Path t=new Path();t.moveTo(4,9);t.lineTo(13,9);t.cubicTo(24,9,23,20,14,20);t.lineTo(10,20);c.drawPath(t,p);
  }
 }
}
