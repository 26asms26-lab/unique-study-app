package com.uniquestudy.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class FocusEnd extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Focus.apply(c, false, "[]", 0);
    }
}
