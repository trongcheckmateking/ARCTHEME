package vn.luuly.arcwidgets;

import android.app.AlertDialog;
import android.view.Gravity;
import android.widget.*;
import android.text.InputFilter;
import vn.luuly.arcplus.Panel;
import static vn.luuly.arcwidgets.PetState.*;
import static vn.luuly.arcplus.Panel.*;

final class PetPicker {
 static void show(Panel a,Runnable changed){
  ScrollView list=new ScrollView(a);LinearLayout box=a.stack();list.addView(box);a.pad(box,18,12);
  LinearLayout row=a.row();box.addView(row);
  int[] choice={species(store(a))};
  LinearLayout[] cells=new LinearLayout[KINDS.length];
  a.gap(box,12);TextView kind=a.tx("",17,TEXT,true);box.addView(kind);a.gap(box,10);
  EditText name=a.input("Tên bé");name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(14)});box.addView(name);
  a.gap(box,12);TextView detail=a.info("");box.addView(detail);a.gap(box,12);
  box.addView(a.info("Vuốt ve, cho ăn và chơi mỗi ngày để nhận thêm 20 XP. Cấp 2 có khăn, cấp 4 có vương miện. Ngủ giúp hồi sức. Chỉ số thay đổi theo thời gian, kể cả khi đóng Arc."));
  a.gap(box,10);box.addView(a.info("Mỗi bé giữ tên và tiến độ riêng trên máy. Các widget cùng hiện bé bạn chọn."));
  Runnable draw=()->{
   int id=choice[0];PetState pet=new PetState(store(a),id,System.currentTimeMillis());
   kind.setText(KINDS[id]+"   ·   Cấp "+pet.level());
   name.setText(pet.name);name.setSelection(name.length());
   detail.setText(pet.mission()+"\n"+pet.xp%60+"/60 XP đến cấp tiếp theo");
   for(int i=0;i<cells.length;i++){
    cells[i].setSelected(i==id);cells[i].setBackground(a.shape(i==id?0xff17403e:CARD,15,i==id?MINT:LINE));
   }
  };
  for(int j=0;j<cells.length;j++){
   int i=j;PetState pet=new PetState(store(a),i,System.currentTimeMillis());
   if(i>0)a.gap(row,5);LinearLayout cell=cells[i]=a.stack();cell.setGravity(Gravity.CENTER);
   a.add(row,cell,0,82,1);
   ImageView img=new ImageView(a);img.setImageBitmap(PetPortrait.get(i,NORMAL,pet.gear()));a.add(cell,img,-1,56,0);
   cell.addView(a.tx(new String[]{"Mèo","Shiba","Thỏ","Gấu"}[i],12,TEXT,true));
   cell.setContentDescription(KINDS[i]);cell.setOnClickListener(v->{if(choice[0]!=i){choice[0]=i;draw.run();}});
  }
  draw.run();
  new AlertDialog.Builder(a).setTitle("Chọn bé").setView(list).setNegativeButton("Hủy",null)
   .setPositiveButton("Lưu",(d,w)->{
     choose(a,choice[0],name.getText().toString());
     PetMotion.refresh(a,false);changed.run();
   }).show();
 }
}

