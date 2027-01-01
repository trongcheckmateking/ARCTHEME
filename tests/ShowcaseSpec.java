package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.graphics.*;
import java.io.*;
@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class ShowcaseSpec {
 static final int WHITE=0xfff5f9fe, GRAY=0xffadb8ca, CYAN=0xff84f7df;
 final Paint p=new Paint(3);
 Art art;
 Canvas c;
 Bitmap board;
 void start(int w,int h,String title,String line){
  board=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
  c=new Canvas(board);c.drawColor(0xff06070b);p.setTypeface(Typeface.create("sans-serif-medium",0));
  text("A R C    S T U D I O    /    4.8",52,74,35,CYAN);
  text(title,48,171,79,WHITE);text(line,51,233,36,GRAY);
 }
 void text(String name,int x,int y,int size,int color){
  p.setTextSize(size);p.setColor(color);c.drawText(name,x,y,p);
 }
 void icon(String key,GlassStyle style,int x,int y,int size)throws Exception{
  Bitmap img=art.render("luuly_"+key,style);p.setColor(WHITE);c.drawBitmap(img,null,new Rect(x,y,x+size,y+size),p);img.recycle();
 }
 void save(String name)throws Exception{
  try(FileOutputStream out=new FileOutputStream("checks/"+name+".png")){out.write(Art.png(board));}board.recycle();
 }
 @Test public void nativeArtComparison()throws Exception{
  art=new Art(RuntimeEnvironment.getApplication());
  String[] names={"zalo","chatgpt","youtube","gmail","phone","shopee"};
  start(2640,280+41*286,"164 chủ đề icon","Mỗi bộ hiển thị một kiểu mẫu trên Zalo, ChatGPT và YouTube.");
  for(int n=0;n<Themes.all.length;n++){
   int f=(n+8)%Themes.all.length,x=41+n%4*644,y=285+n/4*286;
   GlassStyle style=GlassStyle.preset(Themes.first(f));
   p.setColor(0xff101219);c.drawRoundRect(x,y,x+616,y+263,34,34,p);
   text(Themes.name(style),x+23,y+53,41,WHITE);
   for(int j=0;j<3;j++)icon(names[j],style,x+20+195*j,y+67,182);
  }
  save("catalog");
  start(1724,282+8*308,"Bộ sưu tập Arc 4.3","Mỗi hàng có sáu phối màu với logo của sáu ứng dụng.");
  for(int f=Atlas.FLUTE;f<=Atlas.METEOR;f++){
   int y=278+(f-Atlas.FLUTE)*308;
   text(Themes.all[f].name,50,y+53,48,WHITE);
   for(int j=0;j<6;j++)icon(names[j],GlassStyle.preset(Themes.index(f,j)),50+j*275,y+70,232);
  }
  save("arc43-new");
  start(1724,282+8*308,"Mềm, cứng và bóng","6 kiểu của mỗi bộ trên 6 ứng dụng quen thuộc");
  for(int f=8;f<=15;f++){
   int y=278+(f-8)*308;
   text(Themes.all[f].name,50,y+53,48,WHITE);
   for(int j=0;j<6;j++)icon(names[j],GlassStyle.preset(Themes.index(f,j)),50+j*275,y+70,232);
  }
  save("focus");
  for(int b=0;b<6;b++){
   board=Bitmap.createBitmap(1500,2000,Bitmap.Config.ARGB_8888);c=new Canvas(board);c.drawColor(b%2==0?0xff252536:0xffe9e8ea);
   for(int n=0;n<8;n++){
    int f=8+b*8+n;text(Themes.all[f].name,45,n*250+40,36,b%2==0?WHITE:0xff191929);
    for(int j=0;j<6;j++)icon(names[j],GlassStyle.preset(Themes.index(f,j)),30+j*247,n*250+46,196);
   }
   save("sheet"+b);
  }
 }
}
