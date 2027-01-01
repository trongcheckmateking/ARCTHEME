package vn.luuly.arcwidgets;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import static vn.luuly.arcwidgets.PetState.*;
import static vn.luuly.arcwidgets.MewOptions.*;

/** Tight window bounds allow normal touch outside the actual characters and meter. */
final class MewFace extends LinearLayout {
 final ImageView pet;
 final TextView value;
 final Crew crew;
 final ArcGauge gauge;
 private int fill=0;
 private boolean canPlay=true;
 MewFace(Context c){
  super(c);setGravity(Gravity.CENTER);setLayoutDirection(LAYOUT_DIRECTION_LTR);
  crew=new Crew(c);pet=crew.views[0];gauge=new ArcGauge(c);
  value=new TextView(c);value.setGravity(Gravity.CENTER);value.setSingleLine(true);value.setIncludeFontPadding(false);
  value.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
  addView(crew);addView(gauge);addView(value);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
 }
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 void show(MewOptions style,PetState p,int pct,boolean charging,boolean badge,int pose,boolean motion){
  int size=dp(badge?Math.max(44,style.size*.8f):style.size);
  boolean faces=!badge||style.on(PET);
  int members=badge?1:Integer.bitCount(style.crew(p.specie));
  int tint=style.low(pct)&&!charging?0xffffad8f:style.color(),key=badge?tint:0;
  setAlpha(style.alpha/100f);
  if(key!=fill){
   fill=key;
   if(badge){
    GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xf22b394c,0xef0b1424,0xf0172436});
    g.setStroke(Math.max(1,dp(1)),0x77000000|(tint&0xffffff));g.setCornerRadius(dp(72));setBackground(g);
   }else setBackground(null);
  }
  boolean digits=badge&&(style.on(DIGITS)||pct<0);
  setPadding(badge?dp(3):0,badge?dp(2):0,badge?dp(digits?12:3):0,badge?dp(2):0);
  value.setVisibility(digits?VISIBLE:GONE);gauge.setVisibility(badge?VISIBLE:GONE);crew.setVisibility(faces?VISIBLE:GONE);
  if(badge){
   int d=(int)(size*.89f);
   if(gauge.getLayoutParams().width!=d)gauge.setLayoutParams(new LayoutParams(d,d));
   gauge.configure(style,pct,charging,motion);gauge.active(canPlay);
   value.setTextSize(TypedValue.COMPLEX_UNIT_DIP,clamp(Math.round(style.size*.263f),14,23));
   value.setTextColor(tint);value.setPadding(dp(4),0,0,0);
   String s=pct<0?"—":pct+"%";if(!s.contentEquals(value.getText()))value.setText(s);
  }else gauge.active(false);
  crew.configure(style,p,pose,size,members,motion&&faces,badge,charging);
  setContentDescription(p.name+(badge?", pin "+value.getText()+(charging?", đang sạc":""):"")+(p.asleep?", chạm để đánh thức":", chạm để vuốt ve"));
 }
 void visible(boolean on){canPlay=on;crew.run(on&&crew.getVisibility()==VISIBLE);gauge.active(on&&gauge.getVisibility()==VISIBLE);}
 @Override protected void onDetachedFromWindow(){crew.run(false);gauge.active(false);super.onDetachedFromWindow();}
 @Override protected void onAttachedToWindow(){super.onAttachedToWindow();visible(canPlay);}
 void expression(int kind){crew.expression=kind;crew.invalidate();}
 final class Crew extends FrameLayout{
  final ImageView[] views=new ImageView[4];
  final int[] keys={-1,-1,-1,-1};
  final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
  int total,unit,expression,pose,extra,style;
  boolean play,motion,spark,badge,plug,ball;
  Crew(Context c){
   super(c);setClipChildren(false);
   for(int i=0;i<4;i++){views[i]=new ImageView(c);views[i].setScaleType(ImageView.ScaleType.FIT_CENTER);addView(views[i]);}
  }
  void run(boolean on){
   play=on;
   for(ImageView child:views){
    Drawable d=child.getDrawable();
    if(d instanceof Animatable){
     Animatable a=(Animatable)d;
     if(on&&motion&&child.getVisibility()==VISIBLE){if(!a.isRunning())a.start();}
     else a.stop();
    }
   }
   invalidate();
  }
  void configure(MewOptions o,PetState main,int state,int size,int count,boolean moving,boolean isBadge,boolean charging){
   pose=state;total=count;motion=moving;badge=isBadge;plug=charging;
   extra=o.get(EXTRA);spark=o.on(FX);ball=o.on(BALL);style=o.get(SKIN);
   int maxW=(int)(getResources().getDisplayMetrics().widthPixels*.83f);
   unit=Math.min(size,(int)(maxW/(1+.69f*(count-1))));
   int width=unit+(int)(unit*.69f*(count-1));
   if(getLayoutParams().width!=width||getLayoutParams().height!=unit)setLayoutParams(new LinearLayout.LayoutParams(width,unit));
   int mask=o.crew(main.specie)&~(1<<main.specie);
   for(int i=0;i<4;i++){
    ImageView v=views[i];
    if(i>=count){v.setVisibility(GONE);continue;}
    v.setVisibility(VISIBLE);
    int id=i==0?main.specie:Integer.numberOfTrailingZeros(mask);mask&=~(1<<id);
    PetState a=i==0?main:new PetState(store(getContext()),id,System.currentTimeMillis());
    int mood=i==0?state:a.asleep||state==SLEEP?SLEEP:state==FUN?LOVE:state==LOVE?FUN:a.pose();
    int dress=o.gear(a),clip=moving?PetMotion.clip(a,mood,dress):0;
    int key=clip==0?1000+100*id+10*mood+dress:clip;
    int d=i==0?unit:Math.round(unit*.82f);
    FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(d,d,Gravity.BOTTOM|Gravity.LEFT);
    lp.leftMargin=i==0?0:width-d-(int)((count-1-i)*unit*.69f);
    v.setLayoutParams(lp);
    if(keys[i]!=key){
     if(v.getDrawable() instanceof Animatable)((Animatable)v.getDrawable()).stop();
     keys[i]=key;
     if(clip==0)v.setImageBitmap(PetPortrait.get(id,mood,dress));else v.setImageResource(clip);
    }
   }
   run(canPlay&&getVisibility()==VISIBLE);
  }
  private void ink(int col){pen.setStyle(Paint.Style.FILL);pen.setColor(col);}
  private void line(int col,float w){ink(col);pen.setStyle(Paint.Style.STROKE);pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeWidth(w);}
  @Override protected boolean drawChild(Canvas c,View child,long at){
   int j=indexOfChild(child);float t=motion?(SystemClock.uptimeMillis()%60000)*.001f:0;
   float k=child.getWidth()/100f;if(k<=0)return super.drawChild(c,child,at);
   c.save();
   if(motion){
    float x=child.getLeft()+child.getWidth()*.5f,y=child.getBottom()-k*9;
    if(expression==1)c.rotate((float)Math.sin(26*t)*6,x,y);
    if(expression==2)c.scale(1.08f,.86f+.055f*(float)Math.cos(8*t),x,y);
    if(j>0&&pose!=SLEEP)c.translate(0,-k*9*(float)Math.max(0,Math.sin(t*3.7-j)));
   }
   boolean ok=super.drawChild(c,child,at);
   c.translate(child.getLeft(),child.getTop());c.scale(k,k);
   if(extra==1){
    line(0xff142338,3.5f);c.drawCircle(36,49,11,pen);c.drawCircle(64,49,11,pen);c.drawLine(47,48,53,48,pen);
    line(0xc3ffffff,2);c.drawLine(29,47,34,43,pen);c.drawLine(57,47,62,43,pen);
   }else if(extra==2){
    ink(0xffff5687);c.drawOval(31,68,51,79,pen);c.drawOval(49,68,69,79,pen);
    ink(0xffffdf69);c.drawCircle(50,73,4.6f,pen);
   }else if(extra==3){
    ink(0xff705ffc);c.drawRoundRect(36,71,64,84,5,5,pen);
    line(0xffffffff,3);c.drawLine(46,77,54,77,pen);c.drawLine(50,73,50,81,pen);
   }
   if(expression==1){
    line(0xfff94a55,4);c.drawLine(27,36,39,41,pen);c.drawLine(73,36,61,41,pen);c.drawLine(78,10,78,20,pen);c.drawLine(73,15,83,15,pen);
   }else if(spark&&(pose==LOVE||pose==WAKE||pose==SLEEP)){
    ink(pose==SLEEP?0xffb4deff:0xffffc8e6);pen.setTextSize(19);pen.setFakeBoldText(true);
    c.drawText(pose==SLEEP?"z":"♥",78,20+(float)Math.sin(t*4)*3,pen);
   }
   if(badge&&style==7){
    ink(0xff162a43);c.drawRoundRect(33,64,67,83,4,4,pen);ink(0xff91ffe7);c.drawRoundRect(36,67,63,80,3,3,pen);
    ink(0xffffedcb);c.drawCircle(33,74,6,pen);c.drawCircle(67,74,6,pen);
   }
   c.restore();return ok;
  }
  @Override protected void dispatchDraw(Canvas c){
   super.dispatchDraw(c);
   if(total>1&&pose!=SLEEP&&ball){
    float t=motion?(SystemClock.uptimeMillis()%60000)*.0024f:0;
    float s=.5f-.5f*(float)Math.cos(t),r=unit*.075f;
    float x=unit*.32f+(getWidth()-unit*.62f)*s,y=unit*(.86f-.33f*4*s*(1-s));
    ink(0xffffa052);c.drawCircle(x,y,r,pen);ink(-1);c.drawCircle(x-r*.3f,y-r*.3f,r*.36f,pen);
   }
   if(motion&&play&&isShown()&&(total>1||expression!=0||spark&&(pose==LOVE||pose==SLEEP)))postInvalidateDelayed(60);
  }
 }
}
