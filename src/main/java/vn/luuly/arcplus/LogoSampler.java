package vn.luuly.arcplus;

import android.app.AlertDialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.*;
import static vn.luuly.arcplus.Panel.*;

/** A preview-only preference. Never writes app overrides, the export selection, or the current look. */
final class LogoSampler {
 static final String PREF="catalog.preview.marks";
 static final String[] DEFAULT={"luuly_zalo","luuly_chatgpt","luuly_youtube"};
 private static final String[] EXTRA={"luuly_momo","luuly_gmail","luuly_phone","luuly_telegram","luuly_shopee"};
 private final MainActivity a;
 private String[] active,draft;
 private AlertDialog dialog;
 private EditText search;
 private LinearLayout slots;
 private int position;
 private String pendingQuery="";
 private boolean reopen;
 LogoSampler(MainActivity host){a=host;}

 static String[] normalized(Catalog catalog,String[] input){
  LinkedHashSet<String> keys=new LinkedHashSet<>();
  if(input!=null)for(String key:input)if(keys.size()<3&&catalog.names.contains(key))keys.add(key);
  Collections.addAll(keys,DEFAULT);Collections.addAll(keys,EXTRA);
  return Arrays.copyOf(keys.toArray(new String[0]),8);
 }
 private void load(){
  if(active==null)active=normalized(a.pub.catalog,a.prefs.getString(PREF,"").split(","));
 }
 String key(int i){load();return active[i];}
 void save(Bundle out){
  if(dialog!=null&&dialog.isShowing()){
   out.putStringArray("sampler.draft",draft.clone());out.putInt("sampler.pos",position);
   out.putString("sampler.query",search.getText().toString());
  }
 }
 void restore(Bundle b){
  if(b==null||!b.containsKey("sampler.draft"))return;
  draft=b.getStringArray("sampler.draft");position=Math.max(0,Math.min(2,b.getInt("sampler.pos")));
  pendingQuery=b.getString("sampler.query","");reopen=true;
 }
 void close(){if(dialog!=null)dialog.dismiss();}
 void header(LinearLayout row){
  load();
  boolean custom=!Arrays.equals(DEFAULT,Arrays.copyOf(active,3));
  TextView btn=a.pill(custom?"Đổi logo thử":"Thử logo",2,this::open);
  btn.setContentDescription("Thử logo");a.adjustSize(btn,11,14);a.single(btn);btn.setHorizontallyScrolling(false);
  a.add(row,btn,a.compact()?104:119,48,0);
  if(reopen){
   reopen=false;
   btn.post(()->{if(btn.isAttachedToWindow()&&!a.isFinishing()&&!a.isDestroyed())open();});
  }
 }
 private void apply(){
  active=normalized(a.pub.catalog,draft);
  android.content.SharedPreferences.Editor prefs=a.prefs.edit();
  if(Arrays.equals(DEFAULT,draft))prefs.remove(PREF);else prefs.putString(PREF,TextUtils.join(",",draft));
  prefs.apply();dialog.dismiss();a.show(0);
 }
 private void drawSlots(){
  for(int i=0;i<slots.getChildCount();i++){
   View v=slots.getChildAt(i);
   if(v instanceof LinearLayout)a.tiles.cancel((ImageView)((LinearLayout)v).getChildAt(0));
  }
  slots.removeAllViews();
  for(int i=0;i<3;i++){
   int pos=i;boolean current=i==position;
   if(i>0)a.gap(slots,6);
   LinearLayout cell=a.stack();a.add(slots,cell,0,-2,1);a.pad(cell,4,6);
   cell.setBackground(a.shape(current?TEAL:CARD,15,current?MINT:LINE));
   ImageView icon=a.add(cell,new ImageView(a),-1,a.height()<490?33:50,0);
   a.tiles.bind(icon,draft[i],null,null,a.style,true);
   String name=a.pub.catalog.labels.get(draft[i]);
   TextView label=a.tx(name,13,current?MINT:TEXT,true);label.setGravity(Gravity.CENTER);
   a.single(label);a.add(cell,label,-1,22,0);
   cell.setContentDescription("Vị trí "+(i+1)+" · "+name);cell.setFocusable(true);cell.setSelected(current);
   cell.setOnClickListener(v->{position=pos;search.setText("");drawSlots();});
  }
 }
 private void choose(String mark){
  // Swapping a duplicate lets people reorder three existing marks with one tap.
  for(int j=0;j<3;j++)if(draft[j].equals(mark)){draft[j]=draft[position];break;}
  draft[position]=mark;position=(position+1)%3;
  search.setText("");drawSlots();
 }
 private final class Results extends BaseAdapter {
  final List<String> keys=new ArrayList<>();
  final ListView list;
  Results(ListView v){list=v;}
  void filter(String raw){
   String q=Catalog.fold(raw);keys.clear();Catalog catalog=a.pub.catalog;
   if(q.isEmpty())keys.addAll(catalog.names);
   else{
    List<String> prefix=new ArrayList<>(),other=new ArrayList<>();
    for(String id:catalog.names)if(catalog.terms.get(id).contains(q)){
     int score=rank(catalog.labels.get(id),q);
     (score==0?keys:score==1?prefix:other).add(id);
    }
    keys.addAll(prefix);keys.addAll(other);
   }
   notifyDataSetChanged();list.setSelection(0);
  }
  public int getCount(){return keys.size();}
  public String getItem(int i){return keys.get(i);}
  public long getItemId(int i){return i;}
  public View getView(int i,View recycled,ViewGroup parent){
   LinearLayout row=(LinearLayout)recycled;
   if(row==null){
    row=a.row();a.pad(row,5,5);a.add(row,new ImageView(a),43,43,0);a.gap(row,11);
    TextView text=a.tx("",15,TEXT,true);a.single(text);a.add(row,text,0,40,1);
    TextView badge=a.tx("",15,MINT,true);badge.setGravity(Gravity.CENTER);a.add(row,badge,28,30,0);
   }
   String id=getItem(i),name=a.pub.catalog.labels.get(id);int used=Arrays.asList(draft).indexOf(id);
   a.tiles.bind((ImageView)row.getChildAt(0),id,null,null,a.style,true);
   ((TextView)row.getChildAt(2)).setText(name);
   ((TextView)row.getChildAt(3)).setText(used<0?"+":String.valueOf(used+1));
   row.setContentDescription("Chọn "+name);return row;
  }
 }
 private int rank(String label,String q){
  String folded=Catalog.fold(label);
  return folded.equals(q)?0:folded.startsWith(q)?1:2;
 }
 void open(){
  if(dialog!=null&&dialog.isShowing())return;
  load();
  if(draft==null){draft=Arrays.copyOf(active,3);position=0;}
  else draft=Arrays.copyOf(normalized(a.pub.catalog,draft),3);
  boolean wide=a.height()<485&&a.width()>=530;
  LinearLayout box=a.stack();box.setBackground(a.shape(0xff090c10,26,LINE));a.pad(box,14,12);
  dialog=new AlertDialog.Builder(a).setView(box).create();
  LinearLayout head=a.row();box.addView(head);
  TextView cancel=a.pill("Hủy",0,dialog::dismiss);a.add(head,cancel,59,46,0);
  TextView title=a.tx("Thử logo",19,TEXT,true);a.adjustSize(title,12,19);title.setGravity(Gravity.CENTER);
  a.add(head,title,0,46,1);
  TextView done=a.pill("Xong",1,this::apply);a.adjustSize(done,11,14);a.add(head,done,75,46,0);
  a.gap(box,10);
  // A ListView inside a horizontal wrap-content row would collapse to one result.
  LinearLayout main=wide?a.row():a.stack();
  a.add(box,main,-1,wide?Math.max(128,a.height()-142):0,wide?0:1);
  LinearLayout chooser=a.stack(),results=a.stack();
  if(wide){a.add(main,chooser,0,-2,1);a.gap(main,16);a.add(main,results,0,-1,1);}
  else{main.addView(chooser);a.add(main,results,-1,0,1);}
  slots=a.row();chooser.addView(slots);drawSlots();
  LinearLayout info=a.row();chooser.addView(info);
  TextView hint=a.info("Chỉ đổi ảnh xem thử");a.adjustSize(hint,10,13);a.add(info,hint,0,46,1);
  TextView reset=a.tx("Mặc định",14,MINT,true);a.pad(reset,6,4);reset.setFocusable(true);
  a.add(info,reset,-2,46,0);reset.setOnClickListener(v->{draft=DEFAULT.clone();position=0;search.setText("");drawSlots();});
  search=a.input("Tìm trong "+String.format(new Locale("vi","VN"),"%,d",a.pub.catalog.names.size())+" logo");
  search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);results.addView(search);
  TextView empty=a.info("Chưa tìm thấy logo phù hợp.");results.addView(empty);
  ListView list=new ListView(a);list.setDivider(null);list.setEmptyView(empty);
  a.add(results,list,-1,0,1);Results choices=new Results(list);list.setAdapter(choices);
  list.setOnItemClickListener((parent,v,i,id)->choose(choices.getItem(i)));
  search.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int st,int cnt,int after){}
   public void onTextChanged(CharSequence s,int st,int before,int cnt){}
   public void afterTextChanged(Editable input){choices.filter(input.toString());}
  });
  search.setText(pendingQuery);search.setSelection(pendingQuery.length());pendingQuery="";
  search.setOnEditorActionListener((v,act,event)->{
   if(act!=EditorInfo.IME_ACTION_SEARCH||choices.getCount()==0)return false;
   choose(choices.getItem(0));return true;
  });
  dialog.setOnDismissListener(d->{
   if(d!=dialog)return;
   for(int i=0;i<list.getChildCount();i++){
    View child=list.getChildAt(i);
    if(child instanceof LinearLayout)a.tiles.cancel((ImageView)((LinearLayout)child).getChildAt(0));
   }
   draft=null;dialog=null;slots=null;search=null;
  });
  dialog.show();Window w=dialog.getWindow();
  if(w!=null){
   w.setBackgroundDrawable(new ColorDrawable(0));
   w.setLayout(a.dp(Math.min(wide?742:485,a.width()-16)),a.dp(Math.min(644,a.height()-52)));
   w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  }
 }
}
