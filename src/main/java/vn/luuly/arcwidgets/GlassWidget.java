package vn.luuly.arcwidgets;
import vn.luuly.arcplus.R;
import vn.luuly.arcplus.WidgetTheme;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RemoteViews;

abstract class GlassWidget extends AppWidgetProvider {
    static final String PREFS = "widget_options";
    static final String PREF_LIGHT = "light_glass";
    static final String PREF_NOTE = "widget_note";

    abstract int layout();
    abstract boolean wide();

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    final String overrideKey(){ return "skin_for_"+getClass().getSimpleName(); }
    final boolean tall(){return this instanceof PetWidget || this instanceof MonthWidget || this instanceof InboxWidget || this instanceof TasksWidget;}
    final WidgetTheme override(Context c){
        String style=prefs(c).getString(overrideKey(),"");
        return style.isEmpty()?null:new WidgetTheme(style);
    }
    final boolean light(Context c){
        WidgetTheme own=override(c);
        return own==null?prefs(c).getBoolean(PREF_LIGHT,false):own.light();
    }
    RemoteViews views(Context context, int id) {
        RemoteViews result = new RemoteViews(context.getPackageName(), layout());
        WidgetTheme own=override(context);
        boolean light=own!=null?own.light():prefs(context).getBoolean(PREF_LIGHT,false);
        int plate = wide()
            ? (light ? R.drawable.glass_wide_light : R.drawable.glass_wide_dark)
            : (light ? R.drawable.glass_square_light : R.drawable.glass_square_dark);
        int skin=prefs(context).getInt(WidgetSkin.KEY,-1);
        boolean tall=tall();
        if(own!=null)result.setImageViewBitmap(R.id.glass,own.plate(light,wide(),tall));
        else if(skin==WidgetSkin.MATERIAL)result.setImageViewBitmap(R.id.glass,
            new WidgetTheme(prefs(context).getString(WidgetSkin.THEME,"")).plate(light,wide(),tall));
        else if(skin!=-1||tall)result.setImageViewBitmap(R.id.glass,WidgetSkin.of(skin,light,wide(),tall,
            prefs(context).getInt("widget_one",0),prefs(context).getInt("widget_two",0),prefs(context).getInt(WidgetSkin.OPACITY,-1)));
        else result.setImageViewResource(R.id.glass, plate);
        result.setTextColor(R.id.value, light ? 0xff102b32 : 0xffffffff);
        result.setTextColor(R.id.label, light ? 0xe0162930 : 0xe9ffffff);
        int type=PetMotion.code(this);
        if(type>0)PetMotion.bind(context,result,id,type,-1,false);
        return result;
    }

    void refresh(Context context, AppWidgetManager manager, int id) {
        manager.updateAppWidget(id, views(context, id));
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) refresh(context, manager, id);
    }

    @Override public void onAppWidgetOptionsChanged(Context context,
            AppWidgetManager manager, int id, Bundle options) {
        refresh(context, manager, id);
    }

    static void updateAll(Context context) {

        GlassWidget[] providers = {new ClockWidget(), new DateWidget(),
            new BatteryWidget(), new NoteWidget(), new MailWidget(),
            new PhotoWidget(), new AudioWidget(), new QuickWidget(),new DayWidget(),new MonthWidget(),new InboxWidget(),
            new TasksWidget(),new WorldWidget(),new CountdownWidget(),new StorageWidget(),new SwitchesWidget(),new PetWidget()};
        update(context,providers);
    }
    static void update(Context context,GlassWidget... providers){
        AppWidgetManager manager=AppWidgetManager.getInstance(context);
        if(manager==null)return;
        for (GlassWidget provider : providers) {
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, provider.getClass()));
            provider.onUpdate(context, manager, ids);
        }
    }
}
