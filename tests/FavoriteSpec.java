package vn.luuly.arcplus;

import android.view.*;
import java.util.IdentityHashMap;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;
import static vn.luuly.arcplus.StudioSpec.*;

/** Count replaced views, not frame times. This test also compiles against 4.1. */
@RunWith(RobolectricTestRunner.class)
@ConscryptMode(ConscryptMode.Mode.OFF)
@Config(sdk=37,qualifiers="vi-rVN-w411dp-h895dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FavoriteSpec {
 private void collect(View root,IdentityHashMap<View,Boolean> views){
  views.put(root,true);
  if(root instanceof ViewGroup){
   ViewGroup group=(ViewGroup)root;
   for(int i=0;i<group.getChildCount();i++)collect(group.getChildAt(i),views);
  }
 }
 @Test public void likeOnce()throws Exception{
  try(ActivityController<MainActivity> session=Robolectric.buildActivity(MainActivity.class).setup()){
   MainActivity a=session.get();waitFor(a);ArcSpec.settle(a);
   IdentityHashMap<View,Boolean> before=new IdentityHashMap<>(),after=new IdentityHashMap<>();
   collect(a.frame,before);
   View original=find(a.frame,"Yêu thích Bông gòn");
   tap(a,"Yêu thích Bông gòn");idle();
   collect(a.frame,after);int newCount=0;
   for(View view:after.keySet())if(!before.containsKey(view))newCount++;
   System.out.println("favorite tap | before="+before.size()+" after="+after.size()+" new="+newCount);
   View button=find(a.frame,"Bỏ thích Bông gòn");assertNotNull(button);
   if(!Boolean.getBoolean("arc.baseline")){
    assertEquals(0,newCount);assertSame(original,button);assertTrue(button.isSelected());assertTrue(button.isFocusable());
    assertTrue(button.getWidth()>=a.dp(48));assertTrue(button.getHeight()>=a.dp(48));
   }
   tap(a,"Yêu thích");tap(a,"Bỏ thích Bông gòn");assertNull(find(a.body,"Xem bộ Bông gòn"));
  }
 }
}
