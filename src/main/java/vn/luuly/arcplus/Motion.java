package vn.luuly.arcplus;

import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.content.Context;
import android.os.*;
import android.view.View;
import android.view.animation.*;

final class Motion {
 static boolean enabled(Context c){return ValueAnimator.areAnimatorsEnabled()&&!c.getSharedPreferences("local",0).getBoolean("still",false);}
 static boolean rich(Context c){
  if(!enabled(c))return false;
  try{ActivityManager a=c.getSystemService(ActivityManager.class);
  PowerManager p=c.getSystemService(PowerManager.class);
  return (a==null||!a.isLowRamDevice())&&(p==null||(!p.isPowerSaveMode()&&p.getCurrentThermalStatus()<PowerManager.THERMAL_STATUS_MODERATE));}catch(RuntimeException unavailable){return false;}
 }
 static void enter(View v){
  v.animate().cancel();v.setTranslationY(0);v.setAlpha(1);
  if(!enabled(v.getContext()))return;
  boolean rich=rich(v.getContext());v.setAlpha(rich?.74f:.91f);
  if(rich)v.setTranslationY(8*v.getResources().getDisplayMetrics().density);
  v.animate().alpha(1).translationY(0).setDuration(rich?215:105).setInterpolator(rich?new OvershootInterpolator(.72f):new DecelerateInterpolator()).start();
 }
}
