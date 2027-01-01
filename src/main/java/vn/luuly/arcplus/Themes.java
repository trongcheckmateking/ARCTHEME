package vn.luuly.arcplus;

import android.graphics.Color;

/** The first twelve material IDs are the original glass recipes. New IDs are append-only. */
final class Themes {
 static final int GLASS=0, CLAY=1, NEON=2, PAPER=3, INK=4, PIXEL=5, METAL=6, STICKER=7;
 static final int[] CLASSIC={9,8,6,7,10,11,0,1,2,3,4,5};
 static final class Pick {
  final String title;
  final int top,bottom,curve;
  final Integer ink;
  Pick(String title,int a,int b,int t,int curve){
   this.title=title;this.top=a|0xff000000;this.bottom=b|0xff000000;
   this.ink=t<0?null:Integer.valueOf(t|0xff000000);this.curve=curve;
  }
 }
 static final class Set {
  final String name,detail;
  final int accent;
  final Pick[] items;
  Set(String name,String detail,int accent,Pick... picks){
   this.name=name;this.detail=detail;this.accent=accent|0xff000000;items=picks;
  }
 }
 static final Set[] all=Atlas.append(new Set[]{
  new Set("Lưu Ly","Kính trong, ánh sáng khúc xạ",0x70f0df),
  new Set("Đất sét","Khối mềm với logo nổi",0xe4acf9,
   new Pick("Kẹo mây",0xe7bdff,0x966ad9,0xfff4fc,5),
   new Pick("Bạc hà",0xaff6d9,0x59c8bc,0x114d59,6),
   new Pick("Đào sữa",0xffcb9f,0xf17b84,0xfff5dc,4),
   new Pick("Việt quất",0x7fa6fe,0x3647ad,0xe6f1ff,9)),
  new Set("Neon","Ống sáng và quầng màu",0x50ece9,
   new Pick("Điện xanh",0x0c2032,0x03091b,0x49fbff,3),
   new Pick("Hồng tím",0x281232,0x130b24,0xff54b4,6),
   new Pick("Dạ quang",0x17261a,0x07150e,0xc3ff51,0),
   new Pick("Cực tím",0x191337,0x08051c,0xb588ff,9)),
  new Set("Cắt giấy","Từng lớp giấy và nếp gấp",0xff9f7e,
   new Pick("Cam gạch",0xffcf86,0xe5533a,0xfff7dc,1),
   new Pick("Đại dương",0x97e0ee,0x144ea7,0xf7fcff,2),
   new Pick("Rừng tre",0xaade9d,0x14746d,0xfff9d0,0),
   new Pick("Hoa khô",0xf0c8ff,0x9251a0,0xfff0f7,5)),
  new Set("Đơn sắc","Mảng màu phẳng, ít chi tiết",0xcfd6e3,
   new Pick("Mực đen",0x151618,0x151618,0xfafafa,9),
   new Pick("Phấn trắng",0xf6f4ef,0xf6f4ef,0x111317,3),
   new Pick("Xanh đêm",0x0d2243,0x10213b,0x9fd7ff,0),
   new Pick("Hổ phách",0xffda6b,0xffca54,0x372513,9)),
  new Set("Pixel","Ô vuông và bóng đổ 8-bit",0xf6c958,
   new Pick("Máy game",0x6356bb,0x2e226b,0xffde5a,2),
   new Pick("Lá non",0xc1d976,0x91bb59,0x17362e,1),
   new Pick("Kẹo đỏ",0xff715f,0xbf275b,0xffffcd,4),
   new Pick("Băng lam",0x315e9e,0x0d254e,0x8af8ff,6)),
  new Set("Titan","Kim loại xước và nét khắc",0xadc7df,
   new Pick("Bạc xước",0xf3f7ff,0x707c92,0x283446,3),
   new Pick("Than chì",0x586478,0x141923,0xeaf2ff,2),
   new Pick("Vàng hồng",0xffdbc7,0xb96c62,0x512325,6),
   new Pick("Đồng thau",0xffeaad,0x906226,0x3f2812,9)),
  new Set("Sticker","Viền bế ôm sát logo",0xff91ae,
   new Pick("Nguyên bản",0xffffff,0xfff9ed,-1,4),
   new Pick("Pop hồng",0xffaad7,0xfa67a7,0x3d1d68,6),
   new Pick("Chanh soda",0xfafa79,0xbeef56,0x142b4b,3),
   new Pick("Ngọc lam",0x87ffe3,0x58c8f7,0x102132,4))
 });
 static final int TOTAL=40+(all.length-8)*6;
 static int family(int id){return id<12?GLASS:id<40?1+(id-12)/4:8+(id-40)/6;}
 static int family(GlassStyle s){return family(s.material);}
 static boolean isGlass(GlassStyle s){return s.material<12;}
 static int size(int family){return family==0?12:all[family].items.length;}
 static int index(int family,int pos){return family==0?CLASSIC[pos]:family<8?12+(family-1)*4+pos:40+(family-8)*6+pos;}
 static Pick pick(int id){return all[family(id)].items[id<40?(id-12)%4:(id-40)%6];}
 static GlassStyle style(int id){
  Pick p=pick(id);int group=family(id);if(group>=8)return Atlas.preset(id,group,p);
  int depth=65, texture=50, rim=100,sh=96,scale=93;
  switch(group){
   case INK:depth=0;texture=0;rim=0;sh=0;break;
   case NEON:depth=76;rim=80;texture=73;break;
   case PAPER:depth=68;texture=63;scale=85;break;
   case STICKER:depth=64;texture=68;scale=94;break;
   case CLAY:depth=83;rim=106;texture=57;scale=87;break;
   case METAL:depth=70;texture=75;scale=87;break;
   case PIXEL:depth=60;rim=88;texture=51;scale=91;break;
  }
  return new GlassStyle(p.ink,p.curve,100,100,scale,0,0,id,depth,texture,135,0,0,-1,rim,sh,0,0,-1,47);
 }
 static int[] colors(int id){
  Pick p=pick(id);return new int[]{p.top,Palette.mix(p.top,p.bottom,.5f),p.bottom};
 }
 static String name(GlassStyle g){return all[family(g)].name;}
 static int first(int family){return index(family,0);}
 static int featured(int family,int filter){
  for(int i=0;i<size(family);i++){
   int id=index(family,i);if(filter==0||(filter==1&&!GlassStyle.preset(id).pale())||(filter==2&&GlassStyle.preset(id).pale()))return id;
  }
  return -1;
 }
 static GlassStyle palette(GlassStyle base,int id,boolean light){
  GlassStyle g=Palette.look(id,light);
  if(isGlass(base))return g.geometry(base);
  int[] pair=Palette.pair(id,light);
  return base.center(0).colors(pair[0],pair[1],id).withTint(g.tint);
 }
 static String label(GlassStyle g,int idx,String standard){
  if(family(g)>=8){if(idx==8)return Atlas.texture(family(g));if(idx==7)return "Độ nổi khối";if(idx==2)return "Cường độ sáng";}
  switch(family(g)){
   case CLAY:if(idx==7)return "Độ phồng";if(idx==8)return "Độ mềm";break;
   case NEON:if(idx==7)return "Quầng sáng";if(idx==8)return "Lõi sáng";break;
   case PAPER:if(idx==7)return "Độ tách lớp";if(idx==8)return "Vân giấy";break;
   case PIXEL:if(idx==7)return "Độ dày khối";if(idx==8)return "Cỡ điểm ảnh";break;
   case METAL:if(idx==7)return "Độ khắc";if(idx==8)return "Vân xước";break;
   case STICKER:if(idx==7)return "Độ lệch bóng";if(idx==8)return "Độ dày nét mực";if(idx==10)return "Bề rộng viền bế";if(idx==1)return "Độ đậm viền";break;
   case INK:if(idx==10)return "Viền mảnh";break;
  }
  return standard;
 }
 static int[] controls(int f){
  switch(f){
   case INK:return new int[]{1,10,11};
   case PIXEL:return new int[]{8,7,10,11,1,2,9};
   case STICKER:return new int[]{10,8,7,11,1,9};
   default:return new int[]{7,8,10,11,1,2,9};
  }
 }
}
