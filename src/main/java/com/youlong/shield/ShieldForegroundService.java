package com.youlong.shield;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.widget.Toast;

public class ShieldForegroundService extends Service {

    public static final String ACTION_TRIGGER = "com.youlong.shield.TRIGGER";
    private static boolean running = false;

    public static boolean isRunning() { return running; }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        running = true;
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) b = new Notification.Builder(this, "shield");
        else b = new Notification.Builder(this);
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(this, 0, open,
                Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        b.setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Neon Shield")
                .setContentText("实时守护运行中 · 音量键三连击触发救援")
                .setContentIntent(pi)
                .setOngoing(true);
        startForeground(1001, b.build());

        if (intent != null && ACTION_TRIGGER.equals(intent.getAction())) {
            Toast.makeText(this, "紧急救援已触发", Toast.LENGTH_LONG).show();
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() { running = false; super.onDestroy(); }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
