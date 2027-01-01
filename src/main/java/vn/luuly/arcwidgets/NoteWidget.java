package vn.luuly.arcwidgets;
import vn.luuly.arcplus.R;
import android.content.Context;
import android.widget.RemoteViews;
public final class NoteWidget extends GlassWidget {
    @Override int layout() { return R.layout.widget_note; }
    @Override boolean wide() { return true; }
    @Override RemoteViews views(Context context, int id) {
        RemoteViews result = super.views(context, id);
        String note = prefs(context).getString(PREF_NOTE, "");
        result.setTextViewText(R.id.value, note.trim().isEmpty()
            ? context.getString(R.string.note_placeholder) : note);
        result.setOnClickPendingIntent(R.id.widget_root, WidgetActions.open(context,id,"NOTE"));
        return result;
    }
}
