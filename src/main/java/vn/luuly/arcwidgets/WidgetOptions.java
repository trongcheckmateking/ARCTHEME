package vn.luuly.arcwidgets;

import android.app.*;
import android.content.*;
import android.widget.*;
import android.text.InputFilter;
import java.time.LocalDate;
import vn.luuly.arcplus.Panel;

/** Keep all edits local to the dialog until Save. */
final class WidgetOptions {
 final Panel a;
 final Runnable redraw;
 final SharedPreferences p;
 WidgetOptions(Panel a,Runnable redraw){this.a=a;this.redraw=redraw;p=GlassWidget.prefs(a);}
 void open(String action){
  switch(action){
   case "TASKS":tasks();break;
   case "WORLD":world();break;
   case "COUNTDOWN":countdown();break;
  }
 }
 LinearLayout block(){LinearLayout content=a.stack();a.pad(content,19,10);return content;}
 AlertDialog.Builder dialog(String title,LinearLayout content){
  ScrollView list=new ScrollView(a);list.addView(content);
  return new AlertDialog.Builder(a).setTitle(title).setView(list).setNegativeButton("Hủy",null);
 }
 EditText field(LinearLayout card,String hint,String v,int limit){
  EditText e=a.input(hint);e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(limit)});
  e.setText(v);e.setSelection(e.length());card.addView(e);a.gap(card,9);return e;
 }
 private AlertDialog editing;
 private EditText[] fields;
 void saveDraft(android.os.Bundle out){
  if(editing==null||!editing.isShowing()||fields==null)return;
  String[] text=new String[fields.length];
  for(int i=0;i<fields.length;i++){
   EditText f=fields[i];text[i]=f.getText().toString();
   if(f.hasFocus()){out.putInt("taskFocus",i);out.putInt("taskCursor",f.getSelectionStart());}
  }
  out.putStringArray("taskText",text);
 }
 void restoreDraft(android.os.Bundle state){
  String[] text=state.getStringArray("taskText");
  if(text==null||text.length!=3)return;
  tasks();
  for(int i=0;i<fields.length;i++){
   fields[i].setText(text[i]);
   if(state.getInt("taskFocus",-1)==i){
    fields[i].requestFocus();
    fields[i].setSelection(Math.max(0,Math.min(fields[i].length(),state.getInt("taskCursor"))));
   }
  }
 }
 void tasks(){
  LinearLayout card=block();
  EditText[] items=new EditText[3];
  for(int i=0;i<3;i++)items[i]=field(card,"Việc "+(i+1),TasksWidget.task(a,i),70);
  card.addView(a.info("Để trống để bỏ một việc. Danh sách này chỉ lưu trong Arc."));
  fields=items;editing=dialog("Việc cần làm",card).setPositiveButton("Lưu",(d,k)->{
   String[] values=new String[3];for(int i=0;i<3;i++)values[i]=items[i].getText().toString();
   TasksWidget.store(a,values);redraw.run();
  }).show();
  editing.setOnDismissListener(d->{if(editing==d){editing=null;fields=null;}});
 }
 void world(){
  LinearLayout card=block();int[] picked={WorldWidget.city(a,0),WorldWidget.city(a,1)};
  for(int i=0;i<2;i++){
   int side=i;
   TextView name=a.tap(WorldWidget.CITY[picked[i]],0,()->{});card.addView(name);a.gap(card,8);
   name.setOnClickListener(v->new AlertDialog.Builder(a).setTitle(side==0?"Bên trái":"Bên phải")
    .setSingleChoiceItems(WorldWidget.CITY,picked[side],(d,j)->{
     picked[side]=j;name.setText(WorldWidget.CITY[j]);d.dismiss();
    }).setNegativeButton("Hủy",null).show());
  }
  dialog("Giờ thế giới",card).setPositiveButton("Lưu",(d,k)->{
   p.edit().putInt("zone_0",picked[0]).putInt("zone_1",picked[1]).apply();redraw.run();
  }).show();
 }
 void countdown(){
  LinearLayout card=block();
  EditText title=field(card,"Tên sự kiện",p.getString(CountdownWidget.TITLE,""),42);
  LocalDate saved=CountdownWidget.date(a);LocalDate[] target={saved==null?LocalDate.now().plusDays(7):saved};
  TextView day=a.tap(CountdownWidget.display(target[0]),2,()->{});card.addView(day);a.gap(card,10);
  TextView value=a.info(CountdownWidget.distance(LocalDate.now(),target[0]));card.addView(value);
  day.setOnClickListener(v->new DatePickerDialog(a,(picker,y,m,d)->{
   target[0]=LocalDate.of(y,m+1,d);day.setText(CountdownWidget.display(target[0]));
   value.setText(CountdownWidget.distance(LocalDate.now(),target[0]));
  },target[0].getYear(),target[0].getMonthValue()-1,target[0].getDayOfMonth()).show());
  AlertDialog.Builder b=dialog("Đếm ngược",card).setPositiveButton("Lưu",(d,k)->{
   String name=title.getText().toString().trim();
   p.edit().putString(CountdownWidget.TITLE,name.isEmpty()?"Đếm ngược":name).putString(CountdownWidget.DAY,target[0].toString()).apply();redraw.run();
  });
  if(saved!=null)b.setNeutralButton("Bỏ mốc",(d,k)->{p.edit().remove(CountdownWidget.TITLE).remove(CountdownWidget.DAY).apply();redraw.run();});
  b.show();
 }
}
