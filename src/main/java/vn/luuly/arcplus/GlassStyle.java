package vn.luuly.arcplus;

import android.graphics.Color;

/** Keys 0–5 and the first eight encoded values keep the 3.0 preset format. */
final class GlassStyle {
 final Integer tint;
 final int rim,shadow,rotation,middle,direction,stop;
 final int curve,opacity,light,size,x,y,material;
 final int depth,prism,angle,first,last,swatch;
 static final String[] titles={"Lưu ly","Cực quang","Sứ trắng","Hoàng hôn","Đêm xanh","Hoa đào","Nguyên sắc","Đêm sâu","Trong sáng","Trong tối","Nhuộm sáng","Nhuộm tối"};
 static final int[][] palette={{0x321b5460,0x22357085,0x15091d38},{0xd2584bc8,0x974e96e2,0xb32bd8b8},{0xfffbfeff,0xf5e9f4fa,0xd3bacbdf},{0xe7db7048,0xc76c2948,0xde32223f},{0xf92d435b,0xf110192c,0xf0050b1a},{0xfcd372a0,0xd8ab5db7,0xeb604998},
  {0xd6fdfeff,0x96d6eeee,0xafb2d2ef},{0xf92b2e36,0xf6171920,0xfd070910},{0xaaf7fcff,0x6bf3faff,0x8cd4e2f1},{0x8a273049,0x65111b2a,0x94151d2d},{0xf3eafcff,0xd6c6f3fe,0xcf8cdcf9},{0xe13c5070,0xdc1c3751,0xe208192e}};
 GlassStyle(Integer tint,int curve,int opacity,int light,int size){this(tint,curve,opacity,light,size,0,0,0);}
 GlassStyle(Integer tint,int curve,int opacity,int light,int size,int x,int y,int material){
  this(tint,curve,opacity,light,size,x,y,material,material<6?0:68,material<6?0:30,135,0,0,-1);
 }
 GlassStyle(Integer tint,int curve,int opacity,int light,int size,int x,int y,int material,int depth,int prism,int angle,int first,int last,int swatch){
  this(tint,curve,opacity,light,size,x,y,material,depth,prism,angle,first,last,swatch,100,100,0,0,-1);
 }
 GlassStyle(Integer tint,int curve,int opacity,int light,int size,int x,int y,int material,int depth,int prism,int angle,int first,int last,int swatch,int rim,int shadow,int rotation,int middle,int direction){
  this(tint,curve,opacity,light,size,x,y,material,depth,prism,angle,first,last,swatch,rim,shadow,rotation,middle,direction,47);
 }
 GlassStyle(Integer tint,int curve,int opacity,int light,int size,int x,int y,int material,int depth,int prism,int angle,int first,int last,int swatch,int rim,int shadow,int rotation,int middle,int direction,int stop){
  this.stop=clamp(stop,10,90);
  this.rim=clamp(rim,0,200);this.shadow=clamp(shadow,0,200);this.rotation=clamp(rotation,-90,90);this.middle=middle==0?0:middle|0xff000000;this.direction=clamp(direction,-1,360);
  this.tint=tint;this.curve=clamp(curve,0,9);this.opacity=clamp(opacity,8,100);this.light=clamp(light,30,165);this.size=clamp(size,60,120);
  this.x=clamp(x,-16,16);this.y=clamp(y,-16,16);this.material=clamp(material,0,Themes.TOTAL-1);this.depth=clamp(depth,0,100);this.prism=clamp(prism,0,100);
  this.angle=clamp(angle,0,360);this.first=first==0?0:first|0xff000000;this.last=last==0?0:last|0xff000000;this.swatch=clamp(swatch,-1,Palette.names.length-1);
 }
 static int clamp(int v,int a,int b){return Math.max(a,Math.min(b,v));}
 static GlassStyle standard(){return new GlassStyle(null,4,100,100,100);}
 static GlassStyle preset(int m){if(m>=12&&m<Themes.TOTAL)return Themes.style(m);switch(m){
 case 1:return new GlassStyle(0xfff5ffff,6,90,135,97,0,0,1);
 case 2:return new GlassStyle(0xff22375a,3,98,85,94,0,0,2);
 case 3:return new GlassStyle(0xffffdd96,7,93,115,96,0,0,3);
 case 4:return new GlassStyle(null,2,100,85,92,0,0,4);
 case 5:return new GlassStyle(0xfffff5ff,8,88,132,91,0,0,5);
 case 6:return new GlassStyle(null,3,92,104,94,0,0,6,56,20,133,0,0,-1);
 case 7:return new GlassStyle(null,3,100,82,94,0,0,7,53,12,140,0,0,-1);
 case 8:return new GlassStyle(0xff182a40,4,89,111,93,0,0,8,67,22,135,0,0,-1);
 case 9:return new GlassStyle(0xfff2f7ff,4,93,121,94,0,0,9,76,26,139,0,0,-1);
 case 10:return new GlassStyle(0xff00577e,3,95,121,94,0,0,10);
 case 11:return new GlassStyle(0xff7bffe8,4,98,114,94,0,0,11);
 default:return standard();}}
 String title(){return swatch>=0?Palette.names[swatch]:(first!=0||middle!=0)?"Phối màu riêng":material>=12?Themes.pick(material).title:titles[material];}
 boolean custom(){return first!=0&&last!=0;}
 int top(){return custom()?first:material>=12?Themes.pick(material).top:palette[material][0]|0xff000000;}
 int bottom(){return custom()?last:material>=12?Themes.pick(material).bottom:palette[material][2]|0xff000000;}
 boolean pale(){if(material>=12||custom())return Color.luminance(Palette.mix(top(),bottom(),.5f))>.29f;return material==2||material==6||material==8||material==10;}
 int[] colors(){
  int[] c=custom()?new int[]{first,Palette.mix(first,last,.53f),last}:material>=12?Themes.colors(material):palette[material].clone();
  if(middle!=0)c[1]=middle;return c;
 }
 boolean optical(){return material>=6||curve>=9||custom()||middle!=0||depth>0||prism>0||angle!=135||rim!=100||direction>=0||stop!=47;}
 GlassStyle stop(int pct){return new GlassStyle(tint,curve,opacity,light,size,x,y,material,depth,prism,angle,first,last,swatch,rim,shadow,rotation,middle,direction,pct);}
 GlassStyle withSize(int v){return adjust(3,v);}
 GlassStyle withTint(Integer v){return new GlassStyle(v,curve,opacity,light,size,x,y,material,depth,prism,angle,first,last,swatch,rim,shadow,rotation,middle,direction,stop);}
 GlassStyle colors(int a,int b,int sw){return new GlassStyle(tint,curve,opacity,light,size,x,y,material,depth,prism,angle,a,b,sw,rim,shadow,rotation,middle,direction,stop);}
 GlassStyle center(int v){return new GlassStyle(tint,curve,opacity,light,size,x,y,material,depth,prism,angle,first,last,-1,rim,shadow,rotation,v,direction,stop);}
 GlassStyle geometry(GlassStyle old){return Batch.merge(old,this,Batch.GLASS|Batch.LIGHT|Batch.TINT);}
 int[] values(){return new int[]{curve,opacity,light,size,x,y,material,depth,prism,angle,rim,shadow,rotation,direction};}
 GlassStyle adjust(int index,int value){int[] k=values();k[index]=value;return new GlassStyle(tint,k[0],k[1],k[2],k[3],k[4],k[5],k[6],k[7],k[8],k[9],first,last,swatch,k[10],k[11],k[12],middle,k[13],stop);}
 String encode(){return (tint==null?"-":tint.toString())+","+curve+","+opacity+","+light+","+size+","+x+","+y+","+material+","+depth+","+prism+","+angle+","+first+","+last+","+swatch+","+rim+","+shadow+","+rotation+","+middle+","+direction+","+stop;}
 static GlassStyle decode(String input){
  try{String[] k=input.split(",");int[] n=new int[20];for(int i=1;i<Math.min(k.length,20);i++)n[i]=Integer.parseInt(k[i]);
   Integer color=k[0].equals("-")?null:Integer.valueOf(k[0]);
   if(k.length==8)return new GlassStyle(color,n[1],n[2],n[3],n[4],n[5],n[6],n[7]);
   if(k.length==14)return new GlassStyle(color,n[1],n[2],n[3],n[4],n[5],n[6],n[7],n[8],n[9],n[10],n[11],n[12],n[13]);
   if(k.length==19||k.length==20)return new GlassStyle(color,n[1],n[2],n[3],n[4],n[5],n[6],n[7],n[8],n[9],n[10],n[11],n[12],n[13],n[14],n[15],n[16],n[17],n[18],k.length==19?47:n[19]);
  }catch(Exception ignored){}
  return standard();
 }
}
