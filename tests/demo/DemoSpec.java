package vn.luuly.arcwidgets;

import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.io.*;
import java.util.*;

/** Render the 5.0 APK layouts with fixed demonstration data, using the exact compressed frames from Android. */
@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class DemoSpec {
 final Context c=RuntimeEnvironment.getApplication();
 int res(String type,String name){
  int id=c.getResources().getIdentifier(name,type,"vn.luuly.arcplus");assertTrue(type+"/"+name,id!=0);return id;
 }
 <T extends View>T find(View root,String name){T v=root.findViewById(res("id",name));assertNotNull(name,v);return v;}
 View widget(String what){return new RemoteViews("vn.luuly.arcplus",res("layout","widget_"+what)).apply(c,new FrameLayout(c));}
 void text(View v,String n,String t){TextView tv=find(v,n);tv.setText(t);}
 void image(View v,String n,Bitmap b){ImageView img=find(v,n);img.setVisibility(View.VISIBLE);img.setImageBitmap(b);}
 void paint(Canvas out,View v,int x,int y,int w,int h){
  int s=out.save();out.translate(x,y);
  v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
  v.layout(0,0,w,h);v.getViewTreeObserver().dispatchOnPreDraw();v.draw(out);out.restoreToCount(s);
 }
 static int size(byte[] p,int i){return (p[i]&255)|(p[i+1]&255)<<8|(p[i+2]&255)<<16|(p[i+3]&255)<<24;}
 Bitmap[] clip(int species,int pose,int gear)throws Exception{
  ArrayList<Bitmap> result=new ArrayList<>();
  try(InputStream in=c.getResources().openRawResource(res("drawable","pal_"+species+"_"+pose+"_"+gear))){
   byte[] p=in.readAllBytes();
   for(int i=12;i<p.length;){
    int n=size(p,i+4);
    if(p[i]=='A'&&p[i+1]=='N'&&p[i+2]=='M'&&p[i+3]=='F'){
     byte[] single=Arrays.copyOf(p,30+n-16);single[20]=16;
     for(int j=0;j<4;j++)single[4+j]=(byte)((single.length-8)>>(8*j));
     System.arraycopy(p,i+24,single,30,n-16);
     Bitmap b=BitmapFactory.decodeByteArray(single,0,single.length);assertNotNull(b);result.add(b);
    }
    i+=n+8+(n&1);
   }
  }
  return result.toArray(new Bitmap[0]);
 }
 @Test public void resourcesAndWidgets() throws Exception{
  int total=0;
  for(int k=0;k<4;k++)for(int p=0;p<5;p++)for(int g=0;g<3;g++){
   AnimatedImageDrawable a=(AnimatedImageDrawable)c.getDrawable(res("drawable","move_"+k+"_"+p+"_"+g));
   assertTrue(a.isRunning());assertEquals(-1,a.getRepeatCount());a.stop();
   Bitmap[] rows=clip(k,p,g);assertEquals(new int[]{40,14,12,18,10}[p],rows.length);
   ArrayList<Bitmap> distinct=new ArrayList<>();for(Bitmap frame:rows){boolean seen=false;for(Bitmap old:distinct)if(frame.sameAs(old)){seen=true;break;}if(!seen)distinct.add(frame);}assertTrue("sprite "+k+" pose "+p+" level "+g,distinct.size()>=(p==4?4:8));total+=rows.length;for(Bitmap b:rows)b.recycle();
  }
  assertEquals(1128,total);
  for(String name:new String[]{"battery","clock","day","date","countdown","storage"}){
   View v=widget(name);ImageView mini=find(v,"mini_pet");assertEquals(View.GONE,mini.getVisibility());
   mini.setVisibility(View.VISIBLE);
   for(int width:new int[]{396,480,960}){
    v.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(410,View.MeasureSpec.EXACTLY));
    v.layout(0,0,width,410);assertTrue(name,mini.getWidth()>0&&mini.getHeight()>0);
   }
  }
  System.out.println("Verified all 60 Android animations, 1128 decoded frames and six companion slots.");
 }
 void glow(Canvas c,int x,int y,float r,int color){
  Paint p=new Paint(3);
  p.setShader(new RadialGradient(x,y,r,color,color&0xffffff,Shader.TileMode.CLAMP));
  c.drawCircle(x,y,r,p);
 }
 @Test public void demo()throws Exception{
  View pin=widget("battery"),clock=widget("clock"),date=widget("date");
  View day=widget("day"),count=widget("countdown"),space=widget("storage");
  text(clock,"label","Đồng hồ");text(clock,"value","21:14");text(clock,"detail","Thứ Năm");text(clock,"secondary","31/12");
  text(date,"label","Thứ Năm");text(date,"value","31");text(date,"detail","12 / 2026");
  text(day,"label","Thứ Năm, 31 thg 12");text(day,"value","21:14");text(day,"day_alarm","Báo thức  06:30");text(day,"day_mail","Mail   3");
  text(day,"day_power","Pin   73%");text(pin,"detail","21:14 · Làm mới");
  text(count,"label","Năm mới");text(count,"value","Còn 1 ngày");text(count,"detail","01/01/2027   ·   Xem lịch");
  text(space,"label","Bộ nhớ máy");text(space,"value","112 GB trống");text(space,"detail","Đã dùng 56%  ·  Làm mới");
  ProgressBar st=find(space,"progress");st.setProgress(56);
  ProgressBar meter=find(pin,"progress");meter.setMax(100);
  final int W=1056,H=2152;
  Bitmap board=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888),base=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);
  base.eraseColor(0xff060b14);Canvas bg=new Canvas(base);
  glow(bg,1072,156,830,0xbe31457f);glow(bg,45,980,810,0xc5205e63);glow(bg,1020,1910,810,0xbb523b73);
  Canvas out=new Canvas(board);Paint pen=new Paint(3);pen.setTypeface(Typeface.create("sans-serif-medium",0));
  String[] labels={"Miu đi dạo","Vuốt ve Miu","Đậu chơi bóng khi sạc","Bông lim dim khi pin yếu","Trúc đi ngủ","Chạm để gọi Trúc dậy"};
  int[] lengths={40,18,36,22,21,25},species={0,0,1,2,3,3},poses={0,1,0,0,4,0},percent={73,73,64,15,86,86};
  int number=0;
  for(int i=0;i<labels.length;i++){
   int k=species[i],gear=k==3?2:1;
   Bitmap[] all=clip(k,poses[i],gear);
   Bitmap[] battery=i==2?clip(k,3,gear):all;
   // TIRED is rendered as a static portrait, exactly as on the low battery card.
   Bitmap low=null;
   if(i==3)low=PetPortrait.get(k,PetState.TIRED,gear);
   boolean plugged=i==2;
   text(pin,"label",plugged?"ĐANG SẠC":"PIN THIẾT BỊ");text(pin,"value",percent[i]+"%");meter.setProgress(percent[i]);
   text(day,"day_power",(plugged?"Sạc   ":"Pin   ")+percent[i]+"%");
   for(int j=0;j<lengths[i];j++){
    int ix=i==4?j/2:j;
    Bitmap current=all[ix%all.length];
    image(pin,"mini_pet",low!=null?low:battery[ix%battery.length]);
    for(View v:new View[]{clock,date,day,count,space})image(v,"mini_pet",current);
    out.drawBitmap(base,0,0,null);
    pen.setTextSize(45);pen.setColor(0xfff3f7ff);pen.setTextAlign(Paint.Align.LEFT);out.drawText(labels[i],48,88,pen);
    pen.setTextSize(28);pen.setColor(0xff9bf8da);pen.setTextAlign(Paint.Align.RIGHT);out.drawText("ARC 5.0   /   DỮ LIỆU MẪU",W-50,83,pen);
    paint(out,clock,40,141,976,312);paint(out,pin,40,475,476,454);paint(out,date,540,475,476,454);
    paint(out,day,40,951,976,370);paint(out,count,40,1343,976,357);paint(out,space,40,1722,976,380);
    if((i==1||i==5)&&j<7){
     pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(6);pen.setColor(0xffbaffed);pen.setAlpha(220-j*29);
     out.drawCircle(644,302,44+12*j,pen);pen.setStyle(Paint.Style.FILL);pen.setAlpha(255);
    }
    try(FileOutputStream stream=new FileOutputStream(String.format(Locale.ROOT,"frames/%03d.png",number++))){
     board.compress(Bitmap.CompressFormat.PNG,100,stream);
    }
   }
   for(Bitmap bmp:all)bmp.recycle();if(battery!=all)for(Bitmap bmp:battery)bmp.recycle();
  }
  assertEquals(162,number);
 }
}
