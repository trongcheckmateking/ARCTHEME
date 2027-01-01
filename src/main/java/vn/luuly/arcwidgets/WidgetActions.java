package vn.luuly.arcwidgets;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

final class WidgetActions {
    private WidgetActions() {}
    static PendingIntent open(Context context, int id, String action) {
        Intent intent = new Intent(context, WidgetActionActivity.class);
        intent.setAction("vn.luuly.arcwidgets." + action);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(context, id, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
