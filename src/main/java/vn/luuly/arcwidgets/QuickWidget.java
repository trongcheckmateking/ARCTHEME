package vn.luuly.arcwidgets;

import vn.luuly.arcplus.R;
import android.content.Context;
import android.widget.RemoteViews;

public final class QuickWidget extends ActionCard {
    @Override RemoteViews views(Context context, int id) {
        String name = prefs(context).getString("quick_name", "");
        RemoteViews result = card(context, id, R.drawable.widget_quick_icon,
            "MỞ NHANH", name.isEmpty() ? "Chọn ứng dụng" : name,
            "Chạm để mở", "Đổi app");
        result.setOnClickPendingIntent(R.id.widget_root, WidgetActions.open(context, id, "APP"));
        result.setOnClickPendingIntent(R.id.action_button, WidgetActions.open(context,id,"QUICK"));
        String pkg=prefs(context).getString("quick_app","");
        if(!pkg.isEmpty())try{
            android.graphics.drawable.Drawable d=context.getPackageManager().getApplicationIcon(pkg);
            android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(120,120,android.graphics.Bitmap.Config.ARGB_8888);
            d.setBounds(0,0,120,120);d.draw(new android.graphics.Canvas(b));result.setImageViewBitmap(R.id.symbol,b);
        }catch(Exception ignored){}
        return result;
    }
}
