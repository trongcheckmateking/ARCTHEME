package vn.luuly.arcplus;
import android.view.*;

/** One finger moves the logo, two fingers size and rotate it, one undo per gesture. */
final class LogoGesture implements View.OnTouchListener {
 private final MainActivity a;
 private GlassStyle start,base;
 private float x,y,distance,angle;
 private boolean active;
 LogoGesture(MainActivity a){this.a=a;}
 static float distance(MotionEvent e){return (float)Math.hypot(e.getX(1)-e.getX(0),e.getY(1)-e.getY(0));}
 static float angle(MotionEvent e){return (float)Math.toDegrees(Math.atan2(e.getY(1)-e.getY(0),e.getX(1)-e.getX(0)));}
 @Override public boolean onTouch(View v,MotionEvent e){
  if(a.draft==null||a.studio.tab!=3||a.batch.editing&&(a.batch.mask&Batch.LAYOUT)==0)return false;
  int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){
   if(a.studio.touching!=null)return false;
   a.studio.touching=this;active=true;start=base=a.draft;x=e.getX();y=e.getY();
   v.getParent().requestDisallowInterceptTouchEvent(true);return true;
  }
  if(!active)return false;
  if(action==MotionEvent.ACTION_POINTER_DOWN&&e.getPointerCount()==2){
   base=a.draft;distance=Math.max(1,distance(e));angle=angle(e);
  }else if(action==MotionEvent.ACTION_POINTER_UP&&e.getPointerCount()==2){
   int index=e.getActionIndex()==1?0:1;base=a.draft;x=e.getX(index);y=e.getY(index);
  }else if(action==MotionEvent.ACTION_MOVE){
   if(e.getPointerCount()==1){
    float scale=240f/Math.max(1,Math.min(v.getWidth(),v.getHeight()));
    a.draft=base.adjust(4,base.x+Math.round(scale*(e.getX()-x))).adjust(5,base.y+Math.round(scale*(e.getY()-y)));
   }else if(e.getPointerCount()==2&&distance>0){
    float change=(angle(e)-angle+540)%360-180;
    a.draft=base.withSize(Math.round(base.size*distance(e)/distance)).adjust(12,base.rotation+Math.round(change));
   }
   a.studio.previewColor();
  }else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
   if(action==MotionEvent.ACTION_CANCEL)a.draft=start;
   active=false;a.studio.touching=null;v.getParent().requestDisallowInterceptTouchEvent(false);a.studio.gestureDone();
  }
  return true;
 }
}
