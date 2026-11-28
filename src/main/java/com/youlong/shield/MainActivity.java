package com.youlong.shield;

import android.Manifest;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class MainActivity extends Activity implements DbCallback {

    public static final String PREFS = "shield_prefs";
    private static final String GREEN = "#00A94F";
    private static final String GREEN_DARK = "#00843D";
    private static final String INK = "#263238";
    private static final String GRAY = "#7A878C";
    private static final String LINE = "#E3E8EA";
    private static final String BG = "#F4F6F7";
    private static final String AMBER = "#C77700";
    private static final String RED = "#D93025";

    private TextView statusView, permSummary, dbInfo;
    private LinearLayout permContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createChannel();
        VirusDb.loadCache(this);
        buildUi();
        refresh();
        new Thread(new DbFetchTask(this, this)).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor(BG));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), 0, dp(16), dp(28));

        // 顶部绿色品牌区
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(30), dp(18), dp(24));
        GradientDrawable hbg = new GradientDrawable();
        hbg.setColor(Color.parseColor(GREEN));
        hbg.setCornerRadii(new float[]{0, 0, 0, 0, dp(20), dp(20), dp(20), dp(20)});
        header.setBackground(hbg);

        TextView shield = new TextView(this);
        shield.setText("🛡");
        shield.setTextSize(38);
        shield.setTextColor(Color.WHITE);
        shield.setGravity(Gravity.CENTER);
        header.addView(shield, new LinearLayout.LayoutParams(dp(56), dp(56)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(this);
        title.setText("Neon Shield");
        title.setTextSize(21);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.WHITE);
        titles.addView(title);
        TextView tagline = new TextView(this);
        tagline.setText("主动防护 · 实时拦截病毒威胁");
        tagline.setTextSize(12);
        tagline.setTextColor(Color.parseColor("#E4F7EA"));
        titles.addView(tagline, lp(4, 0));
        header.addView(titles, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        root.addView(header, lp(0, 16));

        // 状态卡片
        LinearLayout statusCard = card();
        TextView statusLabel = new TextView(this);
        statusLabel.setText("防护状态");
        statusLabel.setTextSize(12);
        statusLabel.setTextColor(Color.parseColor(GRAY));
        statusLabel.setGravity(Gravity.CENTER);
        statusCard.addView(statusLabel);
        statusView = new TextView(this);
        statusView.setTextSize(19);
        statusView.setTypeface(Typeface.DEFAULT_BOLD);
        statusView.setGravity(Gravity.CENTER);
        statusCard.addView(statusView, lp(6, 4));
        TextView statusHint = new TextView(this);
        statusHint.setText("开启守护后，将在后台持续监控风险");
        statusHint.setTextSize(11);
        statusHint.setTextColor(Color.parseColor(GRAY));
        statusHint.setGravity(Gravity.CENTER);
        statusCard.addView(statusHint);
        root.addView(statusCard, lp(0, 14));

        // 病毒库卡片
        LinearLayout dbCard = card();
        TextView dbTitle = new TextView(this);
        dbTitle.setText("病毒特征库");
        dbTitle.setTextSize(14);
        dbTitle.setTypeface(Typeface.DEFAULT_BOLD);
        dbTitle.setTextColor(Color.parseColor(INK));
        dbCard.addView(dbTitle);
        dbInfo = new TextView(this);
        dbInfo.setTextSize(11);
        dbInfo.setTextColor(Color.parseColor(GRAY));
        dbInfo.setText(VirusDb.summary());
        dbCard.addView(dbInfo, lp(4, 10));
        Button btnUpdate = outlineButton("检查病毒库更新", GREEN);
        btnUpdate.setOnClickListener(v -> new Thread(new DbFetchTask(this, this)).start());
        dbCard.addView(btnUpdate);
        root.addView(dbCard, lp(0, 16));

        root.addView(section("① 必要权限 · 授权后守护更稳定"), lp(0, 6));
        permContainer = new LinearLayout(this);
        permContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(permContainer);

        permSummary = new TextView(this);
        permSummary.setTextSize(12);
        permSummary.setTextColor(Color.parseColor(GRAY));
        permSummary.setGravity(Gravity.CENTER);
        root.addView(permSummary, lp(0, 8));

        root.addView(section("② 守护控制"), lp(0, 12));
        Button btnStart = solidButton("开启实时防护", GREEN);
        btnStart.setOnClickListener(v -> startGuard());
        root.addView(btnStart, lp(0, 8));
        Button btnStop = outlineButton("停止守护", GRAY);
        btnStop.setOnClickListener(v -> stopGuard());
        root.addView(btnStop, lp(0, 4));

        root.addView(section("③ 风险扫描 · 包名匹配病毒库"), lp(0, 16));
        Button btnVolume = outlineButton("模拟音量键三连击", GREEN);
        btnVolume.setOnClickListener(v -> {
            if (!isAccessibilityOn()) { toast("请先开启无障碍权限"); return; }
            ShieldAccessibilityService.simulateVolumeTriple();
        });
        root.addView(btnVolume, lp(0, 8));
        Button btnScan = outlineButton("扫描本机应用", RED);
        btnScan.setOnClickListener(v -> {
            if (!canDrawOverlay()) { toast("请先授权悬浮窗"); return; }
            toast("正在扫描已安装应用…");
            new Thread(new ScanTask(this, new TriggerScanCallback(this))).start();
        });
        root.addView(btnScan, lp(0, 4));

        LinearLayout note = card();
        TextView noteText = new TextView(this);
        noteText.setText("说明：触发后会扫描本机已安装应用，只有包名命中病毒库才会弹出风险窗口，窗口内容（名称/类型/危险等级/特征/建议）全部读取自 GitHub 仓库的 virus-db.json。要让某应用被识别，请把它真实的包名写入库里条目的 package 字段。音量键监听依赖无障碍服务，部分 ColorOS 机型可能拦截；此时可用「扫描本机应用」按钮验证。");
        noteText.setTextSize(11);
        noteText.setTextColor(Color.parseColor(GRAY));
        note.addView(noteText);
        root.addView(note, lp(0, 16));

        scroll.addView(root, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(12));
        bg.setStroke(1, Color.parseColor(LINE));
        c.setBackground(bg);
        c.setElevation(dp(2));
        return c;
    }

    private TextView section(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(14);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Color.parseColor(INK));
        return t;
    }

    private Button solidButton(String text, String color) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(color));
        bg.setCornerRadius(dp(10));
        b.setBackground(bg);
        return b;
    }

    private Button outlineButton(String text, String color) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(Color.parseColor(color));
        b.setAllCaps(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(10));
        bg.setStroke(1, Color.parseColor(color));
        b.setBackground(bg);
        return b;
    }

    private LinearLayout.LayoutParams lp(int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = top; p.bottomMargin = bottom;
        return p;
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private void refresh() {
        permContainer.removeAllViews();
        permContainer.addView(permRow("无障碍服务", "监听音量键触发紧急防护", isAccessibilityOn(), v -> openAccessibilitySettings()));
        permContainer.addView(permRow("悬浮窗", "在其他应用上层显示风险提示", canDrawOverlay(), v -> openOverlaySettings()));
        permContainer.addView(permRow("使用情况访问", "识别当前前台应用", isUsageAccessOn(), v -> openUsageSettings()));
        permContainer.addView(permRow("忽略电池优化", "防止后台守护被系统清理", isIgnoringBattery(), v -> requestIgnoreBattery()));

        int n = 0;
        if (isAccessibilityOn()) n++;
        if (canDrawOverlay()) n++;
        if (isUsageAccessOn()) n++;
        if (isIgnoringBattery()) n++;
        permSummary.setText("已授权 " + n + "/4 项权限");

        boolean running = ShieldForegroundService.isRunning();
        if (running) {
            statusView.setText("● 守护运行中");
            statusView.setTextColor(Color.parseColor(GREEN));
        } else {
            statusView.setText("○ 守护未开启");
            statusView.setTextColor(Color.parseColor(GRAY));
        }
    }

    private View permRow(String label, String desc, boolean ok, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(12), dp(11), dp(12), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(10));
        bg.setStroke(1, Color.parseColor(LINE));
        row.setBackground(bg);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = dp(8);
        row.setLayoutParams(p);

        TextView check = new TextView(this);
        check.setText(ok ? "✓" : "!");
        check.setTextSize(15);
        check.setTypeface(Typeface.DEFAULT_BOLD);
        check.setTextColor(Color.parseColor(ok ? GREEN : AMBER));
        check.setGravity(Gravity.CENTER);
        check.setBackground(circle(ok ? GREEN : AMBER));
        row.addView(check, new LinearLayout.LayoutParams(dp(26), dp(26)));

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(13);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Color.parseColor(INK));
        text.addView(t);
        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextSize(10);
        d.setTextColor(Color.parseColor(GRAY));
        text.addView(d, lp(2, 0));
        row.addView(text, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        if (!ok) {
            Button b = new Button(this);
            b.setText("去授权");
            b.setTextSize(11);
            b.setAllCaps(false);
            b.setTextColor(Color.parseColor(GREEN_DARK));
            GradientDrawable bbg = new GradientDrawable();
            bbg.setColor(Color.WHITE);
            bbg.setCornerRadius(dp(8));
            bbg.setStroke(1, Color.parseColor(GREEN));
            b.setBackground(bbg);
            b.setPadding(dp(8), dp(2), dp(8), dp(2));
            b.setOnClickListener(click);
            row.addView(b);
        } else {
            TextView done = new TextView(this);
            done.setText("已开启");
            done.setTextSize(11);
            done.setTextColor(Color.parseColor(GREEN));
            row.addView(done);
        }
        return row;
    }

    private GradientDrawable circle(String color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(Color.parseColor(color));
        return d;
    }

    private void startGuard() {
        if (!isAccessibilityOn() || !canDrawOverlay()) {
            toast("请先授权「无障碍服务」和「悬浮窗」");
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            return;
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean("guard_on", true).apply();
        Intent i = new Intent(this, ShieldForegroundService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        toast("守护已开启");
        new android.os.Handler().postDelayed(this::refresh, 400);
    }

    private void stopGuard() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean("guard_on", false).apply();
        stopService(new Intent(this, ShieldForegroundService.class));
        toast("守护已停止");
        new android.os.Handler().postDelayed(this::refresh, 400);
    }

    private boolean isAccessibilityOn() {
        AccessibilityManager am = (AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (am == null) return false;
        List<AccessibilityServiceInfo> list = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_GENERIC);
        for (AccessibilityServiceInfo info : list) {
            if (info.getId() != null && info.getId().contains(getPackageName())) return true;
        }
        return false;
    }
    private boolean canDrawOverlay() { return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this); }
    private boolean isUsageAccessOn() {
        try {
            android.app.AppOpsManager op = (android.app.AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
            int mode = op.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), getPackageName());
            return mode == android.app.AppOpsManager.MODE_ALLOWED;
        } catch (Exception e) { return false; }
    }
    private boolean isIgnoringBattery() {
        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
        return pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
    }

    private void openAccessibilitySettings() { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
    private void openOverlaySettings() {
        if (Build.VERSION.SDK_INT >= 23) startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
    }
    private void openUsageSettings() { startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)); }
    private void requestIgnoreBattery() {
        if (Build.VERSION.SDK_INT >= 23) {
            try { startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName()))); }
            catch (Exception e) { startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)); }
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel("shield", getString(R.string.channel_name), NotificationManager.IMPORTANCE_LOW);
            ch.setDescription(getString(R.string.channel_desc));
            ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        }
    }

    @Override
    public void onDone(boolean success, String message, int remoteVersion) {
        if (dbInfo != null) dbInfo.setText(VirusDb.summary());
        toast(message);
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
