package vn.luuly.arcwidgets;
import vn.luuly.arcplus.R;
import android.content.Context;
import android.widget.RemoteViews;
public final class ClockWidget extends GlassWidget {
    @Override int layout() { return R.layout.widget_clock; }
    @Override boolean wide() { return true; }
    @Override RemoteViews views(Context context, int id) {
        RemoteViews result = super.views(context, id);
        boolean light = light(context);
        result.setTextColor(R.id.detail, light ? 0xe0162930 : 0xe9ffffff);
        result.setTextColor(R.id.secondary, light ? 0xff102b32 : 0xffffffff);
        result.setOnClickPendingIntent(R.id.widget_root, WidgetActions.open(context,id,"CLOCK"));
        result.setOnClickPendingIntent(R.id.date_block,WidgetActions.open(context,id,"DATE"));
        result.setTextViewText(R.id.label,DayWidget.alarm(context));
        return result;
    }
}
