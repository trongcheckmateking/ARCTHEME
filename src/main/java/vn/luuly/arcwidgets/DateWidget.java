package vn.luuly.arcwidgets;
import vn.luuly.arcplus.R;
import android.content.Context;
import android.widget.RemoteViews;
public final class DateWidget extends GlassWidget {
    @Override int layout() { return R.layout.widget_date; }
    @Override boolean wide() { return false; }
    @Override RemoteViews views(Context context, int id) {
        RemoteViews result = super.views(context, id);
        boolean light = light(context);
        result.setTextColor(R.id.detail, light ? 0xe0162930 : 0xe9ffffff);
        result.setOnClickPendingIntent(R.id.widget_root, WidgetActions.open(context,id,"DATE"));
        return result;
    }
}
