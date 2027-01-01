package vn.luuly.arcplus;
import java.io.*;
import java.util.*;
import java.nio.file.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import org.json.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class WebSpec {
 final java.nio.file.Path to=Paths.get("checks/web");
 String col(int color){return String.format(Locale.ROOT,"#%06x",color & 0xffffff);}
 void save(Bitmap b,String name)throws Exception{
  try(FileOutputStream out=new FileOutputStream(to.resolve("img/"+name+".webp").toFile())){
   if(!b.compress(Bitmap.CompressFormat.WEBP_LOSSY,90,out))throw new IOException(name);
  } b.recycle();
 }
 @Test public void export()throws Exception {
  Files.createDirectories(to.resolve("img/set"));Files.createDirectories(to.resolve("img/back"));
  Art art=new Art(RuntimeEnvironment.getApplication());
  JSONArray fs=new JSONArray(),rs=new JSONArray(),cs=new JSONArray();
  for(int i=0;i<Palette.names.length;i++)cs.put(new JSONArray().put(Palette.names[i]).put(col(Palette.chip(i,0))).put(col(Palette.chip(i,1))));
  for(int i=0;i<Themes.all.length;i++){
   Themes.Set a=Themes.all[i];JSONArray ids=new JSONArray(),tags=new JSONArray();
   for(int k=0;k<Themes.size(i);k++)ids.put(Themes.index(i,k));
   for(int k=0;k<Atlas.sections.length;k++)if(Atlas.in(i,k))tags.put(k);
   fs.put(new JSONObject().put("name",a.name).put("detail",a.detail).put("accent",col(a.accent)).put("keywords",Atlas.keywords[i]).put("ids",ids).put("tags",tags));
  }
  for(int i=0;i<Themes.TOTAL;i++){
   GlassStyle s=GlassStyle.preset(i);int f=Themes.family(i);
   rs.put(new JSONObject().put("name",s.title()).put("family",f).put("top",col(s.top())).put("bottom",col(s.bottom())).put("ink",s.tint==null?"":col(s.tint)).put("bright",s.pale()).put("size",s.size).put("lift",f>=Atlas.CLOISON?Atelier.lift(f):0));
   if(f<Atlas.ASTRONAUT&&!"all".equals(System.getenv("ARC_WEB")))continue;
   if(i==Themes.first(f))for(int mode=0;mode<2;mode++){
    Bitmap bg=Bitmap.createBitmap(680,322,Bitmap.Config.ARGB_8888);Drawable d=Cover.of(s,0,mode>0);d.setBounds(0,0,680,322);d.draw(new Canvas(bg));save(bg,"back/f"+f+(mode==0?"":"b"));
   }
   Bitmap b=Bitmap.createBitmap(600,600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(b);
   for(int j=0;j<=8;j++){
    int x=j%3*200,y=j/3*200;
    Bitmap img=j==8?art.background(s):art.render(ThemeSpec.logos[j],s);
    c.drawBitmap(img,null,new Rect(x,y,x+200,y+200),new Paint(3));img.recycle();
   }
   save(b,"set/"+i);
  }
  Files.write(to.resolve("themes.js"),("const catalog="+new JSONObject().put("families",fs).put("recipes",rs).put("colors",cs).put("categories",new JSONArray(Atlas.sections))+";").getBytes("UTF-8"));
 }
}
