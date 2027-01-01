package vn.luuly.arcplus;

import android.app.AlertDialog;
import android.content.pm.ResolveInfo;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import static vn.luuly.arcplus.Panel.*;

/** One user-confirmed pin at a time. Tapping a pinned icon opens its editor. */
final class PinPicker extends BaseAdapter {
 private final MainActivity a;
 private final LiveIcons.Snapshot pins;
 private final List<ResolveInfo> visible=new ArrayList<>();
 private boolean only;
 private int widgetId=-1;
 private EditText search;
 private TextView empty;
 PinPicker(MainActivity a,LiveIcons.Snapshot pins){this.a=a;this.pins=pins;}
 void widget(int id){widgetId=id;show();}
 void onlyPinned(){only=true;show();}
 void show(){
  LinearLayout root=a.stack();a.pad(root,16,10);
  LinearLayout cap=a.row();root.addView(cap);
  a.add(cap,a.tx(widgetId<0?"Live Icon":"Chọn app cho widget",widgetId<0?22:18,TEXT,true),0,-2,1);
  TextView toggle=a.pill(only?"Tất cả":"Đã ghim",0,()->{});if(widgetId<0)cap.addView(toggle);
  toggle.setOnClickListener(v->{only=!only;toggle.setText(only?"Tất cả":"Đã ghim");filter();});
  a.gap(root,10);
  search=a.input("Tìm theo tên hoặc mã gói");root.addView(search);
  empty=a.info("");root.addView(empty);a.gap(root,6);
  ListView list=new ListView(a);list.setAdapter(this);list.setDivider(null);
  a.add(root,list,-1,Math.max(118,Math.min(485,a.height()-290)),0);
  filter();
  search.addTextChangedListener(new TextWatcher(){
   public void onTextChanged(CharSequence s,int start,int before,int count){filter();}
   public void beforeTextChanged(CharSequence s,int start,int count,int after){}
   public void afterTextChanged(Editable x){}
  });
  AlertDialog dialog=new AlertDialog.Builder(a).setView(root).setNegativeButton("Đóng",null).create();
  list.setOnItemClickListener((p,v,i,ignored)->{
   ResolveInfo r=getItem(i);dialog.dismiss();
   if(widgetId>=0)a.actions.bindTile(widgetId,r);else if(isPinned(r))a.startEditor(r);else a.actions.pin(r);
  });
  dialog.show();
 }
 private boolean isPinned(ResolveInfo r){return pins!=null&&pins.has(r);}
 private void filter(){
  visible.clear();String q=Catalog.fold(search.getText().toString());
  int exact=0;
  for(ResolveInfo r:a.pub.installed){
   if(only&&!isPinned(r))continue;
   String k=Publisher.component(r);String text=a.pub.searchTerms.get(k);
   if(!q.isEmpty()&&Catalog.fold(a.pub.label(r)).equals(q))visible.add(exact++,r);
   else if(q.isEmpty()||(text==null?Catalog.fold(a.pub.label(r)+k):text).contains(q))visible.add(r);
  }
  empty.setVisibility(visible.isEmpty()?View.VISIBLE:View.GONE);
  empty.setText(only&&q.isEmpty()?"Chưa có lối tắt Arc. Chọn Tất cả để ghim.":"Không tìm thấy ứng dụng.");
  notifyDataSetChanged();
 }
 @Override public int getCount(){return visible.size();}
 @Override public ResolveInfo getItem(int i){return visible.get(i);}
 @Override public long getItemId(int i){return i;}
 final class Row extends LinearLayout {
  final TextView title,subtitle,action;
  final ImageView icon;
  Row(){
   super(a);setGravity(Gravity.CENTER_VERTICAL);a.pad(this,1,6);
   icon=new ImageView(a);a.add(this,icon,48,48,0);a.gap(this,10);
   LinearLayout text=a.stack();a.add(this,text,0,-2,1);
   title=a.tx("",16,TEXT,true);a.single(title);text.addView(title);a.gap(text,3);
   subtitle=a.tx("",12,SUB,false);a.single(subtitle);text.addView(subtitle);
   a.gap(this,6);action=a.tx("",13,MINT,true);a.pad(action,10,7);addView(action);
  }
 }
 @Override public View getView(int i,View old,ViewGroup parent){
  Row row=old instanceof Row?(Row)old:new Row();ResolveInfo r=getItem(i);
  String key=Publisher.component(r);boolean pinned=isPinned(r);
  row.title.setText(a.pub.label(r));row.subtitle.setText(r.activityInfo.packageName);
  row.action.setText(widgetId>=0?"Chọn":pinned?"Chỉnh":"Ghim");row.action.setBackground(a.shape(pinned?CARD:TEAL,18,LINE));
  a.tiles.bind(row.icon,key,r,a.edits.get(key),a.style,false);
  return row;
 }
}
