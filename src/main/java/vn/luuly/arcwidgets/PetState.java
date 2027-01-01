package vn.luuly.arcwidgets;

import android.content.*;
import java.time.*;

/** One companion shown on all pins. Each animal keeps its own care history, even while away. */
final class PetState {
 static final String[] KINDS={"Mèo mướp","Cún Shiba","Thỏ sữa","Gấu trúc"};
 static final String[] NAMES={"Miu","Đậu","Bông","Trúc"};
 static final int STROKE=0,FEED=1,PLAY=2,REST=3;
 static final int NORMAL=0,LOVE=1,YUM=2,FUN=3,SLEEP=4,HUNGRY=5,TIRED=6,WAKE=7;
 static final long STEP=30L*60*1000,REPLY_MS=4800L;
 final int specie;
 final String key;
 String name;
 int food,joy,energy,xp,mask,reaction;
 long time,day,until;
 boolean asleep;

 static SharedPreferences store(Context c){return c.getSharedPreferences("arc_companions",Context.MODE_PRIVATE);}
 static int species(SharedPreferences p){return Math.max(0,Math.min(KINDS.length-1,p.getInt("animal",0)));}
 static PetState current(Context c){
  SharedPreferences p=store(c);int i=species(p);
  PetState pet=new PetState(p,i,System.currentTimeMillis());
  if(!p.contains(pet.key+"time"))pet.save(p);
  return pet;
 }
 static void choose(Context c,int id,String name){
  if(id<0||id>=KINDS.length)return;
  SharedPreferences p=store(c);
  PetState pet=new PetState(p,id,System.currentTimeMillis());
  String s=name==null?"":name.replaceAll("[\\p{Cntrl}\\p{Z}]+"," ").trim();
  pet.name=s.isEmpty()?NAMES[id]:s.substring(0,s.offsetByCodePoints(0,Math.min(s.codePointCount(0,s.length()),14)));
  pet.save(p);p.edit().putInt("animal",id).apply();
 }
 PetState(SharedPreferences p,int id,long now){
  specie=id;key="pet"+id+".";
  name=p.getString(key+"name",NAMES[id]);
  food=p.getInt(key+"food",62);joy=p.getInt(key+"joy",72);energy=p.getInt(key+"energy",85);
  xp=p.getInt(key+"xp",0);time=p.getLong(key+"time",now);
  day=p.getLong(key+"day",0);mask=p.getInt(key+"mask",0);asleep=p.getBoolean(key+"sleep",false);
  reaction=p.getInt(key+"response",0);until=p.getLong(key+"until",0);
  tick(now);
 }
 void save(SharedPreferences p){
  p.edit().putString(key+"name",name).putInt(key+"food",food).putInt(key+"joy",joy)
   .putInt(key+"energy",energy).putInt(key+"xp",xp).putInt(key+"mask",mask).putLong(key+"day",day)
   .putLong(key+"time",time).putLong(key+"until",until).putInt(key+"response",reaction)
   .putBoolean(key+"sleep",asleep).apply();
 }
 private static int limit(int n){return Math.max(0,Math.min(100,n));}
 void tick(long now){
  long today=Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay();
  if(today>day){mask=0;day=today;}
  if(now<time){time=now;until=0;}
  long passed=(now-time)/STEP;
  if(passed>0){
   int n=(int)Math.min(192,passed);
   food=limit(food-(asleep?1:2)*n);joy=limit(joy-n);energy=limit(energy+(asleep?9:-1)*n);
   time+=passed*STEP;
  }
  if(now>=until||until-now>REPLY_MS)reaction=NORMAL;
 }
 int level(){return 1+xp/60;}
 int gear(){return level()>=4?2:level()>=2?1:0;}
 int pose(){
  if(asleep)return SLEEP;
  if(reaction!=NORMAL)return reaction;
  return food<25?HUNGRY:energy<20?TIRED:joy<25?LOVE:NORMAL;
 }
 String status(){
  if(asleep)return energy==100?"Ngủ đủ rồi!":"Khò khò…";
  switch(reaction){
   case LOVE:return "Thích quá đi!";
   case YUM:return "Ngon quá!";
   case FUN:return "Chơi nữa đi!";
   case WAKE:return "Chào bạn!";
   case HUNGRY:return "Cho tớ ăn nhé";
   case TIRED:return "Tớ cần ngủ";
  }
  return food<25?"Bụng réo rồi…":energy<20?"Buồn ngủ quá":joy<25?"Vuốt ve tớ nhé":"Chạm để vuốt ve";
 }
 int done(){return Integer.bitCount(mask&7);}
 String mission(){
  if(done()==3)return "Đủ 3 việc hôm nay   ·   +20 XP";
  return "Hôm nay "+done()+"/3    ·    "+((mask&1)==0?"Vuốt ve":(mask&2)==0?"Cho ăn":"Chơi cùng");
 }
 void act(int action,long now){
  tick(now);
  if(action==REST){
   asleep=!asleep;time=now;reaction=asleep?SLEEP:WAKE;until=now+REPLY_MS;return;
  }
  if(asleep||action<0||action>PLAY)return;
  until=now+REPLY_MS;
  if(action==PLAY&&(food<12||energy<15)){reaction=food<12?HUNGRY:TIRED;return;}
  boolean changed;
  if(action==FEED){changed=food<100;food=limit(food+24);reaction=YUM;}
  else if(action==PLAY){changed=true;food-=8;energy-=15;joy=limit(joy+27);reaction=FUN;}
  else{changed=joy<100;joy=limit(joy+11);reaction=LOVE;}
  int bit=1<<action;
  if((mask&bit)==0){mask|=bit;xp+=15+(done()==3?20:0);}
  else if(changed)xp+=3;
 }
}

