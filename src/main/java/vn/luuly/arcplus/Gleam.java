package vn.luuly.arcplus;

import android.animation.*;
import android.graphics.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
/** Direct manipulation of the preview, never a running wallpaper service. */
final class Gleam extends View {
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final Path clip=new Path();
 private float pos=-1,alpha=0;
 private ValueAnimator movement;
 private final float radius;
 private final ViewGroup group;
 private float downX,downY;
 private boolean dragged;
 private Gleam(ViewGroup group,float radius){super(group.getContext());this.group=group;this.radius=radius;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas c) {
  if(alpha<=0)return;int w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
  float cx=w*pos;
  clip.rewind();clip.addRoundRect(0,0,w,h,radius,radius,Path.Direction.CW);c.clipPath(clip);
  paint.setShader(new LinearGradient(cx-.38f*w,.15f*h,cx+.32f*w,.68f*h,new int[]{0x00ffffff,0x32d4eeff,0x6effffff,0x1cd4fafe,0x00ffffff},new float[]{0,.37f,.48f,.62f,1},Shader.TileMode.CLAMP));
  paint.setAlpha((int)(alpha*165));c.drawRect(0,0,w,h,paint);
 }
 private void shine(float start){
  if(!Motion.enabled(getContext()))return;
  if(movement!=null)movement.cancel();
  movement=ValueAnimator.ofFloat(start,1.6f);movement.setDuration(780);movement.setInterpolator(new DecelerateInterpolator());
  movement.addUpdateListener(anim->{pos=(float)anim.getAnimatedValue();alpha=1-anim.getAnimatedFraction();invalidate();});movement.start();
 }
 private void end(){
   group.animate().rotationX(0).rotationY(0).scaleX(1f).scaleY(1f).setDuration(350).setInterpolator(new OvershootInterpolator(1.55f)).start();shine(pos);
 }
 private boolean interact(View v,MotionEvent e){
  if(!Motion.rich(v.getContext())&&e.getActionMasked()==MotionEvent.ACTION_DOWN)return false;
  float fx=e.getX()/Math.max(1f,v.getWidth()),fy=e.getY()/Math.max(1f,v.getHeight());
  switch(e.getActionMasked()){
   case MotionEvent.ACTION_DOWN:
    if(movement!=null)movement.cancel();group.animate().cancel();downX=e.getX();downY=e.getY();dragged=false;
    group.setScaleX(.975f);group.setScaleY(.975f);break;
   case MotionEvent.ACTION_MOVE:
    if(Math.abs(e.getX()-downX)>ViewConfiguration.get(getContext()).getScaledTouchSlop())dragged=true;break;
   case MotionEvent.ACTION_UP:end();if(!dragged)v.performClick();return true;
   case MotionEvent.ACTION_CANCEL:end();return true;
   default:return false;
  }
  pos=fx;alpha=1;group.setRotationY((fx-.5f)*8f);group.setRotationX((.5f-fy)*9f);invalidate();return true;
 }
 static void add(ViewGroup parent,int radius,boolean animate){
  if(!Motion.rich(parent.getContext()))return;
  Gleam g=new Gleam(parent,radius);
  parent.setCameraDistance(8600*parent.getResources().getDisplayMetrics().density);
  parent.getOverlay().add(g);
  parent.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->g.layout(0,0,r-l,b-t));
  parent.setOnTouchListener(g::interact);
  parent.addOnAttachStateChangeListener(new OnAttachStateChangeListener(){
   @Override public void onViewAttachedToWindow(View v){if(animate)g.shine(-.4f);}
   @Override public void onViewDetachedFromWindow(View v){if(g.movement!=null)g.movement.cancel();}
  });
  if(animate&&parent.isAttachedToWindow())g.shine(-.4f);
 }
}
