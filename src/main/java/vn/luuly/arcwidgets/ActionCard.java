package vn.luuly.arcwidgets;

import vn.luuly.arcplus.R;
import android.content.Context;
import android.widget.RemoteViews;

abstract class ActionCard extends GlassWidget {
    @Override int layout() { return R.layout.widget_action; }
    @Override boolean wide() { return true; }

    RemoteViews card(Context context, int id, int icon, String label,
                     String value, String detail, String button) {
        RemoteViews result = super.views(context, id);
        boolean light = light(context);
        int color = light ? 0xff102b32 : 0xffffffff;
        result.setTextColor(R.id.detail, light ? 0xe0162930 : 0xe9ffffff);
        result.setTextColor(R.id.action_button, color);
        result.setImageViewResource(R.id.symbol, icon);
        result.setTextViewText(R.id.label, label);
        result.setTextViewText(R.id.value, value);
        result.setTextViewText(R.id.detail, detail);
        result.setTextViewText(R.id.action_button, button);
        return result;
    }
}
