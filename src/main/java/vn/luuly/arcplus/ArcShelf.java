package vn.luuly.arcplus;

import android.content.*;
import android.view.*;
import android.widget.*;
import vn.luuly.arcwidgets.CompanionPreview;
import vn.luuly.arcwidgets.MewSettings;
import static vn.luuly.arcplus.Panel.*;

/** Root navigation is independent of the contextual toolbar inside each icon theme. */
final class ArcShelf {
 static final String[] LABELS={"Khám phá","Studio","Widget","Mew","Cá nhân"};
 private static final int[] DEST={0,6,3,-1,5};
 private static final int[] ICON={R.drawable.nav_themes,R.drawable.nav_studio,R.drawable.nav_widget,R.drawable.ic_mew,R.drawable.nav_profile};
 private final MainActivity a;
 ArcShelf(MainActivity host){a=host;}
 void nav(){
  a.nav.setGravity(Gravity.CENTER);a.nav.setBackground(a.shape(0xff0b0e14,0,0));a.pad(a.nav,6,5);
  for(int i=0;i<LABELS.length;i++){
   final int dest=DEST[i];boolean selected=dest==a.tab;int tint=selected?MINT:SUB;
   LinearLayout cell=a.stack();cell.setGravity(Gravity.CENTER);cell.setFocusable(true);cell.setSelected(selected);
   if(selected)cell.setBackground(a.shape(TEAL,18,0));
   a.add(cell,a.glyph(ICON[i],tint),22,22,0);a.gap(cell,4);
   TextView label=a.tx(LABELS[i],11,tint,true);label.setGravity(Gravity.CENTER);a.adjustSize(label,8,12);a.add(cell,label,-1,17,0);
   cell.setContentDescription(LABELS[i]);
   cell.setOnClickListener(v->{if(dest<0)MewSettings.open(a);else if(!selected)a.show(dest);});
   a.add(a.nav,cell,0,a.height()<500?49:60,1);
  }
 }
 private void link(LinearLayout page,String name,String hint,int icon,Runnable go){
  LinearLayout frame=a.row();frame.setGravity(Gravity.CENTER_VERTICAL);a.pad(frame,14,13);
  frame.setBackground(a.shape(CARD,19,LINE));a.add(frame,a.glyph(icon,MINT),23,23,0);a.gap(frame,13);
  LinearLayout words=a.stack();a.add(frame,words,0,-2,1);words.addView(a.tx(name,16,TEXT,true));
  a.gap(words,4);words.addView(a.tx(hint,13,SUB,false));a.gap(frame,5);frame.addView(a.tx("›",24,SUB,true));
  frame.setContentDescription(name);frame.setFocusable(true);frame.setOnClickListener(v->go.run());page.addView(frame);a.gap(page,9);
 }
 void studio(){
  LinearLayout row=a.row();a.body.addView(row);a.add(row,a.headline("Studio"),0,-2,1);
  row.addView(a.pill("Đổi chủ đề",2,()->a.show(0)));a.gap(a.body,13);
  LinearLayout page=a.page(),plate=a.stack();a.pad(plate,14,17);plate.setBackground(Cover.of(a.style,a.dp(26),false));page.addView(plate);
  LinearLayout status=a.row();plate.addView(status);
  TextClock time=new TextClock(a);time.setFormat24Hour("HH:mm");time.setFormat12Hour("hh:mm");
  time.setTextColor(TEXT);a.adjustSize(time,17,35);a.add(status,time,0,52,1);
  status.addView(CompanionPreview.chip(a,true));a.gap(plate,21);
  for(int j=0;j<2;j++){
   LinearLayout icons=a.row();plate.addView(icons);
   for(int i=0;i<4;i++){
    String key=a.gallery.sampler.key(j*4+i);
    ImageView iv=new ImageView(a);a.add(icons,iv,0,a.compact()?53:62,1);
    iv.setContentDescription(a.pub.catalog.labels.get(key));a.tiles.bind(iv,key,null,null,a.style,true);
   }
   a.gap(plate,12);
  }
  LinearLayout pets=a.row();pets.setGravity(Gravity.CENTER);plate.addView(pets);pets.addView(CompanionPreview.chip(a,false));
  a.gap(page,14);page.addView(a.tx(Themes.name(a.style)+"   ·   "+a.style.title(),18,TEXT,true));
  a.gap(page,5);page.addView(a.info("Bản phối mẫu với giờ và pin máy. Chạm Mew để chỉnh."));a.gap(page,12);
  a.button(page,"Chỉnh chủ đề hiện tại",1,()->a.gallery.open(a.style));a.gap(page,12);
  link(page,"Ứng dụng và nhóm","Chỉnh riêng hoặc chọn nhiều ứng dụng",R.drawable.nav_apps,()->a.show(1));
  link(page,"Kho icon","Tìm và thay logo",R.drawable.nav_books,()->a.show(2));
  link(page,"Áp dụng","Art+, Live Icon và xuất APK",R.drawable.nav_done,()->a.gallery.apply());
 }
 void profile(){
  a.heading("Cá nhân","Arc Studio 5.1  ·  Lưu trên máy");
  LinearLayout page=a.page();
  link(page,"Mew và pin động",CompanionPreview.subtitle(a),R.drawable.ic_mew,()->MewSettings.open(a));
  link(page,"Kiểu đã lưu",a.getSharedPreferences("saved_looks",0).getAll().size()+" kiểu cá nhân",R.drawable.nav_books,a::savedLooks);
  link(page,"Nhóm ứng dụng",a.batch.names().size()+" nhóm đã lưu",R.drawable.nav_apps,()->a.show(1));
  link(page,"Cài đặt Arc","Mật độ icon, tên và chuyển động",R.drawable.nav_studio,a::preferences);
  link(page,"Bản cập nhật","Xem bản mới nhất trên GitHub",R.drawable.nav_done,()->{
   try{
    a.startActivity(new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://github.com/trongcheckmateking/ARCTHEME/releases/latest")));
   }catch(ActivityNotFoundException | SecurityException e){a.note("Không mở được GitHub. Hãy thử lại bằng trình duyệt.");}
  });
  a.title(page,"Bản phối trên máy");
  page.addView(a.info("Lưu kiểu icon chung và các tùy chọn Mew vào 3 ô. Khôi phục sẽ tắt Mew nổi để bạn kiểm tra trước khi bật lại."));a.gap(page,12);
  SharedPreferences saved=a.getSharedPreferences("arc_mix_50",0);
  for(int k=1;k<=3;k++){
   final String key="mix."+k;boolean used=saved.contains(key);
   LinearLayout slot=a.panel(page);
   String title=used?Themes.name(GlassStyle.decode(saved.getString(key,""))):"Chưa lưu";
   slot.addView(a.tx("Ô "+k+"   ·   "+title,16,TEXT,true));a.gap(slot,9);
   LinearLayout controls=a.row();slot.addView(controls);
   Runnable save=()->{saved.edit().putString(key,a.style.encode()).putString(key+".mew",CompanionPreview.save(a)).apply();a.show(5);};
   TextView button=a.pill(used?"Ghi đè":"Lưu bản phối",2,()->{
    if(used)a.confirm("Thay bản phối?","Ô này sẽ giữ thiết lập hiện tại.","Ghi đè",save);else save.run();
   });a.add(controls,button,0,45,1);
   if(used){
    a.gap(controls,7);TextView open=a.pill("Khôi phục",1,()->a.confirm("Khôi phục bản phối?","Cập nhật kiểu chung và Mew trong Arc. Icon đã cài ngoài máy vẫn giữ nguyên.","Khôi phục",()->{
     if(!CompanionPreview.restore(a,saved.getString(key+".mew","[]"))){a.note("Không đọc được bản phối.");return;}
     a.saveGlobal(GlassStyle.decode(saved.getString(key,"")));a.show(6);
    }));a.add(controls,open,0,45,1);
   }
   a.gap(page,10);
  }
 }
}
