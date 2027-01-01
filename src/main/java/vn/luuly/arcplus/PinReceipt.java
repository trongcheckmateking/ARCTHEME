package vn.luuly.arcplus;

import android.app.PendingIntent;
import android.content.*;

/** The launcher sends this only after the user accepts a pin request. */
public final class PinReceipt extends BroadcastReceiver {
 private static final String PIN="vn.luuly.arcplus.PIN.";
 static IntentSender sender(Context c,String id){
  Intent callback=new Intent(c,PinReceipt.class).setAction(PIN+id);
  return PendingIntent.getBroadcast(c,0,callback,PendingIntent.FLAG_ONE_SHOT|PendingIntent.FLAG_IMMUTABLE).getIntentSender();
 }
 @Override public void onReceive(Context context,Intent i){
  if(i.getAction()==null||!i.getAction().startsWith(PIN))return;
  ApplyScreen screen=PackInstaller.foreground.get();
  if(screen!=null)screen.receipt(i.getAction().substring(PIN.length()));
 }
}
