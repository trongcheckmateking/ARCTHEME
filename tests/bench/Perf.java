package vn.luuly.arcplus;
import android.graphics.*;
import android.content.*;
import org.junit.*;
import static org.junit.Assert.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import java.util.*;
import java.lang.management.*;
@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class Perf {
 LegacyArt oldArt;Art art;
 static final String[] names={"luuly_zalo","luuly_chatgpt","luuly_momo","luuly_youtube"};
 static long now(){return ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();}
 double run(boolean opt,int round)throws Exception{
  long t=now();
  for(int i=0;i<12;i++)for(String n:names){
   int v=33+(round*12+i)%76;
   Bitmap b=opt?art.render(n,GlassStyle.preset(9).adjust(3,v+20)):oldArt.render(n,LegacyGlassStyle.preset(9).adjust(3,v+20));b.recycle();
  }
  return (now()-t)/1e6;
 }
 @Test public void compare()throws Exception {
  Context c=RuntimeEnvironment.getApplication();
  oldArt=new LegacyArt(c);art=new Art(c);
  for(String n:names)assertTrue(n,oldArt.render(n,LegacyGlassStyle.preset(9)).sameAs(art.render(n,GlassStyle.preset(9))));
  for(int i=0;i<2;i++){run(true,i);run(false,i);}
  double[] fresh=new double[7],old=new double[7];
  for(int i=0;i<7;i++)if(i%2==0){old[i]=run(false,i);fresh[i]=run(true,i);}else{fresh[i]=run(true,i);old[i]=run(false,i);}
  Arrays.sort(fresh);Arrays.sort(old);
  System.out.println("3.1 CPU ms for 12 previews of 4 icons = "+Arrays.toString(old));
  System.out.println("4.2 CPU ms for 12 previews of 4 icons = "+Arrays.toString(fresh));
  System.out.println("Median reduction percentage = "+(100*(1-fresh[3]/old[3])));
 }
}
