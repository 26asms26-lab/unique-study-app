package com.uniquestudy.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

public class UniqueWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        SharedPreferences p = Focus.prefs(c);
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
            v.setTextViewText(R.id.wTitle, p.getString("wt", "Unique Study"));
            v.setTextViewText(R.id.wSub, p.getString("ws", ""));
            Intent i = new Intent(c, MainActivity.class);
            v.setOnClickPendingIntent(R.id.wRoot,
                    PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_IMMUTABLE));
            m.updateAppWidget(id, v);
        }
    }

    static void refresh(Context c) {
        int[] ids = AppWidgetManager.getInstance(c)
                .getAppWidgetIds(new ComponentName(c, UniqueWidget.class));
        Intent i = new Intent(c, UniqueWidget.class);
        i.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
        c.sendBroadcast(i);
    }
}
