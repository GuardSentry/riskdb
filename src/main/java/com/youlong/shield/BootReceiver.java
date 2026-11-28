package com.youlong.shield;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context ctx, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // 仅在用户曾开启守护后自启（用 SharedPreferences 记录）
            boolean on = ctx.getSharedPreferences(MainActivity.PREFS, Context.MODE_PRIVATE).getBoolean("guard_on", false);
            if (on) {
                Intent i = new Intent(ctx, ShieldForegroundService.class);
                if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i); else ctx.startService(i);
            }
        }
    }
}
