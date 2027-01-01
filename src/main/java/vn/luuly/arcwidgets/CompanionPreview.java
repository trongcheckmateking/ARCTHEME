package vn.luuly.arcwidgets;

import android.content.*;
import android.view.View;
import android.os.Bundle;
import static vn.luuly.arcwidgets.PetState.*;
import static vn.luuly.arcwidgets.MewOptions.*;
import org.json.*;

/** The combined preview is display-only and never starts the floating service. */
public final class CompanionPreview {
 public static View chip(Context c,boolean power){
  MewOptions o=read(c);PetState p=current(c);
  Intent i=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
  int amount=level(i);boolean charge=charging(i);
  o.size=power?53:64;o.alpha=100;o.mode=power?POWER:WALK;
  MewFace face=new MewFace(c);face.show(o,p,amount,charge,power,o.mood(p,amount,charge),o.move&&animations(c));
  face.setOnClickListener(v->MewSettings.open((android.app.Activity)c));face.setContentDescription("Tùy chỉnh Mew");return face;
 }
 public static String subtitle(Context c){
  MewOptions o=read(c);return current(c).name+"   ·   "+TITLES[o.mode]+"   ·   "+SKINS[o.get(SKIN)];
 }
 public static String save(Context c){
  MewOptions o=read(c);JSONArray a=new JSONArray();
  for(int n:new int[]{o.mode,o.size,o.speed,o.alpha,o.tint,o.move?1:0,o.charge?1:0,species(store(c))})a.put(n);
  for(int k:o.cfg)a.put(k);
  return a.toString();
 }
 public static boolean restore(Context c,String raw){
  try{
   JSONArray a=new JSONArray(raw);if(a.length()!=8+DEFAULT.length)return false;
   MewOptions o=new MewOptions();o.mode=clamp(a.getInt(0),0,3);o.size=clamp(a.getInt(1),48,100);o.speed=clamp(a.getInt(2),0,90);
   o.alpha=clamp(a.getInt(3),40,100);o.tint=clamp(a.getInt(4),0,3);o.move=a.getInt(5)==1;o.charge=a.getInt(6)==1;
   int animal=clamp(a.getInt(7),0,3);
   for(int i=0;i<DEFAULT.length;i++)o.set(i,a.getInt(8+i));
   c.stopService(new Intent(c,MewService.class));MewService.active=false;
   o.save(c);store(c).edit().putInt("animal",animal).apply();PetMotion.refresh(c,true);return true;
  }catch(JSONException e){return false;}
 }
}
