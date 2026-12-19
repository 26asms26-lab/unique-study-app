package com.uniquestudy.app;

import android.content.SharedPreferences;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.Set;

public class NotifListener extends NotificationListenerService {
    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        SharedPreferences p = Focus.prefs(this);
        if (!p.getBoolean("on", false)) return;
        Set<String> pk = p.getStringSet("pkgs", null);
        if (pk != null && pk.contains(sbn.getPackageName())) {
            cancelNotification(sbn.getKey());
        }
    }
}
