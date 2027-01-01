package vn.luuly.arcplus;
import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.text.*;
import java.util.Locale;

public abstract class Panel extends Activity {
 public static final int BG=0xff020304,CARD=0xff101217,SUB=0xff9fa7b8,TEXT=0xfff8faff,MINT=0xff9dfae8,TEAL=0xff103331,LINE=0x23cedcfb;
 public LinearLayout frame,body,nav;
 public int dp(float d){return Math.round(d*getResources().getDisplayMetrics().density);}
 public LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 public LinearLayout stack(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 public GradientDrawable shape(int color,float radius,int border){
  GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));
  if(border!=0)g.setStroke(Math.max(1,dp(.85f)),border);return g;
 }
 public void pad(View v,int x,int y){v.setPadding(dp(x),dp(y),dp(x),dp(y));}
 public TextView tx(String s,float size,int color,boolean medium){TextView v=new TextView(this);v.setTextColor(color);v.setTextSize(size);v.setIncludeFontPadding(false);v.setText(s);
  v.setTypeface(Typeface.create(medium?"sans-serif-medium":"sans-serif",Typeface.NORMAL));v.setGravity(Gravity.CENTER_VERTICAL);return v;}
 public TextView info(String s){TextView t=tx(s,14,SUB,false);t.setLineSpacing(dp(2),1.03f);return t;}
 public void single(TextView v){v.setSingleLine(true);v.setEllipsize(TextUtils.TruncateAt.END);}
 public <T extends View>T add(LinearLayout l,T v,int w,int h,int weight){
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w<1?w:dp(w),h<1?h:dp(h),weight);l.addView(v,p);return v;}
 public void gap(LinearLayout l,int amount){if(l.getOrientation()==LinearLayout.VERTICAL)add(l,new Space(this),1,amount,0);else add(l,new Space(this),amount,1,0);}
 public LinearLayout panel(LinearLayout parent){
  LinearLayout b=stack();b.setBackground(shape(CARD,22,LINE));pad(b,15,14);parent.addView(b);return b;
 }
 public TextView tap(String text,int style,Runnable doIt){
  TextView v=tx(text,14,style==1?BG:style==2?MINT:TEXT,true);v.setGravity(Gravity.CENTER);pad(v,11,10);v.setMinHeight(dp(45));
  v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x32ffffff),shape(style==1?MINT:style==2?TEAL:0xff1a1d23,22,style==1?0:LINE),null));single(v);
  v.setOnClickListener(x->doIt.run());return v;
 }
 public TextView button(LinearLayout l,String label,int style,Runnable run){return add(l,tap(label,style,run),-1,-2,0);}
 public void note(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 public void heading(String s,String desc){TextView name=tx(s,30,TEXT,true);name.setLetterSpacing(-.035f);body.addView(name);if(desc!=null){gap(body,4);body.addView(info(desc));}gap(body,15);}
 public void pair(LinearLayout l,String a,Runnable act,String b,Runnable go){LinearLayout r=row();l.addView(r);add(r,tap(a,0,act),0,-2,1);gap(r,9);add(r,tap(b,1,go),0,-2,1);}
 public ScrollView scroller(LinearLayout parent){ScrollView sv=new ScrollView(this);sv.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);sv.setVerticalScrollBarEnabled(false);add(parent,sv,-1,0,1);return sv;}
 public LinearLayout page(){LinearLayout content=stack();scroller(body).addView(content);content.setPadding(0,0,0,dp(23));return content;}
 public void title(LinearLayout box,String title){gap(box,19);box.addView(tx(title,18,TEXT,true));gap(box,11);}
 public EditText input(String hint){EditText v=new EditText(this);pad(v,15,11);v.setHint(hint);v.setTextColor(TEXT);v.setHintTextColor(SUB);v.setTextSize(15);v.setSingleLine(true);v.setMinHeight(dp(46));v.setBackground(shape(CARD,16,LINE));return v;}
 public void onCreate(Bundle saved){super.onCreate(saved);
  frame=stack();frame.setBackgroundColor(BG);
  if(Build.VERSION.SDK_INT>=30)frame.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets b=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});
  body=stack();add(frame,body,-1,0,1);body.setPadding(dp(18),dp(17),dp(18),0);nav=row();nav.setBackgroundColor(0xff0b0d10);add(frame,nav,-1,-2,0);setContentView(frame);
 }
 public void prepare(){margins();body.removeAllViews();nav.removeAllViews();nav.setVisibility(View.VISIBLE);pad(nav,5,6);}
 public void appear(View v){Motion.enter(v);}
 public int width(){return getResources().getConfiguration().screenWidthDp;}
 public int height(){return getResources().getConfiguration().screenHeightDp;}
 public boolean compact(){return width()<365||getResources().getConfiguration().fontScale>1.18f;}
 public boolean split(){return width()>=680&&width()>height();}
 public void margins(){
  int side=Math.max(width()>700?(width()-930)/2:0,compact()?13:19);
  body.setPadding(dp(side),dp(height()<520?8:16),dp(side),0);
 }
 public TextView pill(String title,int kind,Runnable act){
  TextView v=tap(title,kind,act);pad(v,compact()?9:14,7);v.setMinHeight(dp(40));v.setTextSize(compact()?12:14);return v;
 }
 public TextView headline(String s){TextView v=tx(s,compact()?26:30,TEXT,true);v.setLetterSpacing(-.042f);single(v);return v;}
 public void adjustSize(TextView t,int min,int max){t.setAutoSizeTextTypeUniformWithConfiguration(min,max,1,android.util.TypedValue.COMPLEX_UNIT_SP);}
 public ImageView glyph(int id,int color){ImageView i=new ImageView(this);i.setColorFilter(color);i.setImageResource(id);return i;}
 public void confirm(String title,String text,String accept,Runnable ok){new AlertDialog.Builder(this).setTitle(title).setMessage(text).setNegativeButton("Hủy",null).setPositiveButton(accept,(d,i)->ok.run()).show();}
}
