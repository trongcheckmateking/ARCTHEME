package vn.luuly.arcplus;
import android.app.AlertDialog;
import android.graphics.drawable.ColorDrawable;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import static vn.luuly.arcplus.Panel.*;

/** Search a cached list of folded names and synonyms. At most one result per family. */
final class ThemeFinder {
 interface Select{void take(GlassStyle style);}
 private static final int N=Themes.all.length;
 private static final String[] labels=new String[N],tags=new String[N],recipes=new String[Themes.TOTAL];
 static{
  for(int f=0;f<N;f++){
   labels[f]=Catalog.fold(Themes.all[f].name);
   tags[f]=Catalog.fold(Atlas.keywords[f]+" "+Themes.all[f].detail);
   for(int j=0;j<Themes.size(f);j++){
    int id=Themes.index(f,j);recipes[id]=Catalog.fold(GlassStyle.preset(id).title());
   }
  }
 }
 static final class Hit{
  final int f,id,rank;
  Hit(int f,int id,int rank){this.f=f;this.id=id;this.rank=rank;}
 }
 static List<Hit> results(String query){
  String q=Catalog.fold(query);
  ArrayList<Hit> hits=new ArrayList<>();
  for(int k=0;k<N;k++){
   int f=(k+8)%N;
   int rank=q.isEmpty()?0:labels[f].equals(q)?1:labels[f].startsWith(q)?4:labels[f].contains(q)?5:tags[f].contains(q)?8:10;
   int select=-1;
   if(rank>1)for(int v=0;v<Themes.size(f);v++){
    int id=Themes.index(f,v);String name=recipes[id];
    int relevance=name.equals(q)||q.equals(labels[f]+name)?2:name.startsWith(q)?6:name.contains(q)||((labels[f]+name).contains(q))?7:10;
    if(relevance<rank){rank=relevance;select=id;}
   }
   if(rank<10)hits.add(new Hit(f,select,rank));
  }
  hits.sort((x,y)->Integer.compare(x.rank,y.rank));
  return hits;
 }
 static void open(MainActivity a,Select select){
  LinearLayout content=a.stack();a.pad(content,15,17);
  content.setBackground(a.shape(0xff090a0f,24,LINE));
  LinearLayout head=a.row();content.addView(head);
  a.add(head,a.tx("Tìm chủ đề",21,TEXT,true),0,43,1);
  AlertDialog dialog=new AlertDialog.Builder(a).setView(content).create();
  head.addView(a.pill("Đóng",0,dialog::dismiss));a.gap(content,10);
  EditText query=a.input("Tên bộ, chất liệu hoặc kiểu");
  query.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);content.addView(query);
  a.gap(content,8);TextView empty=a.info("Thử tên ngắn hơn, như “gấu” hoặc “sắt”.");
  content.addView(empty);
  ListView rows=new ListView(a);rows.setDivider(null);rows.setVerticalScrollBarEnabled(false);
  rows.setEmptyView(empty);a.add(content,rows,-1,Math.max(132,Math.min(510,a.height()-240)),0);
  class Options extends BaseAdapter {
   List<Hit> list=results("");
   public int getCount(){return list.size();}
   public Hit getItem(int i){return list.get(i);}
   public long getItemId(int i){return getItem(i).f;}
   GlassStyle style(Hit h){return h.id<0?a.gallery.recent(h.f):GlassStyle.preset(h.id);}
   public View getView(int i,View old,ViewGroup parent){
    LinearLayout row=(LinearLayout)old;
    if(row==null){
     row=a.row();a.pad(row,4,9);a.add(row,new ImageView(a),56,56,0);a.gap(row,12);
     LinearLayout col=a.stack();a.add(row,col,0,-2,1);
     TextView title=a.tx("",16,TEXT,true);a.single(title);col.addView(title);a.gap(col,4);
     TextView subtitle=a.tx("",13,SUB,false);a.single(subtitle);col.addView(subtitle);
     row.addView(a.tx("›",25,MINT,false));
    }
    Hit h=getItem(i);GlassStyle style=style(h);
    a.tiles.bind((ImageView)row.getChildAt(0),a.gallery.sampler.key(0),null,null,style,true);
    LinearLayout col=(LinearLayout)row.getChildAt(2);
    ((TextView)col.getChildAt(0)).setText(Themes.name(style));
    ((TextView)col.getChildAt(2)).setText(style.title()+"  ·  "+Themes.size(h.f)+" kiểu");
    row.setContentDescription(Themes.name(style)+" · "+style.title());return row;
   }
   void choose(int i){GlassStyle value=style(getItem(i));dialog.dismiss();select.take(value);}
  }
  Options model=new Options();rows.setAdapter(model);
  rows.setOnItemClickListener((p,v,i,id)->model.choose(i));
  query.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int start,int count,int after){}
   public void onTextChanged(CharSequence s,int start,int before,int count){}
   public void afterTextChanged(Editable s){model.list=results(s.toString());model.notifyDataSetChanged();rows.setSelection(0);}
  });
  query.setOnEditorActionListener((v,code,event)->{
   if(code==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH&&model.getCount()>0){model.choose(0);return true;}return false;
  });
  dialog.setOnDismissListener(d->{for(int i=0;i<rows.getChildCount();i++){View child=rows.getChildAt(i);if(child instanceof LinearLayout)a.tiles.cancel((ImageView)((LinearLayout)child).getChildAt(0));}});
  dialog.show();Window w=dialog.getWindow();
  if(w!=null){w.setBackgroundDrawable(new ColorDrawable(0));w.setLayout(a.dp(Math.min(540,a.width()-20)),WindowManager.LayoutParams.WRAP_CONTENT);
   w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);}
  query.requestFocus();
 }
}
