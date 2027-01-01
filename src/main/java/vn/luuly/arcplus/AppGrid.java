package vn.luuly.arcplus;
import android.app.*;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.ColorDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.text.*;
import java.util.*;
import static vn.luuly.arcplus.Panel.*;

final class AppGrid extends BaseAdapter {
 private final MainActivity a;private final Batch batch;private final boolean library,choosing;
 private final Map<String,ResolveInfo> apps=new LinkedHashMap<>();private final Map<String,String> terms=new HashMap<>();
 private final List<String> rows=new ArrayList<>();private final LinearLayout chips;
 private final GridView grid;private final EditText search;private TextView count,all,save,edit,pin;
 private int filter;private final boolean selecting,hideLabels;private final int size;
 private final Runnable delayed=()->{reload();gridTop();};
 private void gridTop(){grid.setSelection(0);}
 AppGrid(MainActivity host,boolean library,String override){
  a=host;batch=a.batch;this.library=library;choosing=override!=null;selecting=!library&&batch.selecting;
  hideLabels=a.prefs.getBoolean("hide_labels",false)&&!selecting;
  filter=choosing?0:a.filter;
  for(ResolveInfo app:a.pub.installed){
   String key=Publisher.component(app);apps.put(key,app);
   terms.put(key,a.pub.searchTerms.containsKey(key)?a.pub.searchTerms.get(key):Catalog.fold(a.pub.label(app)+key));
  }
  boolean small=a.compact();
  LinearLayout cap=a.row();a.body.addView(cap);
  String heading=choosing?"Đổi mẫu":library?"Kho icon":selecting?"Đã chọn":"Ứng dụng";
  count=a.headline(heading);a.adjustSize(count,15,small?23:29);a.add(cap,count,0,43,1);
  if(choosing)cap.addView(a.pill("Quay lại",0,a::edit));
  else if(library){cap.addView(a.tx(String.format(new Locale("vi","VN"),"%,d mẫu",a.pub.catalog.names.size()),14,SUB,false));}
  else if(selecting){
   all=a.pill("Tất cả",2,()->{
    if(batch.keys.containsAll(rows))batch.keys.removeAll(rows);else batch.keys.addAll(rows);
    batch.name="";refresh();
   });cap.addView(all);a.gap(cap,6);cap.addView(a.pill("Hủy",0,()->{remember();a.cancelSelection();}));
  }else {
   cap.addView(a.pill("Nhóm",0,this::groups));a.gap(cap,7);
   cap.addView(a.pill("Chọn",2,()->{batch.enter();remember();a.show(1);}));
  }
  if(!choosing&&a.gallery.inside()&&a.height()>490)a.gallery.crumb();
  a.gap(a.body,11);search=a.input(library?"Tìm trong kho icon":"Tìm tên hoặc mã ứng dụng");
  search.setText(choosing?"":a.query);search.setSelection(search.length());search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
  a.body.addView(search);a.gap(a.body,9);
  HorizontalScrollView hsv=new HorizontalScrollView(a);hsv.setHorizontalScrollBarEnabled(false);a.body.addView(hsv);chips=a.row();hsv.addView(chips);
  String[] labels=library?new String[]{"Tất cả","Mới","Việt Nam","Hệ thống","Trung Quốc"}:new String[]{"Tất cả","Tự ghép","Đã chỉnh","Thư viện","Quét lại"};
  for(int j=0;j<labels.length;j++){int i=j;TextView v=a.tx(labels[i],13,TEXT,true);a.pad(v,13,10);chips.addView(v);a.gap(chips,6);
   v.setOnClickListener(t->{if(!library&&i==4){a.note("Đang quét lại…");a.load(null);return;}
    filter=i;if(!choosing)a.filter=i;styleChips();reload();gridTop();});}
  a.gap(a.body,9);
  boolean canUndo=a.prefs.contains("before_group"),recent=a.prefs.contains("last_members");
  if(!selecting&&!library&&(canUndo||recent)){
   int n=LiveGroup.Layout.decode(a.prefs.getString("last_members",null)).apps.size();
   LinearLayout undo=a.row();a.body.addView(undo);
   TextView caption=a.info(recent?"Nhóm "+n+" app":"Đã chỉnh "+a.prefs.getInt("batch_size",0)+" app");
   a.single(caption);a.adjustSize(caption,10,14);a.add(undo,caption,0,43,9);
   TextView left=canUndo?a.pill("Hoàn tác nhóm",0,a::undoBatch):a.pill("Ẩn",0,a.groups::dismissBatch);
   a.pad(left,4,5);a.adjustSize(left,10,14);a.add(undo,left,0,43,canUndo?12:5);
   if(recent){
    a.gap(undo,6);TextView right=a.pill("Ghim nhóm",2,()->{dismissKeyboard();a.groups.openBatch();});
    a.pad(right,4,5);a.adjustSize(right,10,14);a.add(undo,right,0,43,10);
   }
   a.gap(a.body,6);
  }
  grid=new GridView(a);
  int columns=a.prefs.getInt("columns",0),available=a.width()-2*Math.max(a.width()>700?(a.width()-930)/2:0,small?13:19);
  if(columns<=0)columns=Math.max(3,Math.min(9,available/(small?77:85)));
  int real=Math.max(2,Math.min(columns,available/(hideLabels?52:59)));
  size=Math.min(85,Math.max(39,available/real-12));
  grid.setNumColumns(real);grid.setVerticalSpacing(a.dp(8));grid.setHorizontalSpacing(a.dp(5));grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);grid.setSelector(new ColorDrawable(0));
  grid.setVerticalScrollBarEnabled(false);a.add(a.body,grid,-1,0,1);
  TextView none=a.info("Không tìm thấy ứng dụng phù hợp.");none.setGravity(Gravity.CENTER);a.add(a.body,none,-1,0,1);grid.setEmptyView(none);
  if(selecting){
   a.nav.removeAllViews();a.pad(a.nav,14,11);
   save=a.tap("Lưu nhóm",0,this::saveGroup);edit=a.tap("Chỉnh nhóm",1,()->{remember();a.startBatch();});
   pin=a.tap("Ghim nhóm",1,()->{remember();dismissKeyboard();
    if(a.gallery.pending())a.confirm("Ghim icon đã lưu?","Nhóm sẽ dùng các icon đã lưu. Để dùng kiểu đang thử, hãy chỉnh và lưu nhóm trước.","Ghim bản đã lưu",a.groups::review);
    else a.groups.review();
   });
   if(a.gallery.pending()){pin.setBackground(a.shape(TEAL,23,LINE));pin.setTextColor(MINT);}
   else{edit.setBackground(a.shape(TEAL,23,LINE));edit.setTextColor(MINT);}
   for(TextView t:new TextView[]{save,edit,pin}){a.pad(t,3,9);t.setHorizontallyScrolling(false);a.adjustSize(t,9,14);}
   a.add(a.nav,save,0,47,9);a.gap(a.nav,5);a.add(a.nav,edit,0,47,11);a.gap(a.nav,5);a.add(a.nav,pin,0,47,10);
  }
  grid.setAdapter(this);styleChips();reload();
  if(!choosing&&a.topItem<getCount())grid.setSelection(a.topItem);
  search.addTextChangedListener(new TextWatcher(){
   public void onTextChanged(CharSequence q,int s,int b,int c){if(!choosing)a.query=q.toString();search.removeCallbacks(delayed);search.postDelayed(delayed,70);}
   public void beforeTextChanged(CharSequence s,int x,int y,int z){}public void afterTextChanged(Editable e){}
  });
  search.setOnEditorActionListener((v,action,e)->{dismissKeyboard();return true;});
  grid.setOnItemClickListener((parent,v,pos,id)->{
   if(pos>=rows.size())return;String k=rows.get(pos);if(!choosing)remember();dismissKeyboard();
   if(choosing){a.source=k;a.edit();}
   else if(selecting){batch.toggle(k);refresh();}
   else if(!library)a.startEditor(apps.get(k));
   else a.chooseAppFor(k);
  });
  grid.setOnItemLongClickListener((parent,v,pos,id)->{
   if(library||pos>=getCount())return false;
   remember();dismissKeyboard();batch.enter();batch.toggle(rows.get(pos));if(!selecting)a.show(1);else refresh();return true;
  });
  grid.setRecyclerListener(cell->{if(cell instanceof Cell)a.tiles.cancel(((Cell)cell).image);});
 }
 private void dismissKeyboard(){InputMethodManager k=a.getSystemService(InputMethodManager.class);if(k!=null)k.hideSoftInputFromWindow(search.getWindowToken(),0);}
 private void remember(){if(grid!=null)a.topItem=Math.max(0,grid.getFirstVisiblePosition());}
 private void styleChips(){
  for(int i=0;i<chips.getChildCount();i+=2){
   TextView v=(TextView)chips.getChildAt(i);boolean set=i/2==filter;
   v.setTextColor(set?MINT:SUB);v.setBackground(a.shape(set?TEAL:CARD,19,set?0x557debc8:LINE));
  }
 }
 private void reload(){
  String q=Catalog.fold(search.getText().toString());rows.clear();
  if(library){
   for(String k:a.pub.catalog.names){
    if(filter==1&&!a.pub.catalog.added.contains(k)||filter>=2&&!new String[]{"","","VN","GT","CN"}[filter].equals(a.pub.catalog.categories.get(k)))continue;
    if(q.isEmpty()||a.pub.catalog.terms.get(k).contains(q))rows.add(k);}
  }else for(String k:apps.keySet()){
    boolean edit=a.edits.containsKey(k),hit=a.pub.auto.get(k)!=null;
    if(filter==1&&(edit||hit)||filter==2&&!edit||filter==3&&(edit||!hit))continue;
    if(q.isEmpty()||terms.get(k).contains(q))rows.add(k);
  }
  refresh();
 }
 void refresh(){
  notifyDataSetChanged();if(!selecting)return;
  int n=batch.keys.size();count.setText("Đã chọn "+n);all.setEnabled(!rows.isEmpty());all.setText(!rows.isEmpty()&&batch.keys.containsAll(rows)?"Bỏ chọn":"Tất cả");
  for(TextView v:new TextView[]{save,edit,pin}){v.setEnabled(n>0);v.setAlpha(n>0?1f:.45f);}
  edit.setText(n<1?"Chỉnh nhóm":"Chỉnh "+n+" app");
 }
 public int getCount(){return rows.size();}
 public String getItem(int i){return rows.get(i);}
 public long getItemId(int i){return i;}
 private final class Cell extends LinearLayout {
  final ImageView image;final TextView title,tag,tick;
  Cell(){
   super(a);setGravity(Gravity.CENTER);setOrientation(VERTICAL);a.pad(this,2,6);
   FrameLayout square=new FrameLayout(a);a.add(this,square,size,size,0);
   image=new ImageView(a);image.setScaleType(ImageView.ScaleType.FIT_CENTER);square.addView(image,new FrameLayout.LayoutParams(-1,-1));
   tick=a.tx("",13,BG,true);tick.setGravity(Gravity.CENTER);square.addView(tick,new FrameLayout.LayoutParams(a.dp(22),a.dp(22),Gravity.TOP|Gravity.END));
   title=a.tx("",12,TEXT,true);tag=a.tx("",10,SUB,false);
   for(TextView v:new TextView[]{title,tag}){a.single(v);v.setGravity(Gravity.CENTER);a.add(this,v,-1,v==title?23:15,0);}
  }
 }
 public View getView(int pos,View old,ViewGroup parent){
  Cell cell=old==null?new Cell():(Cell)old;String k=rows.get(pos);
  ResolveInfo app=apps.get(k);String name=library?a.pub.catalog.labels.get(k):a.pub.label(app);Custom custom=library?null:a.edits.get(k);
  boolean checked=selecting&&batch.keys.contains(k);String label=custom!=null?"Đã chỉnh":a.pub.auto.get(k)==null?"Tự ghép":"";
  cell.title.setText(name);cell.title.setTextColor(checked?MINT:TEXT);cell.title.setVisibility(hideLabels?View.GONE:View.VISIBLE);
  cell.tag.setText(label);cell.tag.setTextColor(custom==null?0xffffc383:MINT);
  cell.tag.setVisibility(library||hideLabels||selecting?View.GONE:View.VISIBLE);
  cell.tick.setVisibility(selecting?View.VISIBLE:View.GONE);
  if(selecting){
   cell.tick.setText(checked?"✓":"");cell.tick.setBackground(a.shape(checked?MINT:0xaa101117,14,checked?BG:0x75ffffff));
   cell.setBackground(a.shape(checked?TEAL:0,19,checked?0xaf86ffe9:0));
  }
  cell.setContentDescription(name+(checked?", đã chọn":""));
  a.tiles.bind(cell.image,k,app,custom,choosing?a.draft:a.working(),library);
  return cell;
 }
 void saveGroup(){
  EditText name=a.input("Tên nhóm");name.setText(batch.name);name.setSelection(name.length());name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(32)});
  LinearLayout box=a.stack();a.pad(box,19,10);box.addView(name);AlertDialog d=new AlertDialog.Builder(a).setTitle("Lưu "+batch.keys.size()+" ứng dụng").setView(box).setNegativeButton("Hủy",null).setPositiveButton("Lưu",null).show();
  d.getButton(-1).setOnClickListener(v->{
   String id=name.getText().toString().trim();if(id.isEmpty()){name.setError("Nhập tên nhóm");return;}
   Runnable go=()->{batch.save(id);d.dismiss();a.note("Đã lưu nhóm "+id);};
   if(batch.names().contains(id))a.confirm("Cập nhật nhóm","Thay danh sách ứng dụng trong “"+id+"” bằng lựa chọn hiện tại?","Thay danh sách",go);else go.run();
  });
 }
 void groups(){
  ScrollView scroll=new ScrollView(a);LinearLayout box=a.stack();a.pad(box,18,10);scroll.addView(box);
  AlertDialog d=new AlertDialog.Builder(a).setTitle("Nhóm ứng dụng").setView(scroll).setNegativeButton("Đóng",null).create();
  if(batch.names().isEmpty()){box.addView(a.info("Chọn các app thường chỉnh cùng nhau rồi nhấn Lưu nhóm."));a.gap(box,14);}
  for(String id:batch.names()){
   LinearLayout row=a.row();box.addView(row);a.gap(box,8);
   TextView pick=a.pill(id+"  ·  "+batch.members(id).size(),0,()->{
    int missing=batch.recall(id,apps.keySet());d.dismiss();a.query="";a.filter=0;a.topItem=0;a.show(1);
    if(missing>0)a.note("Bỏ qua "+missing+" ứng dụng chưa có trên máy.");
   });
   a.add(row,pick,0,-2,1);a.gap(row,8);row.addView(a.pill("Xóa",0,()->a.confirm("Xóa nhóm “"+id+"”","Các biểu tượng đã chỉnh vẫn được giữ.","Xóa",()->{batch.remove(id);d.dismiss();groups();})));
  }
  a.button(box,"Tạo nhóm mới",1,()->{d.dismiss();batch.clear();batch.enter();a.show(1);});d.show();
 }
}
