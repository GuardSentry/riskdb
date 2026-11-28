package com.youlong.shield;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.os.Build;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

/**
 * 无障碍服务：监听音量键连击，触发紧急救援。
 * 注意：Android 系统对音量键事件的处理因机型/系统而异，
 * ColorOS 等深度定制系统可能不把音量键分发给无障碍服务，
 * 此时无法触发，请用 App 内的按钮验证其余流程。
 */
public class ShieldAccessibilityService extends AccessibilityService {

    private static final long WINDOW = 1200L;   // 连击时间窗
    private static final int NEED = 3;          // 连击次数
    private long[] times = new long[8];
    private int count = 0;
    private static ShieldAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        AccessibilityServiceInfo info = getServiceInfo();
        if (info == null) info = new AccessibilityServiceInfo();
        info.flags |= AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        setServiceInfo(info);
    }

    @Override
    public boolean onKeyEvent(KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN) return super.onKeyEvent(event);
        int code = event.getKeyCode();
        if (code == KeyEvent.KEYCODE_VOLUME_DOWN || code == KeyEvent.KEYCODE_VOLUME_UP) {
            long now = System.currentTimeMillis();
            if (count > 0 && now - times[count - 1] > WINDOW) count = 0;
            if (count < times.length) times[count++] = now;
            Toast.makeText(this, "音量键 " + count + "/" + NEED, Toast.LENGTH_SHORT).show();
            if (count >= NEED) {
                count = 0;
                fire();
                return true; // 消费事件，避免同时调节系统音量
            }
        }
        return super.onKeyEvent(event);
    }

    private void fire() {
        if (!SettingsCompat.canDraw(this)) {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            return;
        }
        Toast.makeText(this, "紧急救援触发：正在扫描已安装应用…", Toast.LENGTH_SHORT).show();
        new Thread(new ScanTask(getApplicationContext(), new TriggerScanCallback(getApplicationContext()))).start();
        Intent i = new Intent(this, ShieldForegroundService.class);
        i.setAction(ShieldForegroundService.ACTION_TRIGGER);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
    }

    /** 供 App 内测试按钮调用 */
    public static void simulateVolumeTriple() {
        if (instance != null) instance.fire();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override
    public void onInterrupt() { }

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }
}
