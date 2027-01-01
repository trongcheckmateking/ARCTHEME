import java.nio.file.*;
import java.nio.*;
import java.util.Arrays;

/** Repack Arc's full-frame WebP animation into a wide home widget, keeping compressed frames intact. */
class MewTrack {
 static void put24(byte[] a,int p,int n){for(int i=0;i<3;i++)a[p+i]=(byte)(n>>>(8*i));}
 static int u24(byte[] a,int p){return (a[p]&255)|((a[p+1]&255)<<8)|((a[p+2]&255)<<16);}
 static void save(Path path,byte[] b)throws Exception{
  if(!Files.exists(path)||!Arrays.equals(b,Files.readAllBytes(path))) Files.write(path,b);
 }
 public static void main(String[] args)throws Exception{
  Path dir=Files.createDirectories(Path.of("app/res/drawable-nodpi-v29"));
  if(!Files.exists(dir.resolve(".nomedia")))Files.createFile(dir.resolve(".nomedia"));
  for(int k=0;k<4;k++){
   byte[] raw=Files.readAllBytes(Path.of("app/res/drawable-nodpi/pal_"+k+"_0_0.webp"));
   ByteBuffer b=ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
   if(u24(raw,24)!=167 || u24(raw,27)!=167)throw new IllegalStateException("Unrecognized canvas");
   put24(raw,24,671);
   int frames=0;
   for(int i=12;i<raw.length;){
    int n=b.getInt(i+4);if(n<=0||n>raw.length-i-8)throw new IllegalStateException();
    if(b.getInt(i)==0x464d4e41){
     if(u24(raw,i+14)!=167||u24(raw,i+17)!=167)throw new IllegalStateException("Cropped frame");
     int halfX=(int)Math.round(126*(1-Math.cos(Math.PI*frames/20)));
     put24(raw,i+8,halfX);
     put24(raw,i+20,135);
     raw[i+23]=3; // Dispose entire prior frame. Do not blend the new frame.
     frames++;
    }
    i+=8+n+(n&1);
   }
   if(frames!=40)throw new IllegalStateException("Expected a full walk");
   save(dir.resolve("stride_"+k+".webp"),raw);
  }
 }
}
