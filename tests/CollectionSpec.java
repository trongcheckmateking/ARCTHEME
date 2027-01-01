package vn.luuly.arcplus;
import static org.junit.Assert.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import android.graphics.*;
import java.io.*;
import java.util.*;
import static vn.luuly.arcplus.Atlas.*;

@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CollectionSpec {
 final Paint p=new Paint(3);
 final String[] marks={"zalo","chatgpt","youtube","gmail","phone","shopee","momo","telegram"};
 void text(Canvas c,String value,int x,int y,int size,int color){
  p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  c.drawText(value,x,y,p);
 }
 static void save(Bitmap b,String file)throws Exception{
  try(FileOutputStream out=new FileOutputStream("checks/"+file+".png")){assertTrue(b.compress(Bitmap.CompressFormat.PNG,100,out));}
  b.recycle();
 }
 @Test public void contactSheets()throws Exception{
  Art art=new Art(RuntimeEnvironment.getApplication());
  for(int section=0;section<3;section++){
   int start=ASTRONAUT+section*8;
   Bitmap board=Bitmap.createBitmap(1520,1456,Bitmap.Config.ARGB_8888);
   Canvas c=new Canvas(board);c.drawColor(0xff07090f);
   int tint=new int[]{0xffffbc7a,0xffffaecf,0xff9dfae8}[section];
   text(c,"ARC STUDIO     /     4.8",56,76,32,tint);
   text(c,new String[]{"Vũ trụ · Âm nhạc","Cắm trại · Vườn nhỏ","Nhật Bản · Lễ hội"}[section],52,172,82,Color.WHITE);
   text(c,"8 chủ đề   ·   48 kiểu",1070,164,37,0xffc2c9de);
   for(int i=0;i<8;i++){
    int f=start+i,x=50+(i%2)*722,y=225+(i/2)*298;
    GlassStyle s=GlassStyle.preset(Themes.first(f));
    p.setColor(0xff151821);c.drawRoundRect(x,y,x+698,y+276,33,33,p);
    text(c,Themes.name(s),x+30,y+58,40,0xfff7f9fc);
    for(int j=0;j<4;j++){
     int l=x+23+j*166;
     Bitmap image=art.render("luuly_"+marks[j+(i%2)*4],s);
     c.drawBitmap(image,null,new Rect(l,y+84,l+153,y+237),p);image.recycle();
    }
   }
   save(board,new String[]{"vu-tru","cam-trai","nhat-ban"}[section]);
  }
 }
 @Test public void newTagsAndPresets()throws Exception{
  int china=0,world=0,fresh=0;
  Set<Integer> tabs=new HashSet<>();for(int i:navigation)assertTrue(tabs.add(i));
  assertEquals(sections.length,tabs.size());
  for(int f=0;f<Themes.all.length;f++){
   if(in(f,CN))china++;if(in(f,WORLD))world++;if(in(f,0))fresh++;
   assertEquals(in(f,0),in(f,COSMOS)||in(f,MUSIC)||in(f,CAMP)||in(f,GARDEN)||in(f,JAPAN)||in(f,FEST));
   if(f<CLOISON)continue;
   assertFalse(in(f,CN)&&in(f,WORLD));
   assertEquals(6,Themes.size(f));assertNotNull(texture(f));
   Set<String> titles=new HashSet<>();Set<Boolean> states=new HashSet<>();
   for(int j=0;j<6;j++){
    GlassStyle style=GlassStyle.preset(Themes.index(f,j));states.add(style.pale());
    assertTrue(titles.add(style.title()));assertEquals(style.encode(),GlassStyle.decode(style.encode()).encode());
   }
   assertEquals("Light and dark "+Themes.all[f].name,2,states.size());
   GlassStyle preset=GlassStyle.preset(Themes.first(f));Bitmap a=Finish.base(preset.adjust(8,0)),b=Finish.base(preset.adjust(8,99));
   assertFalse("Texture control "+Themes.name(preset),a.sameAs(b));
   assertEquals(0,Color.alpha(a.getPixel(0,0)));
   assertEquals(0,Color.alpha(a.getPixel(239,239)));
   assertEquals(Themes.all[f].name,new WidgetTheme(preset.encode()).name());
  }
  assertEquals(16,china);assertEquals(16,world);assertEquals(24,fresh);
  for(int cat:new int[]{PETS,BAKERY,FANTASY,PIXELART,OCEAN,ROBOT,SEASONS,COSMOS,MUSIC,CAMP,GARDEN,JAPAN,FEST}){
   int total=0;for(int f=0;f<Themes.all.length;f++)if(in(f,cat))total++;
   assertEquals(cat>=PIXELART?4:8,total);
  }
  assertEquals(SHIBA,ThemeFinder.results("柴犬").get(0).f);
  assertEquals(BOBA,ThemeFinder.results("tra sua").get(0).f);
  assertEquals(PORTAL,ThemeFinder.results("portal").get(0).f);
  assertEquals(DUN,ThemeFinder.results("敦煌").get(0).f);
  assertEquals(CLOISON,ThemeFinder.results("景泰蓝").get(0).f);
  assertEquals(HARBOR,ThemeFinder.results("Hong Kong").get(0).f);
  assertEquals(GEAR,ThemeFinder.results("steampunk").get(0).f);
  assertEquals(STAINED,ThemeFinder.results("stained glass").get(0).f);
  assertEquals(POCKET,ThemeFinder.results("máy game").get(0).f);
 }
}
