package com.uniquestudy.app;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.provider.Settings;

import org.json.JSONArray;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Focus {
    static final String P = "uniquestudy";
    static final Map<String, String> KNOWN = new HashMap<>();

    static {
        KNOWN.put("Facebook", "com.facebook.katana");
        KNOWN.put("Messenger", "com.facebook.orca");
        KNOWN.put("WhatsApp", "com.whatsapp");
        KNOWN.put("Instagram", "com.instagram.android");
        KNOWN.put("TikTok", "com.zhiliaoapp.musically");
        KNOWN.put("YouTube", "com.google.android.youtube");
        KNOWN.put("Telegram", "org.telegram.messenger");
        KNOWN.put("X (Twitter)", "com.twitter.android");
        KNOWN.put("Snapchat", "com.snapchat.android");
        KNOWN.put("IMO", "com.imo.android.imoim");
        KNOWN.put("Pinterest", "com.pinterest");
        KNOWN.put("Reddit", "com.reddit.frontpage");
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(P, Context.MODE_PRIVATE);
    }

    // নাম থেকে প্যাকেজ নাম; তালিকায় না থাকলে ফোনের অ্যাপের নাম মিলিয়ে খোঁজে
    static Set<String> resolve(Context c, String name) {
        Set<String> out = new HashSet<>();
        if (KNOWN.containsKey(name)) {
            out.add(KNOWN.get(name));
            return out;
        }
        PackageManager pm = c.getPackageManager();
        for (ApplicationInfo ai : pm.getInstalledApplications(0)) {
            if (name.equalsIgnoreCase(String.valueOf(pm.getApplicationLabel(ai)))) {
                out.add(ai.packageName);
            }
        }
        return out;
    }

    static boolean hasDnd(Context c) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        return nm.isNotificationPolicyAccessGranted();
    }

    static boolean hasListener(Context c) {
        String flat = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        return flat != null && flat.contains(c.getPackageName());
    }

    static void apply(Context c, boolean on, String appsJson, long endAt) {
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor e = p.edit();
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent end = PendingIntent.getBroadcast(c, 0,
                new Intent(c, FocusEnd.class), PendingIntent.FLAG_IMMUTABLE);

        if (on) {
            Set<String> pk = new HashSet<>();
            try {
                JSONArray a = new JSONArray(appsJson);
                for (int i = 0; i < a.length(); i++) pk.addAll(resolve(c, a.getString(i)));
            } catch (Exception ex) {
                // ভুল ফরম্যাট হলে শুধু ডু-নট-ডিস্টার্ব চালু হবে
            }
            e.putBoolean("on", true).putStringSet("pkgs", pk);
            if (hasDnd(c)) {
                if (!p.contains("prevFilter")) e.putInt("prevFilter", nm.getCurrentInterruptionFilter());
                nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE);
            }
            // অ্যাপ বন্ধ থাকলেও সময় শেষে ফোকাস বন্ধ হবে
            if (endAt > System.currentTimeMillis()) am.set(AlarmManager.RTC_WAKEUP, endAt, end);
        } else {
            e.putBoolean("on", false).remove("pkgs");
            if (hasDnd(c) && p.contains("prevFilter")) {
                nm.setInterruptionFilter(p.getInt("prevFilter", NotificationManager.INTERRUPTION_FILTER_ALL));
            }
            e.remove("prevFilter");
            am.cancel(end);
        }
        e.apply();
    }

    static void saveWidget(Context c, String title, String sub) {
        prefs(c).edit().putString("wt", title).putString("ws", sub).apply();
    }
                                                           }
