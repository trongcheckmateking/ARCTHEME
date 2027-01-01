package vn.luuly.arcwidgets;

import android.graphics.*;
import android.content.Context;
import android.view.View;
import java.io.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static vn.luuly.arcwidgets.MewOptions.*;
import static vn.luuly.arcwidgets.PetState.*;
import static org.junit.Assert.*;

/** Optional native contact sheet. Uses simulated time and levels for repeatable release previews. */
@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class MeterBoardSpec {
 private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
 void text(Canvas g,String s,int x,int y,int size,int col,boolean strong,boolean center){
  pen.setShader(null);pen.setColor(col);pen.setTextAlign(center?Paint.Align.CENTER:Paint.Align.LEFT);
  pen.setTypeface(Typeface.create(strong?"sans-serif-medium":"sans-serif",strong?Typeface.BOLD:Typeface.NORMAL));
  pen.setTextSize(size);g.drawText(s,x,y,pen);
 }
 @Test public void render() throws Exception{
  Context c=RuntimeEnvironment.getApplication();
  File dir=new File("checks/board");assertTrue(dir.isDirectory()||dir.mkdirs());
  MewFace[] faces=new MewFace[8];ArcGauge.Art[] art=new ArcGauge.Art[8];
  MewOptions[] o=new MewOptions[8];PetState[] pals=new PetState[8];
  for(int i=0;i<8;i++){
   o[i]=new MewOptions();o[i].size=78;o[i].tint=new int[]{0,1,2,3,3,2,1,0}[i];
   o[i].set(SKIN,i);o[i].set(GEAR,new int[]{2,1,3,1,1,3,2,1}[i]);
   o[i].set(EXTRA,new int[]{1,2,0,0,2,0,0,0}[i]);
   pals[i]=new PetState(store(c),new int[]{0,1,2,3,1,0,3,2}[i],System.currentTimeMillis());
   faces[i]=new MewFace(c);art[i]=new ArcGauge.Art();
  }
  Bitmap bmp=Bitmap.createBitmap(900,1112,Bitmap.Config.ARGB_8888);Canvas g=new Canvas(bmp);
  Shader bg=new LinearGradient(0,0,840,1160,new int[]{0xff10202b,0xff05080f,0xff0a0c19},null,Shader.TileMode.CLAMP);

  for(int frame=0;frame<144;frame++){
   double t=frame/24d;boolean plug=frame>=24&&frame<120;
   int pct=frame<24?12:frame>=120?92:12+(int)Math.round(80*(.5-.5*Math.cos(Math.PI*(frame-24)/96.)));
   pen.setShader(bg);pen.setAlpha(255);g.drawPaint(pen);
   text(g,"ARC STUDIO   /   5.0",52,59,24,0xff9affdf,true,false);
   text(g,"Mew 2.0",52,135,60,0xfff6faff,true,false);
   text(g,"8 kiểu pin động",52,184,32,0xffbccbda,false,false);
   int active=plug?0xff91ffdd:pct<20?0xffffad8f:0xffabcfff;
   pen.setColor(active);g.drawCircle(630,123,7,pen);
   text(g,plug?"Đang sạc":pct<20?"Pin yếu":"Đã rút sạc",652,132,30,active,true,false);
   text(g,"Mô phỏng",653,169,24,0xffaab8cd,false,false);
   for(int i=0;i<8;i++){
    int cx=i%2==0?239:661,cy=318+i/2*211;
    MewFace f=faces[i];int pose=frame<24?TIRED:frame>=120?LOVE:(frame/24+i)%2==0?NORMAL:FUN;
    f.show(o[i],pals[i],pct,plug,true,pose,false);f.gauge.setVisibility(View.INVISIBLE);f.value.setVisibility(View.INVISIBLE);
    f.measure(0,0);f.layout(0,0,f.getMeasuredWidth(),f.getMeasuredHeight());assertTrue(f.getWidth()<409);
    int x=cx-f.getWidth()/2,y=cy-f.getHeight()/2;
    g.save();g.translate(x,y);f.draw(g);
    // The offscreen TextView may defer construction of its Layout until attachment.
    String val=f.value.getText().toString();assertEquals(pct+"%",val);
    text(g,val,(f.value.getLeft()+f.value.getRight())/2+3,f.getHeight()/2+14,
      (int)f.value.getTextSize(),f.value.getCurrentTextColor(),true,true);
    g.translate(f.gauge.getLeft(),f.gauge.getTop());
    art[i].draw(g,f.gauge.getWidth(),f.gauge.getHeight(),i,pct,plug,pct<=15&&!plug?0xffff977d:o[i].color(),t,70);
    g.restore();
    text(g,SKINS[i],cx,cy+110,30,0xffdfe8f4,false,true);
   }
   try(FileOutputStream file=new FileOutputStream(new File(dir,"f"+frame+".png"))){
    assertTrue(bmp.compress(Bitmap.CompressFormat.PNG,100,file));
   }
  }
 }
}
