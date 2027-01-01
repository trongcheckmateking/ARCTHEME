package vn.luuly.arcplus;
import android.graphics.Color;

public final class Palette {
 public static final String[] names={"Băng hà","Biển sâu","Lam điện","Chàm","Oải hương","Thạch anh","Dâu tằm","Sakura","Hồng đào","San hô","Lửa hồng","Cam đất","Mật ong","Nắng sớm","Chanh non","Trà xanh","Ngọc bích","Bạc hà","Đầm phá","Hoàng hôn","Cầu vồng","Khói bạc","Than chì","Cà phê"};
 private static final int[][] bases={
  {0x67c4ff,0x93f2ff},{0x2564e9,0x14d4cc},{0x365eff,0x50aeff},{0x4e40d2,0x8c9eff},
  {0xae6eff,0x979dff},{0x9547cf,0xea9eff},{0xcf3183,0x9b4df7},{0xf97eb1,0xffb9da},
  {0xf8658c,0xffc090},{0xff5450,0xff9a90},{0xf22e3c,0xee636e},{0xe36a2d,0xff9748},
  {0xe49413,0xffc141},{0xf8b413,0xffed81},{0x9abf29,0xe1f85f},{0x228e57,0x9bdb7b},
  {0x00a675,0x42eeb6},{0x31dabd,0x67f2ff},{0x04a9ae,0x5397f1},{0xf27648,0xaf53b9},
  {0x6a6cfc,0xff89bb},{0x9bb8ca,0xf1f6fc},{0x505462,0x919eb1},{0xaa6f4c,0xf6c893}};
 public static int mix(int a,int b,float t){return Color.rgb(Math.round(Color.red(a)*(1-t)+Color.red(b)*t),Math.round(Color.green(a)*(1-t)+Color.green(b)*t),Math.round(Color.blue(a)*(1-t)+Color.blue(b)*t));}
 public static int chip(int i,int stop){return 0xff000000|bases[i][stop];}
 public static int[] pair(int i,boolean light){
  int a=chip(i,0),b=chip(i,1);
  return light?new int[]{mix(b,0xffffffff,.76f),mix(a,0xffffffff,.41f)}:new int[]{mix(a,0xff131624,.48f),mix(b,0xff030912,.86f)};
 }
 public static int[] current(android.content.Context c){
  String saved=c.getSharedPreferences("local",0).getString("look","");
  GlassStyle s=saved.isEmpty()?GlassStyle.preset(9):GlassStyle.decode(saved);
  boolean pale=s.custom()?ink(s.top(),s.bottom())==0xff101c31:s.pale();
  return new int[]{s.swatch,s.top(),s.bottom(),pale?1:0};
 }
 static GlassStyle look(int i,boolean light){
  int[] p=pair(i,light);int glyph=light?mix(chip(i,0),0xff020819,.64f):mix(chip(i,1),0xffffffff,.35f);
  return GlassStyle.preset(light?10:11).colors(p[0],p[1],i).withTint(glyph).adjust(1,88);
 }
 static int ink(int a,int b){return Color.luminance(mix(a,b,.5f))>.26f?0xff101c31:0xfff4fbff;}
}
