package vn.luuly.arcwidgets;

import vn.luuly.arcplus.R;
import android.content.Context;
import android.graphics.Bitmap;
import android.widget.RemoteViews;

public final class PhotoWidget extends GlassWidget {
    @Override int layout() { return R.layout.widget_photo; }
    @Override boolean wide() { return true; }

    @Override RemoteViews views(Context context, int id) {
        RemoteViews result = super.views(context, id);
        Bitmap photo = PhotoStore.read(context);
        if (photo == null) result.setImageViewResource(R.id.photo, R.drawable.widget_photo_icon);
        else result.setImageViewBitmap(R.id.photo, photo);
        result.setTextViewText(R.id.value, photo == null ? "Chọn ảnh" : "Mở thư viện");
        result.setTextColor(R.id.action_button, light(context)
            ? 0xff102b32 : 0xffffffff);
        result.setOnClickPendingIntent(R.id.widget_root, WidgetActions.open(context, id, photo==null?"PHOTO":"GALLERY"));
        result.setOnClickPendingIntent(R.id.action_button, WidgetActions.open(context, id, "LOCKET"));
        return result;
    }
}
