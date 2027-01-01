package vn.luuly.arcwidgets;

import android.app.PendingIntent;
import android.content.*;
import android.graphics.*;
import android.widget.RemoteViews;
import vn.luuly.arcplus.R;
import static vn.luuly.arcwidgets.PetState.*;

/** Explicit immutable broadcast targets. No service or recurring alarms. */
public final class PetWidget extends GlassWidget {
 static final int[] IDS={R.id.pet_face,R.id.pet_feed,R.id.pet_play,R.id.pet_rest};
 private static final int[] STATS={R.id.pet_stat0,R.id.pet_stat1,R.id.pet_stat2};
 private static final int[] VALS={R.id.pet_val0,R.id.pet_val1,R.id.pet_val2};
 private static final int[] BARS={R.id.pet_bar0,R.id.pet_bar1,R.id.pet_bar2};
 static final String ACTION="vn.luuly.arcwidgets.CARE.";
 @Override int layout(){return R.layout.widget_pet;}
 @Override boolean wide(){return true;}
 static Bitmap bar(int i,int amount,boolean light){
  Bitmap b=Bitmap.createBitmap(224,16,Bitmap.Config.ARGB_8888);
  Canvas c=new Canvas(b);Paint p=new Paint(3);
  p.setColor(light?0x24112342:0x33e4efff);c.drawRoundRect(0,0,224,16,8,8,p);
  p.setColor((light?new int[]{0xffba4207,0xffbc285b,0xff006c60}:new int[]{0xffffc27c,0xffff99bd,0xff64ffd0})[i]);
  if(amount>0)c.drawRoundRect(0,0,amount*2.24f,16,8,8,p);return b;
 }
 @Override RemoteViews views(Context context,int id){
  RemoteViews v=super.views(context,id);
  PetState pet=current(context);boolean light=light(context);
  int text=light?0xff0c1a30:0xfff9fbff;
  v.setTextViewText(R.id.label,pet.name);
  v.setTextViewText(R.id.value,"Cấp "+pet.level()+"   ·   "+pet.xp%60+"/60 XP");
  v.setTextViewText(R.id.pet_status,pet.status());v.setTextColor(R.id.pet_status,text);
  v.setTextViewText(R.id.pet_mission,pet.mission());v.setTextColor(R.id.pet_mission,text);
  PetMotion.render(context,v,R.id.pet_face,pet,pet.pose());
  v.setContentDescription(R.id.pet_face,"Vuốt ve "+pet.name);
  int[] amount={pet.food,pet.joy,pet.energy};
  for(int k=0;k<3;k++){
   v.setTextViewText(VALS[k],String.valueOf(amount[k]));v.setTextColor(VALS[k],text);
   v.setTextColor(STATS[k],text);v.setImageViewBitmap(BARS[k],bar(k,amount[k],light));
  }
  v.setTextViewText(R.id.pet_rest,pet.asleep?"Dậy":"Ngủ");
  for(int k=0;k<IDS.length;k++){
   Intent intent=new Intent(context,PetWidget.class).setAction(ACTION+k);
   v.setOnClickPendingIntent(IDS[k],PendingIntent.getBroadcast(context,id,intent,
     PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
   if(k>0)v.setTextColor(IDS[k],pet.asleep&&k!=REST?((text&0xffffff)|0x70000000):text);
   v.setBoolean(IDS[k],"setEnabled",!pet.asleep||k==REST);

  }
  return v;
 }
 // One coalesced refresh after a gesture. PetState also expires at the next host refresh.
 private static final android.os.Handler UI=new android.os.Handler(android.os.Looper.getMainLooper());
 private static Runnable revert;
 static void care(Context c,int action){
  PetState pet=current(c);pet.act(action,System.currentTimeMillis());pet.save(store(c));
  PetMotion.refresh(c,false);
  if(revert!=null){UI.removeCallbacks(revert);revert=null;}
  if(!pet.asleep){
   Context app=c.getApplicationContext();
   revert=()->{revert=null;PetMotion.refresh(app,false);};
   UI.postDelayed(revert,REPLY_MS+50);
  }
 }
 @Override public void onReceive(Context c,Intent i){
  if(PetMotion.TAP.equals(i.getAction())){PetMotion.tap(c);return;}
  for(int k=0;k<IDS.length;k++)if((ACTION+k).equals(i.getAction())){care(c,k);return;}
  super.onReceive(c,i);
 }
}

