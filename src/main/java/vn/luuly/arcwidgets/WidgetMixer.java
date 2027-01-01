package vn.luuly.arcwidgets;
import vn.luuly.arcplus.*;
import static vn.luuly.arcplus.Panel.*;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** Draw the clock in the draft colors. Only the save button publishes to installed widgets. */
final class WidgetMixer extends ColorPad {
 private final Panel a;
 private final SharedPreferences options;
 private final Runnable after;
 private final int[] tones=new int[2];
 private final TextView[] chips=new TextView[2];
 private final View[] dots=new View[2];
 private int selected,opacity,start;
 private boolean light;
 private Field square,hue;
 private View clock,plate;
 private TextView mode,hex,value;
 WidgetMixer(Panel owner,Runnable saved){
  super(owner);a=owner;after=saved;options=GlassWidget.prefs(owner);
  int index=options.getInt(WidgetSkin.KEY,-1);
  light=options.getBoolean(GlassWidget.PREF_LIGHT,false);
  opacity=index==-2?options.getInt(WidgetSkin.OPACITY,-1):-1;
  if(opacity<0)opacity=light?87:82;
  int palette=index<0||index>=Palette.names.length?18:index;
  for(int j=0;j<2;j++){
   int base=Palette.chip(palette,j);
   tones[j]=index==-2?options.getInt(j==0?"widget_one":"widget_two",base):base;
  }
 }
 void show(){
  LinearLayout content=a.stack();a.pad(content,16,17);
  ScrollView scroll=new ScrollView(a);scroll.setVerticalScrollBarEnabled(false);scroll.addView(content);
  AlertDialog d=new AlertDialog.Builder(a).setView(scroll).create();
  LinearLayout head=a.row();content.addView(head);
  TextView title=a.tx("Pha màu widget",20,TEXT,true);a.adjustSize(title,13,20);
  a.add(head,title,0,42,1);mode=a.pill("",2,()->{light=!light;setTextTone();});head.addView(mode);a.gap(content,11);
  clock=LayoutInflater.from(a).inflate(R.layout.widget_clock,content,false);
  a.add(content,clock,-1,a.compact()?103:123,0);
  GradientDrawable paper=a.shape(0xff052438,23,0);
  paper.setOrientation(GradientDrawable.Orientation.BL_TR);
  paper.setColors(new int[]{0xff121928,0xff206684,0xff211759});
  clock.setBackground(paper);
  ViewGroup root=(ViewGroup)clock;root.removeView(clock.findViewById(R.id.glass));
  plate=new View(a){
   @Override protected void onDraw(Canvas canvas){
    int state=canvas.save();canvas.scale(getWidth()/512f,getHeight()/217f);
    WidgetSkin.paint(canvas,512,217,18,true,light,tones[0],tones[1],opacity);
    canvas.restoreToCount(state);
   }
  };
  root.addView(plate,0,new FrameLayout.LayoutParams(-1,-1));setTextTone();a.gap(content,12);
  LinearLayout controls=a.row();content.addView(controls);
  for(int j=0;j<2;j++){
   int index=j;LinearLayout segment=a.row();segment.setGravity(Gravity.CENTER);
   a.add(controls,segment,0,44,1);
   dots[j]=a.add(segment,new View(a),14,14,0);a.gap(segment,5);
   chips[j]=a.tx(j==0?"Đầu":"Cuối",14,TEXT,true);segment.addView(chips[j]);
   segment.setContentDescription(j==0?"Màu đầu widget":"Màu cuối widget");
   segment.setOnClickListener(v->select(index));a.gap(controls,6);
  }
  hex=a.pill("",0,this::precise);hex.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);a.pad(hex,3,6);a.adjustSize(hex,10,13);
  hex.setContentDescription("Nhập HEX cho widget");a.add(controls,hex,0,44,1);
  a.gap(content,10);square=new Field(0,"Độ sáng và bão hòa widget");a.add(content,square,-1,a.compact()?114:145,0);
  hue=new Field(1,"Sắc màu widget");a.add(content,hue,-1,45,0);
  LinearLayout label=a.row();content.addView(label);a.add(label,a.tx("Độ đậm nền",15,TEXT,true),0,30,1);
  value=a.tx(opacity+"%",14,MINT,true);label.addView(value);
  SeekBar strength=new SeekBar(a);strength.setContentDescription("Độ đậm nền widget");strength.setMin(35);strength.setMax(100);
  strength.setProgress(opacity);a.add(content,strength,-1,43,0);
  strength.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar bar){}
   public void onStopTrackingTouch(SeekBar bar){}
   public void onProgressChanged(SeekBar bar,int n,boolean user){opacity=n;value.setText(n+"%");plate.invalidate();}
  });
  a.gap(content,5);LinearLayout actions=a.row();content.addView(actions);
  a.add(actions,a.tap("Hủy",0,d::dismiss),0,46,1);a.gap(actions,8);
  TextView save=a.tap("Lưu màu widget",1,()->{
   options.edit().putInt(WidgetSkin.KEY,-2).putInt("widget_one",tones[0]).putInt("widget_two",tones[1])
     .putInt(WidgetSkin.OPACITY,opacity).putBoolean(GlassWidget.PREF_LIGHT,light).apply();
   d.dismiss();after.run();
  });
  a.adjustSize(save,10,14);a.add(actions,save,0,46,2);
  select(0);d.show();Window w=d.getWindow();
  if(w!=null){w.setBackgroundDrawable(a.shape(0xff080b10,25,LINE));w.setLayout(a.dp(Math.min(a.width()-(a.compact()?16:32),462)),-2);}
 }
 private void setTextTone(){
  mode.setText(light?"Kính sáng":"Kính tối");
  for(int id:new int[]{R.id.label,R.id.value,R.id.detail,R.id.secondary}){
   TextView t=clock.findViewById(id);boolean primary=id==R.id.value||id==R.id.secondary;
   t.setTextColor(primary?(light?0xff102b32:Color.WHITE):(light?0xe0162930:0xe9ffffff));
  }
  plate.invalidate();
 }
 private void select(int n){
  selected=n;Color.colorToHSV(tones[n],hsv);
  for(int i=0;i<2;i++){
   View chip=(View)chips[i].getParent();chip.setSelected(i==n);
   chip.setBackground(a.shape(i==n?TEAL:CARD,17,i==n?MINT:LINE));
   dots[i].setBackground(a.shape(tones[i],14,0x80ffffff));
  }
  refresh();
 }
 private void refresh(){
  dots[selected].setBackground(a.shape(tones[selected],14,0x80ffffff));
  hex.setText(code(tones[selected]));square.invalidate();hue.invalidate();plate.invalidate();
 }
 @Override protected void precise(){prompt("Màu kính widget",tones[selected],n->{tones[selected]=n;select(selected);});}
 @Override protected void begin(){start=tones[selected];}
 @Override protected void cancel(){tones[selected]=start;select(selected);}
 @Override protected void finish(){}
 @Override protected void change(int kind,float x){tones[selected]=Color.HSVToColor(hsv);refresh();}
}
