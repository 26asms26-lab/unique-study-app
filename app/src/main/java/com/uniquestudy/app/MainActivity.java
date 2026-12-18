package com.uniquestudy.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;
    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");

        // প্রথমবার অনুমতির স্ক্রিন খুলবে (প্রতিটি একবার করে)
        SharedPreferences p = Focus.prefs(this);
        if (!Focus.hasDnd(this) && !p.getBoolean("askDnd", false)) {
            p.edit().putBoolean("askDnd", true).apply();
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        } else if (!Focus.hasListener(this) && !p.getBoolean("askListener", false)) {
            p.edit().putBoolean("askListener", true).apply();
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        }
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    class Bridge {
        @JavascriptInterface
        public void setFocus(boolean on, String appsJson, double endAtMs) {
            Focus.apply(MainActivity.this, on, appsJson, (long) endAtMs);
        }

        @JavascriptInterface
        public void updateWidget(String title, String sub) {
            Focus.saveWidget(MainActivity.this, title, sub);
            UniqueWidget.refresh(MainActivity.this);
        }

        @JavascriptInterface
        public void openDnd() {
            ui.post(() -> MainActivity.this.startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
        }

        @JavascriptInterface
        public void openListener() {
            ui.post(() -> MainActivity.this.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        }
    }
}
