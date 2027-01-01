package vn.luuly.arcplus;
import android.content.Context;
import android.net.Uri;
import android.graphics.*;
import java.io.*;
import java.util.*;
final class LocalMarks {
 static File file(Context c,String key)throws IOException{
  if(!key.matches("photo_[0-9a-f]{32}"))throw new IOException("Mã ảnh không hợp lệ");
  File folder=new File(c.getFilesDir(),"logos");if(!folder.isDirectory()&&!folder.mkdirs())throw new IOException("Lỗi thư mục");
  return new File(folder,key+".png");
 }
 static String add(Context c,Uri uri)throws IOException{
  Bitmap src=ImageDecoder.decodeBitmap(ImageDecoder.createSource(c.getContentResolver(),uri),(dec,info,s)->{
   int w=info.getSize().getWidth(),h=info.getSize().getHeight();float k=Math.min(1,720f/Math.max(w,h));
   dec.setTargetSize(Math.max(1,Math.round(w*k)),Math.max(1,Math.round(h*k)));dec.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
  });
  Bitmap out=Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(out);
  Paint p=new Paint(3);RectF dest=new RectF(36,36,204,204);
  canvas.drawRoundRect(dest,43,43,p);p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
  int x=src.getWidth()/2,y=src.getHeight()/2,r=Math.max(1,Math.min(x,y));
  canvas.drawBitmap(src,new Rect(Math.max(0,x-r),Math.max(0,y-r),Math.min(src.getWidth(),x+r),Math.min(src.getHeight(),y+r)),dest,p);
  String key="photo_"+UUID.randomUUID().toString().replace("-","");
  try(FileOutputStream stream=new FileOutputStream(file(c,key))){stream.write(Art.png(out));}
  finally{src.recycle();out.recycle();}return key;
 }
 static void clean(Context c,Set<String> keep){
  File[] files=new File(c.getFilesDir(),"logos").listFiles();
  if(files!=null)for(File f:files)if(f.getName().matches("photo_[0-9a-f]{32}\\.png")&&!keep.contains(f.getName().substring(0,38)))f.delete();
 }
}
