package vn.luuly.arcplus;

import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static vn.luuly.arcplus.Panel.*;

/** Drag directly over saturation/value, hue and the middle stop. Only release records history. */
final class ColorDesk extends ColorPad {
 private static final String[] NAMES={"Đầu","Giữa","Cuối","Logo"};
 private final MainActivity a;
 private final Studio editor;
 private final LinearLayout box;

 private final TextView[] segments=new TextView[4];
 private final View[] dots=new View[4];
 private TextView hex,position;
 private Field square,hue,gradient;
 private GlassStyle start;
 private int selected;
 ColorDesk(MainActivity a,LinearLayout box,Studio editor){
  super(a);this.a=a;this.box=box;this.editor=editor;selected=editor.colorIndex;
 }
 static int sample(GlassStyle g,int n){
  if(n==3)return g.tint==null?0xffffffff:g.tint;
  return g.colors()[n]|0xff000000;
 }
 static GlassStyle replace(GlassStyle g,int n,int color){
  if(n==0)return g.colors(color,g.bottom(),-1);
  if(n==1)return g.center(color);
  if(n==2)return g.colors(g.top(),color,-1);
  return g.withTint(color);
 }
 static int bit(int n){return n==3?Batch.TINT:Batch.GLASS;}
 private boolean unlocked(int n){return !a.batch.editing||(a.batch.mask&bit(n))!=0;}
 void mount(){
  if(!unlocked(selected))selected=unlocked(0)?0:3;
  a.gap(box,11);
  LinearLayout menu=a.row();box.addView(menu);
  for(int i=0;i<4;i++){
   final int n=i;
   if(n>0)a.gap(menu,5);
   LinearLayout piece=a.row();piece.setGravity(Gravity.CENTER);a.add(menu,piece,0,44,1);
   dots[n]=a.add(piece,new View(a),a.compact()?11:15,a.compact()?11:15,0);a.gap(piece,5);
   segments[n]=a.tx(NAMES[n],a.compact()?12:14,TEXT,true);piece.addView(segments[n]);
   piece.setContentDescription("Chọn màu "+NAMES[n].toLowerCase(Locale.ROOT));
   piece.setOnClickListener(v->{
    if(!unlocked(n)){
     a.confirm("Bật đồng bộ màu?", n==3?"Đồng bộ màu logo cho các app đã chọn.":"Đồng bộ màu và nền cho các app đã chọn.",
        "Bật",()->{a.batch.mask|=bit(n);editor.colorIndex=n;editor.rebuild();});return;
    }
    select(n);
   });
  }
  a.gap(box,9);square=new Field(0,"Bão hòa và độ sáng");
  a.add(box,square,-1,a.compact()||a.height()<730?126:156,0);
  hue=new Field(1,"Dải sắc màu");a.add(box,hue,-1,44,0);
  LinearLayout info=a.row();box.addView(info);
  hex=a.pill("",0,this::precise);hex.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);hex.setTextSize(a.compact()?12:14);a.pad(hex,12,5);
  hex.setContentDescription("Nhập mã HEX hoặc chỉnh HSV");info.addView(hex);a.gap(info,6);
  position=a.tx("",12,SUB,true);position.setGravity(Gravity.CENTER);a.single(position);a.adjustSize(position,9,13);a.add(info,position,0,37,1);
  a.gap(info,5);info.addView(a.pill("48 mẫu",2,a::allColors));
  gradient=new Field(2,"Kéo điểm giữa");a.add(box,gradient,-1,47,0);
  LinearLayout tools=a.row();box.addView(tools);
  action(tools,"Đảo màu",()->{GlassStyle g=a.draft;a.draft=g.colors(g.bottom(),g.top(),-1).stop(100-g.stop);select(selected==0?2:selected==2?0:selected);editor.completeColor();},0);
  a.gap(tools,6);action(tools,"Tự pha",()->{a.draft=a.draft.center(0).stop(47);select(1);editor.completeColor();},0);
  a.gap(tools,6);action(tools,"Từ ảnh",()->{if(a.batch.editing&&(a.batch.mask&Batch.TINT)==0)a.note("Nhóm sẽ giữ màu logo của từng app.");a.colorPhoto();},0);
  a.gap(box,10);LinearLayout inks=a.row();box.addView(inks);
  action(inks,"Logo gốc",()->{a.draft=a.draft.withTint(null);select(3);editor.completeColor();},3);
  a.gap(inks,6);action(inks,"Tương phản",()->{a.draft=a.draft.withTint(Palette.ink(a.draft.top(),a.draft.bottom()));select(3);editor.completeColor();},3);
  a.gap(box,13);
  if(a.batch.editing&&(!unlocked(0)||!unlocked(3))){
   box.addView(a.info("Chạm mục đang mờ để bật đồng bộ phần đó."));a.gap(box,9);
  }
  select(selected);
 }
 private void action(LinearLayout line,String title,Runnable action,int n){
  TextView v=a.pill(title,0,action);a.adjustSize(v,10,14);a.pad(v,6,6);a.add(line,v,0,42,1);
  if(!unlocked(n)){v.setEnabled(false);v.setAlpha(.43f);}
 }
 private void select(int n){
  editor.colorIndex=selected=n;
  Color.colorToHSV(sample(a.draft,n),hsv);
  for(int j=0;j<4;j++){
   View v=(View)segments[j].getParent();
   v.setBackground(a.shape(n==j?TEAL:CARD,18,n==j?MINT:LINE));v.setSelected(n==j);
   segments[j].setTextColor(n==j?MINT:TEXT);v.setAlpha(unlocked(j)?1:.5f);
  }
  square.setEnabled(unlocked(n));hue.setEnabled(unlocked(n));gradient.setEnabled(unlocked(0));
  for(Field f:new Field[]{square,hue,gradient})f.setAlpha(f.isEnabled()?1f:.38f);
  hex.setEnabled(unlocked(n));redraw();
 }
 @Override protected void precise(){
  int n=selected;
  new ColorLab(a).show("Màu "+NAMES[n].toLowerCase(Locale.ROOT),sample(a.draft,n),v->{
   a.draft=replace(a.draft,n,v);select(n);editor.completeColor();
  });
 }
 private void redraw(){
  GlassStyle g=a.draft;int active=sample(g,selected);
  for(int j=0;j<4;j++){
   int c=sample(g,j);
   if(!Objects.equals(dots[j].getTag(),c)){dots[j].setTag(c);dots[j].setBackground(a.shape(c,14,0x80ffffff));}
  }
  hex.setText(selected==3&&g.tint==null?"Màu gốc":ColorLab.code(active));
  position.setText("Điểm giữa  "+g.stop+"%");
  square.invalidate();hue.invalidate();gradient.invalidate();
 }
 @Override protected boolean ready(){return a.draft!=null;}
 @Override protected int[] colors(){return a.draft.colors();}
 @Override protected int stop(){return a.draft.stop;}
 @Override protected void begin(){start=a.draft;}
 @Override protected void cancel(){if(start!=null)a.draft=start;select(selected);editor.previewColor();}
 @Override protected void finish(){editor.completeColor();}
 @Override protected void change(int kind,float x){
  if(kind==2)a.draft=a.draft.stop(Math.round(x*100));
  else a.draft=replace(a.draft,selected,Color.HSVToColor(hsv));
  redraw();editor.previewColor();
 }
}
