package vn.luuly.arcwidgets;

import android.app.*;
import android.view.*;
import android.widget.*;
import static vn.luuly.arcplus.Panel.*;
import static vn.luuly.arcwidgets.MewOptions.*;
import static vn.luuly.arcwidgets.PetState.*;

/** Only care actions mutate the pet immediately. Editor controls update the current draft. */
final class MewLab {
 private final MewSettings a;
 MewLab(MewSettings host){a=host;}
 private MewOptions opt(){return a.options;}
 private void on(LinearLayout box,int key,String title){
  a.toggle(box,title,opt().on(key),b->opt().set(key,b?1:0));
 }
 private void select(LinearLayout box,String label,int key,String[] list,int cols){
  a.gap(box,9);box.addView(a.tx(label,15,TEXT,true));
  LinearLayout row=null;
  for(int i=0;i<list.length;i++){
   final int k=i;
   if(i%cols==0){a.gap(box,6);row=a.row();box.addView(row);}else a.gap(row,6);
   TextView tile=a.pill(list[i],0,()->{opt().set(key,k);a.refreshUI();});
   a.pad(tile,2,5);a.adjustSize(tile,10,14);a.select(tile,k==opt().get(key));a.add(row,tile,0,44,1);
  }
 }
 void battery(LinearLayout parent){
  MewOptions o=opt();
  LinearLayout cap=a.row();parent.addView(cap);
  a.add(cap,a.tx("Pin động",19,TEXT,true),0,-2,1);
  cap.addView(a.tx(SKINS.length+" kiểu",13,MINT,true));
  LinearLayout row=null;
  for(int i=0;i<SKINS.length;i++){
   if(i%4==0){a.gap(parent,7);row=a.row();parent.addView(row);}else a.gap(row,6);
   final int k=i;boolean picked=i==o.get(SKIN);
   LinearLayout b=a.stack();b.setGravity(Gravity.CENTER);
   b.setBackground(a.shape(picked?TEAL:CARD,17,picked?MINT:LINE));
   ImageView img=new ImageView(a);img.setImageBitmap(ArcGauge.picture(i,72,false,o.color(),128));a.add(b,img,43,43,0);
   TextView label=a.tx(SKINS[i],12,picked?MINT:TEXT,true);label.setGravity(Gravity.CENTER);a.adjustSize(label,9,13);a.add(b,label,-1,22,0);
   b.setFocusable(true);b.setSelected(picked);b.setContentDescription(SKINS[i]);
   b.setOnClickListener(v->{o.set(SKIN,k);if(o.mode==AUTO&&a.demo==0)a.demo=2;a.refreshUI();});
   a.add(row,b,0,78,1);
  }
  a.slide(parent,"Thử mức pin",0,100,a.manual,"%",v->{a.manual=v;a.demo=3;});
  a.gap(parent,10);
 }
 void meterOptions(LinearLayout controls){
  MewOptions o=opt();
  a.slide(controls,"Ngưỡng pin yếu",5,50,o.get(LOW),"%",v->o.set(LOW,v));
  a.slide(controls,"Cường độ",0,100,o.get(WAVE),"%",v->o.set(WAVE,v));
  on(controls,DIGITS,"Hiện số phần trăm");
  on(controls,PET,"Kèm thú cưng");
  on(controls,WIDGET,"Đồng bộ với widget Pin");
  controls.addView(a.info("Widget hiển thị ảnh theo mức pin ở lần cập nhật gần nhất. Chạm giờ để làm mới."));
  a.slide(controls,"Sắc màu",-1,359,o.get(HUE),"°",v->o.set(HUE,v));
 }
 void behavior(LinearLayout parent,boolean walking){
  MewOptions o=opt();
  a.title(parent,"Trang phục");
  LinearLayout box=a.panel(parent);
  select(box,"Phụ kiện",GEAR,OUTFITS,2);
  select(box,"Phối thêm",EXTRA,new String[]{"Không","Kính tròn","Nơ hồng","Áo tím"},2);
  if(walking){
   a.title(parent,"Đội bạn đi dạo");
   LinearLayout buddy=a.panel(parent);
   friends(buddy);on(buddy,BALL,"Chuyền bóng cùng nhau");
   buddy.addView(a.info("Tối đa bốn bé đi cùng. Thẻ pin chỉ hiện bé chính để tiết kiệm diện tích."));
   a.title(parent,"Hành vi");LinearLayout act=a.panel(parent);
   select(act,"Tính cách",CHAR,CHARACTERS,3);
   select(act,"Đường đi",PATH,ROUTES,3);
   on(act,PLAYFUL,"Tự nhảy và vươn vai");on(act,FALL,"Rơi và nảy khi thả");
   act.addView(a.info("Chọn Đi ngang và tốc độ 0 để giữ bé tại chỗ. Tắt rơi nếu muốn đặt bé ở độ cao bất kỳ."));
  }
  a.title(parent,"Chạm và nghỉ ngơi");LinearLayout touch=a.panel(parent);
  on(touch,TOUCH,"Cho phép vuốt ve");on(touch,ROAR,"Dỗi khi chạm liên tục");on(touch,FX,"Tim và hiệu ứng ngủ");
  touch.addView(a.info("Chạm nhanh 4 lần để thử. Vuốt qua lại trên bé để dỗ. Luôn có thể nhấn giữ để tắt."));
  on(touch,NIGHT,"Ngủ theo giờ");LinearLayout clock=a.row();touch.addView(clock);
  time(clock,FROM,"Ngủ");a.gap(clock,8);time(clock,UNTIL,"Dậy");
  touch.addView(a.info("Giờ trùng nhau sẽ bỏ qua lịch. Chế độ ngủ giữ bé nằm yên và không làm thay đổi điểm chăm sóc."));
  a.gap(parent,12);
  a.button(parent,"Khôi phục tùy chỉnh mặc định",0,()->a.confirm("Đặt lại bản đang chỉnh?","Tên, cấp độ và điểm của các bé được giữ nguyên.","Đặt lại",()->{
   int mode=o.mode;a.options=new MewOptions();a.options.mode=mode;a.demo=0;a.manual=50;a.refreshUI();
  }));
 }
 private void time(LinearLayout row,int key,String text){
  TextView b=a.pill(text+"  "+String.format(java.util.Locale.ROOT,"%02d:00",opt().get(key)),2,()->{
   android.widget.NumberPicker picker=new android.widget.NumberPicker(a);picker.setMinValue(0);picker.setMaxValue(23);
   picker.setValue(opt().get(key));picker.setWrapSelectorWheel(true);
   new AlertDialog.Builder(a).setTitle(text+" lúc").setView(picker).setNegativeButton("Hủy",null)
     .setPositiveButton("Đặt",(d,w)->{picker.clearFocus();opt().set(key,picker.getValue());a.refreshUI();}).show();
  });
  a.adjustSize(b,10,15);a.add(row,b,0,48,1);
 }
 private void friends(LinearLayout box){
  LinearLayout r=a.row();box.addView(r);MewOptions o=opt();
  int active=species(store(a));
  for(int i=0;i<4;i++){
   final int k=i;if(i!=0)a.gap(r,5);
   PetState p=new PetState(store(a),i,System.currentTimeMillis());
   LinearLayout tile=a.stack();tile.setGravity(Gravity.CENTER);
   boolean checked=(o.crew(active)&1<<i)!=0;
   tile.setBackground(a.shape(checked?TEAL:0xff171b24,15,checked?MINT:LINE));
   ImageView image=new ImageView(a);image.setImageBitmap(PetPortrait.get(i,NORMAL,o.gear(p)));a.add(tile,image,45,45,0);
   TextView desc=a.tx(i==active?"Bé chính":p.name,11,checked?MINT:SUB,true);a.single(desc);desc.setGravity(Gravity.CENTER);a.add(tile,desc,-1,22,0);
   tile.setSelected(checked);tile.setFocusable(true);tile.setContentDescription("Đi cùng "+KINDS[i]);
   tile.setOnClickListener(v->{if(k==active){a.note("Chạm vào tên ở trên để đổi bé chính");return;}
    o.set(FRIENDS,o.get(FRIENDS)^(1<<k));a.refreshUI();
   });a.add(r,tile,0,78,1);
  }
 }
 void care(){
  ScrollView scroll=new ScrollView(a);LinearLayout box=a.stack();a.pad(box,20,14);scroll.addView(box);
  AlertDialog dialog=new AlertDialog.Builder(a).setView(scroll).setPositiveButton("Xong",null).create();
  renderCare(box);dialog.show();
 }
 private void renderCare(LinearLayout box){
  PetState p=current(a);box.removeAllViews();LinearLayout top=a.row();box.addView(top);
  ImageView avatar=new ImageView(a);avatar.setImageBitmap(PetPortrait.get(p.specie,p.pose(),opt().gear(p)));a.add(top,avatar,80,80,0);
  LinearLayout title=a.stack();a.add(top,title,0,-2,1);title.addView(a.tx(p.name+"  ·  Cấp "+p.level(),18,TEXT,true));title.addView(a.tx(p.status(),14,MINT,false));
  int[] amt={p.food,p.joy,p.energy};String[] names={"No bụng","Niềm vui","Năng lượng"};
  for(int i=0;i<3;i++){
   a.gap(box,9);box.addView(a.tx(names[i]+"    "+amt[i]+"%",14,TEXT,true));
   ProgressBar meter=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
   meter.setProgressTintList(android.content.res.ColorStateList.valueOf(new int[]{0xffffbf86,MINT,0xffbbaeff}[i]));
   meter.setProgress(amt[i]);a.add(box,meter,-1,16,0);
  }
  a.gap(box,10);box.addView(a.info(p.mission()+"   ·   "+p.xp+" XP"));
  String[] actions={"Vuốt ve","Cho ăn","Chơi bóng",p.asleep?"Đánh thức":"Đi ngủ"};
  for(int j=0;j<2;j++){
   a.gap(box,7);LinearLayout row=a.row();box.addView(row);
   for(int i=j*2;i<j*2+2;i++){
    final int k=i;if(i%2==1)a.gap(row,6);
    TextView b=a.pill(actions[i],k==1?1:2,()->{
     if(current(a).asleep&&k!=REST){a.note("Đánh thức bé trước nhé");return;}
     PetWidget.care(a,k);renderCare(box);a.paint();
    });a.adjustSize(b,10,14);a.add(row,b,0,49,1);
   }
  }
 }
}
