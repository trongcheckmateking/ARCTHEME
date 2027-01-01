package vn.luuly.arcplus;
import android.app.*;
import android.content.*;
import android.graphics.Bitmap;
import android.net.Uri;
import android.widget.*;
import java.io.*;

/** No persisted folder grant, no background scans. A PNG can only leave on a one-time request. */
final class ImagePrivacy {
 static final int PNG=141,TREE=142;
 private final MainActivity a;
 private boolean once;
 private byte[] pending;
 ImagePrivacy(MainActivity a){this.a=a;}
 boolean enabled(){return once;}
 void settings(LinearLayout box,AlertDialog dialog){
  a.title(box,"Ảnh và biểu tượng");
  box.addView(a.info("Chỉnh hoặc ghim icon sẽ không lưu ảnh vào thư viện."));
  a.gap(box,12);
  a.button(box,"Ẩn icon đã giải nén",2,()->{dialog.dismiss();explain();});
  Switch sw=new Switch(a);sw.setText("Cho xuất một PNG");sw.setTextColor(Panel.TEXT);sw.setTextSize(16);
  sw.setChecked(once);sw.setOnCheckedChangeListener((v,on)->once=on);a.add(box,sw,-1,53,0);
  box.addView(a.info("Nút xuất trong phần chỉnh một app sẽ tự ẩn sau một lần chọn nơi lưu."));

 }
 void ask(){
  if(!once||pending!=null||a.target==null||a.draft==null||a.batch.editing)return;
  a.confirm("Xuất riêng một icon?","Ảnh PNG có thể hiện trong thư viện ảnh của bạn. Chỉnh icon hoặc dùng Live Icon không cần bước này.","Chọn nơi lưu",()->{
   if(!once||a.target==null||a.draft==null||a.batch.editing||a.mode!=1)return;
   once=false;
   try{
    Bitmap icon=a.pub.icon(a.target,new Custom(a.source,a.draft),a.style);
    try{pending=Art.png(icon);}finally{icon.recycle();}
    String name="Arc-"+a.target.activityInfo.packageName+".png";
    a.edit();
    a.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
      .setType("image/png").putExtra(Intent.EXTRA_TITLE,name),PNG);
   }catch(Exception error){pending=null;a.note("Chưa xuất ảnh. Thử bật lại trong cài đặt Arc.");}
  });
 }
 void result(int code,int status,Intent data){
  Uri uri=status==Activity.RESULT_OK&&data!=null?data.getData():null;
  if(code==PNG){
   final byte[] icon=pending;pending=null;
   if(icon==null||uri==null||!"content".equals(uri.getScheme()))return;
   MainActivity.worker.execute(()->{
    try{
     try(OutputStream out=a.getContentResolver().openOutputStream(uri,"wt")){
      if(out==null)throw new IOException();out.write(icon);
     }
     ui(()->a.note("Đã xuất 1 PNG. Nút xuất đã tắt."));
    }catch(Exception error){ui(()->a.note("Không lưu được ảnh."));}
   });
  }else if(code==TREE&&uri!=null)inspect(uri);
 }
 private void explain(){
  a.confirm("Ẩn icon đã giải nén","Chọn thư mục LuuLy-Arc đã giải nén trong bộ nhớ máy, hoặc chọn riêng drawable-nodpi hay marks.\n\nArc chỉ đối chiếu tên và dung lượng tệp trong các thư mục tài nguyên. Bạn sẽ xem danh sách trước khi ẩn. Không xóa hay di chuyển ảnh.","Chọn thư mục",()->{
   try{a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION),TREE);}
   catch(Exception e){alert("Không mở được thư mục","Bạn có thể ẩn riêng album chứa icon trong ứng dụng Ảnh nếu máy hỗ trợ.");}
  });
 }
 private void ui(Runnable task){a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing())task.run();});}
 private void alert(String title,String message){
  new AlertDialog.Builder(a).setTitle(title).setMessage(message).setPositiveButton("Đóng",null).show();
 }
 private void inspect(Uri uri){
  a.note("Đang đối chiếu thư mục biểu tượng…");
  MainActivity.worker.execute(()->{
   try{
    ArcFolders folders=new ArcFolders(a,new ArcFolders.Local(a,uri),uri);
    ArcFolders.Plan plan=folders.scan();
    ui(()->{
     if(plan.count()==0){
      alert("Chưa thay đổi gì","Không tìm thấy thư mục khớp. Arc bỏ qua thư mục có tệp lạ hoặc đã ẩn. Hãy chọn thư mục icon đã giải nén trên máy.");return;
     }
     a.confirm("Ẩn "+plan.count()+" ảnh tài nguyên?","Arc sẽ tạo tệp .nomedia trong các thư mục sau.\n"+plan.description()
      +"\n\nẢnh trong các thư mục này, kể cả ảnh thêm sau, có thể bị ẩn. Tệp gốc vẫn ở nguyên vị trí.","Ẩn thư mục",()->apply(folders,plan));
    });
   }catch(Exception e){ui(()->alert("Chưa thay đổi gì","Hãy chọn thư mục đã giải nén trong bộ nhớ máy và cho phép xem thư mục đó."));}
  });
 }
 private void apply(ArcFolders folders,ArcFolders.Plan plan){
  MainActivity.worker.execute(()->{
   int n=0;
   try{n=folders.apply(plan);}catch(Exception denied){/* No attempt to widen permissions. */}
   int count=n;
   ui(()->{
    if(count==0){alert("Chưa xác nhận được tệp ẩn","Thư mục có thể đã thay đổi hoặc máy chặn tạo .nomedia. Bạn có thể ẩn riêng album icon trong Ảnh.");return;}
    alert("Đã tạo .nomedia tại "+count+"/"+plan.folders.size()+" thư mục","Mở lại Ảnh sau khi máy cập nhật thư viện. Bản sao trên đám mây có thể vẫn hiện. Để hiện lại, bật hiển thị tệp ẩn và bỏ .nomedia trong đúng thư mục icon.");
   });
  });
 }
}
