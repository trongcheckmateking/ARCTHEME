package vn.luuly.arcwidgets;

import vn.luuly.arcplus.R;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class AudioWidget extends ActionCard {
    private static final String REFRESH = "vn.luuly.arcwidgets.REFRESH_AUDIO";

    @Override RemoteViews views(Context context, int id) {
        int mask = -1;
        try {
            AudioManager manager = context.getSystemService(AudioManager.class);
            if (manager != null) {
                AudioDeviceInfo[] devices = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS);
                mask = 0;
                for (AudioDeviceInfo device : devices)
                    mask |= AudioReading.classify(device.getType());
            }
        } catch (RuntimeException ignored) { mask = -1; }
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        RemoteViews result = card(context, id, R.drawable.widget_audio_icon,
            "TAI NGHE / AUDIO", AudioReading.label(mask), time + " · Chạm để kết nối", "Làm mới");
        Intent refresh = new Intent(context, AudioWidget.class).setAction(REFRESH)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        result.setOnClickPendingIntent(R.id.action_button, PendingIntent.getBroadcast(
            context, id, refresh, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        result.setOnClickPendingIntent(R.id.widget_root, WidgetActions.open(context, id, "AUDIO"));
        return result;
    }

    @Override public void onReceive(Context context, Intent intent) {
        if (REFRESH.equals(intent.getAction())) {
            int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID);
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            for (int active : manager.getAppWidgetIds(new ComponentName(context, AudioWidget.class)))
                if (active == id) refresh(context, manager, id);
            return;
        }
        super.onReceive(context, intent);
    }
}
