package vn.luuly.arcplus;
import android.graphics.*;
import android.view.*;
import java.util.function.IntConsumer;

/** Shared drag input for icon and widget colors, with one commit per gesture. */
public abstract class ColorPad {
 private final Panel a;
 private Field drag;
 protected final float[] hsv=new float[3];
 protected ColorPad(Panel host){a=host;}
 protected boolean ready(){return true;}
 protected int[] colors(){return new int[]{Color.BLACK,Color.GRAY,Color.WHITE};}
 protected int stop(){return 50;}
 protected abstract void begin();
 protected abstract void cancel();
 protected abstract void finish();
 protected abstract void change(int kind,float x);
 protected abstract void precise();
 protected void prompt(String title,int color,IntConsumer save){new ColorLab(a).show(title,color,save::accept);}
 protected String code(int color){return ColorLab.code(color);}
 private void move(int kind,float x,float y){
  if(kind!=2){
   if(kind==0){hsv[1]=x;hsv[2]=1-y;}
   else{
    hsv[0]=Math.min(359.999f,360*x);
    if(hsv[1]<.002f)hsv[1]=.65f;
    if(hsv[2]<.002f)hsv[2]=.78f;
   }
  }
  change(kind,x);
 }
 protected final class Field extends View {
  final int kind;
  final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  final RectF rect=new RectF();final float pad=a.dp(11);
  final int[] rainbow={0xffff0000,0xffffff00,0xff00ff00,0xff00ffff,0xff0000ff,0xffff00ff,0xffff0000};
  Shader spectrum,shade,wash;float lastHue=-1;
  int pointer=-1;
  public Field(int kind,String description){
   super(a);this.kind=kind;setContentDescription(description);setClickable(true);setFocusable(true);
  }
  @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
   float half=a.dp(kind==1?8:11);
   rect.set(kind==0?1:pad,kind==0?1:h/2f-half,kind==0?w-1:w-pad,kind==0?h-1:h/2f+half);
   if(kind==1)spectrum=new LinearGradient(pad,0,w-pad,0,rainbow,null,Shader.TileMode.CLAMP);
   if(kind==0)shade=new LinearGradient(0,pad,0,h-pad,Color.TRANSPARENT,Color.BLACK,Shader.TileMode.CLAMP);
   lastHue=-1;
  }
  private void knob(Canvas c,float x,float y,int color){
   p.setShader(null);p.setStyle(Paint.Style.FILL);
   p.setColor(0x90000000);c.drawCircle(x,y,a.dp(11),p);
   p.setColor(Color.WHITE);c.drawCircle(x,y,a.dp(9.5f),p);
   p.setColor(0xff15171b);c.drawCircle(x,y,a.dp(7.4f),p);
   p.setColor(color);c.drawCircle(x,y,a.dp(6.5f),p);
  }
  @Override protected void onDraw(Canvas c){
   if(!ready())return;
   int w=getWidth(),h=getHeight();float span=w-pad*2;
   if(span<=0)return;
   int hueColor=Color.HSVToColor(new float[]{hsv[0],1,1});
   float x=0,y=h/2f;int color=hueColor;
   p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);
   if(kind==0){
    if(lastHue!=hsv[0]){
     wash=new LinearGradient(pad,0,w-pad,0,Color.WHITE,hueColor,Shader.TileMode.CLAMP);lastHue=hsv[0];
    }
    p.setShader(wash);c.drawRoundRect(rect,a.dp(18),a.dp(18),p);p.setShader(shade);
    x=pad+span*hsv[1];y=pad+(h-2*pad)*(1-hsv[2]);color=Color.HSVToColor(hsv);
   }else if(kind==1){p.setShader(spectrum);x=pad+span*hsv[0]/360f;}
   else{
    int[] colors=colors();for(int i=0;i<colors.length;i++)colors[i]|=0xff000000;
    float stop=stop()*.01f;
    p.setShader(new LinearGradient(pad,0,w-pad,0,colors,new float[]{0,stop,1},Shader.TileMode.CLAMP));
    x=pad+span*stop;color=colors[1];
   }
   c.drawRoundRect(rect,a.dp(18),a.dp(18),p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setColor(0x45ffffff);p.setStrokeWidth(a.dp(1));c.drawRoundRect(rect,a.dp(18),a.dp(18),p);
   knob(c,x,y,color);
  }
  private float clamp(float n){return Math.max(0,Math.min(1,n));}
  @Override public boolean performClick(){super.performClick();if(pointer<0&&kind!=2)precise();return true;}
  @Override public boolean onTouchEvent(MotionEvent e){
   if(!isEnabled()||!ready())return false;
   int act=e.getActionMasked();
   if(act==MotionEvent.ACTION_DOWN){
    if(drag!=null&&drag!=this)return false;drag=this;pointer=e.getPointerId(0);begin();getParent().requestDisallowInterceptTouchEvent(true);
   }
   if(pointer<0)return false;
   int idx=e.findPointerIndex(pointer);
   if(act==MotionEvent.ACTION_CANCEL||idx<0){
    cancel();pointer=-1;drag=null;
    getParent().requestDisallowInterceptTouchEvent(false);return true;
   }
   if(act==MotionEvent.ACTION_POINTER_DOWN||act==MotionEvent.ACTION_POINTER_UP&&e.getPointerId(e.getActionIndex())!=pointer)return true;
   move(kind,clamp((e.getX(idx)-pad)/Math.max(1,getWidth()-pad*2)),clamp((e.getY(idx)-pad)/Math.max(1,getHeight()-pad*2)));
   if(act==MotionEvent.ACTION_UP||act==MotionEvent.ACTION_POINTER_UP){
    finish();performClick();pointer=-1;drag=null;
    getParent().requestDisallowInterceptTouchEvent(false);
   }
   return true;
  }
 }
}
