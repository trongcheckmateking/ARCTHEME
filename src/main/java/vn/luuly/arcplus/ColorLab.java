package vn.luuly.arcplus;
import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.widget.*;
import android.view.*;
import android.text.*;
import static vn.luuly.arcplus.Panel.*;
import java.util.*;

final class ColorLab {
 interface Pick{void apply(int color);}
 private final Panel a;private final float[] hsv=new float[3];
 private final SeekBar[] bars=new SeekBar[3];private final TextView[] values=new TextView[3];
 private EditText hex;
 private View chip; private boolean ignore; private int color;
 private final int[] maximum={360,100,100};
 private final String[] labels={"Sắc màu","Bão hòa","Độ sáng"};
 static String code(int c){return String.format(Locale.ROOT,"#%06X",c&0xffffff);}
 ColorLab(Panel host){a=host;}
 static void ramp(SeekBar s,int[] colors){
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,colors);g.setCornerRadius(46);
  g.setSize(300,(int)(s.getResources().getDisplayMetrics().density*12));s.setProgressDrawable(g);s.setSplitTrack(false);
 }
 void show(String title,int current,Pick pick){
  ScrollView scroll=new ScrollView(a);LinearLayout box=a.stack();a.pad(box,18,8);scroll.addView(box);
  LinearLayout top=a.row();box.addView(top);chip=new View(a);a.add(top,chip,65,48,0);a.gap(top,10);
  hex=a.input("#RRGGBB");hex.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});a.add(top,hex,0,-2,1);
  hex.setSelectAllOnFocus(true);hex.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  a.gap(box,10);
  for(int i=0;i<3;i++){
   int index=i;LinearLayout label=a.row();box.addView(label);a.add(label,a.tx(labels[i],13,TEXT,true),0,-2,1);values[i]=a.tx("",13,MINT,true);label.addView(values[i]);
   SeekBar bar=new SeekBar(a);bar.setMax(maximum[i]);a.add(box,bar,-1,42,0);bar.setContentDescription(labels[i]);bars[i]=bar;
   bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
    public void onProgressChanged(SeekBar s,int v,boolean manual){if(!manual||ignore)return;hsv[index]=index==0?v:v*.01f;color=Color.HSVToColor(hsv);refresh(true);}
    public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}
   });
  }
  ramp(bars[0],new int[]{0xffff3030,0xffffff00,0xff00ff00,0xff00ffff,0xff0000ff,0xffff00ff,0xffff3030});
  for(int row=0;row<4;row++){
   LinearLayout r=a.row();box.addView(r);for(int j=0;j<7;j++){
    int v=row==3?new int[]{0xffffffff,0xfff1f5ff,0xffbbc9d9,0xff8395af,0xff34475d,0xff152234,0xff05060b}[j]:Palette.chip(row*7+j,row==0?1:0);
    if(j>0)a.gap(r,7);TextView sample=a.tx("",13,TEXT,true);a.add(r,sample,0,32,1);sample.setBackground(a.shape(v,12,LINE));sample.setContentDescription(code(v));sample.setOnClickListener(view->load(v,true));
   }a.gap(box,7);
  }
  hex.addTextChangedListener(new TextWatcher(){
   public void onTextChanged(CharSequence s,int start,int before,int after){if(ignore)return;String c=s.toString();if(c.matches("#?[0-9a-fA-F]{6}"))load(Color.parseColor(c.startsWith("#")?c:"#"+c),false);}
   public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void afterTextChanged(Editable e){}
  });
  load(current,true);
  AlertDialog d=new AlertDialog.Builder(a).setTitle(title).setView(scroll).setNegativeButton("Hủy",null).setPositiveButton("Chọn",null).show();
  d.getButton(-1).setOnClickListener(v->{if(!hex.getText().toString().matches("#?[0-9a-fA-F]{6}")){hex.setError("Nhập 6 ký tự, ví dụ 67CAFF");return;}d.dismiss();pick.apply(color);});
 }
 void load(int c,boolean text){color=c;Color.colorToHSV(c,hsv);refresh(text);}
 void refresh(boolean text){
  ignore=true;chip.setBackground(a.shape(color,16,LINE));if(text)hex.setText(code(color));
  for(int i=0;i<3;i++){int n=Math.round(hsv[i]*(i==0?1:100));values[i].setText(n+(i==0?"°":"%"));bars[i].setProgress(n);}
  ramp(bars[1],new int[]{Color.WHITE,Color.HSVToColor(new float[]{hsv[0],1,1})});
  ramp(bars[2],new int[]{Color.BLACK,Color.HSVToColor(new float[]{hsv[0],hsv[1],1})});ignore=false;
 }
 static int[] fromPhoto(Bitmap b){
  int[][] bins=new int[512][4];int used=0;
  for(int y=0;y<b.getHeight();y++)for(int x=0;x<b.getWidth();x++){
   int c=b.getPixel(x,y);if(Color.alpha(c)<100)continue;int ix=((Color.red(c)>>5)<<6)+((Color.green(c)>>5)<<3)+(Color.blue(c)>>5);int[] v=bins[ix];v[0]++;v[1]+=Color.red(c);v[2]+=Color.green(c);v[3]+=Color.blue(c);used++;
  }
  if(used==0)throw new IllegalArgumentException("Ảnh trong suốt");
  Arrays.sort(bins,(p,q)->q[0]-p[0]);int primary=0,secondary=0;float best=-1;
  for(int[] v:bins){if(v[0]==0)break;int c=Color.rgb(v[1]/v[0],v[2]/v[0],v[3]/v[0]);if(primary==0){primary=c;continue;}
   float delta=(float)Math.hypot(Color.red(primary)-Color.red(c),Math.hypot(Color.green(primary)-Color.green(c),Color.blue(primary)-Color.blue(c)));
   float score=delta*(float)Math.pow(v[0],.32);if(score>best){best=score;secondary=c;}
  }
  if(secondary==0)secondary=Palette.mix(primary,Palette.ink(primary,primary),.45f);return new int[]{primary,secondary};
 }
}
