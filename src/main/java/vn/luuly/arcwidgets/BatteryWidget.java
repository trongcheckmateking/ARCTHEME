package vn.luuly.arcwidgets;
import vn.luuly.arcplus.R;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class BatteryWidget extends GlassWidget {
    private static final String REFRESH = "vn.luuly.arcwidgets.REFRESH_BATTERY";
    @Override int layout() { return R.layout.widget_battery; }
    @Override boolean wide() { return false; }

    
    @Override RemoteViews views(Context context, int id) {
        RemoteViews result = super.views(context, id);
        boolean light = light(context);
        result.setTextColor(R.id.detail, light ? 0xe0162930 : 0xe9ffffff);

        // The battery intent is a system sticky broadcast. No background service,
        // listener or runtime permission is needed to take this snapshot.
        Intent data = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = data == null ? -1
            : BatteryReading.percentage(data.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
                         data.getIntExtra(BatteryManager.EXTRA_SCALE, -1));
        MewOptions opts=MewOptions.read(context);
        boolean meter=level>=0 && opts.on(MewOptions.WIDGET);
        result.setViewVisibility(R.id.mew_meter,meter?android.view.View.VISIBLE:android.view.View.GONE);
        if(meter) {
            boolean plug=MewOptions.charging(data);
            result.setImageViewBitmap(R.id.mew_meter,ArcGauge.picture(opts.get(MewOptions.SKIN),level,plug,
              opts.low(level)&&!plug?0xffff765b:opts.color(),96));
        }
        if (level >= 0) {
            result.setTextViewText(R.id.value, level + "%");
            int state=data.getIntExtra(BatteryManager.EXTRA_STATUS,0);
            result.setTextViewText(R.id.label,state==BatteryManager.BATTERY_STATUS_FULL?"ĐẦY PIN":state==BatteryManager.BATTERY_STATUS_CHARGING?"ĐANG SẠC":"PIN THIẾT BỊ");
            result.setProgressBar(R.id.progress, 100, level, false);
            result.setTextViewText(R.id.detail, 
                new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()) + " · Làm mới");
        } else {
            result.setTextViewText(R.id.value, "—%");
            result.setProgressBar(R.id.progress, 100, 0, false);
            result.setTextViewText(R.id.detail, "Chạm để cập nhật");
        }
        Intent refresh = new Intent(context, BatteryWidget.class);
        refresh.setAction(REFRESH);
        refresh.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        PendingIntent click = PendingIntent.getBroadcast(context, id, refresh,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        result.setOnClickPendingIntent(R.id.detail, click);
        result.setOnClickPendingIntent(R.id.widget_root, WidgetActions.open(context,id,"BATTERY"));
        PetMotion.bind(context,result,id,PetMotion.PIN,level,data!=null&&
          data.getIntExtra(BatteryManager.EXTRA_STATUS,0)==BatteryManager.BATTERY_STATUS_CHARGING);
        return result;
    }

    @Override public void onReceive(Context context, Intent intent) {
        if (REFRESH.equals(intent.getAction())) {
            int requested = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                                               AppWidgetManager.INVALID_APPWIDGET_ID);
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] active = manager.getAppWidgetIds(new ComponentName(context, BatteryWidget.class));
            for (int id : active) if (id == requested) refresh(context, manager, id);
            return;
        }
        super.onReceive(context, intent);
    }
}
