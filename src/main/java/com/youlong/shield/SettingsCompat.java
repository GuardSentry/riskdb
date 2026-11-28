package com.youlong.shield;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

public class SettingsCompat {
    public static boolean canDraw(Context c) {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(c);
    }
}
