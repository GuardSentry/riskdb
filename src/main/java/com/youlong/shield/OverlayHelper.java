package com.youlong.shield;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.CountDownTimer;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 悬浮窗：在任何应用之上绘制「发现病毒」窗口，并跳转到删除页面 */
public class OverlayHelper {

    private static final String GREEN = "#00A94F";
    private static final String RED = "#D93025";
    private static final String INK = "#263238";
    private static final String GRAY = "#7A878C";
    private static final String LINE = "#E3E8EA";

    private static WindowManager wm;
    private static View dialogView;
    private static CountDownTimer timer;
    private static boolean showing = false;

    public static void showVirusDialog(final Context ctx, final VirusEntry threat) {
        if (showing || !SettingsCompat.canDraw(ctx)) return;
        if (threat == null) return;
        showing = true;
        wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        if (Build.VERSION.SDK_INT >= 26) lp.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        else lp.type = WindowManager.LayoutParams.TYPE_PHONE;
        lp.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        lp.format = android.graphics.PixelFormat.TRANSLUCENT;
        lp.gravity = Gravity.CENTER;
        lp.width = Math.min(ctx.getResources().getDisplayMetrics().widthPixels - dp(ctx, 40), dp(ctx, 380));
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;

        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(ctx, 18), dp(ctx, 18), dp(ctx, 18), dp(ctx, 18));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(dp(ctx, 16));
        bg.setStroke(1, Color.parseColor(LINE));
        box.setBackground(bg);

        TextView icon = new TextView(ctx);
        icon.setText("⚠");
        icon.setTextSize(34);
        icon.setTextColor(Color.parseColor(RED));
        icon.setGravity(Gravity.CENTER);
        box.addView(icon);

        TextView title = new TextView(ctx);
        title.setText("检测到：" + threat.name);
        title.setTextSize(19);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(Color.parseColor(INK));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(ctx, 6), 0, dp(ctx, 10));
        box.addView(title);

        TextView info = new TextView(ctx);
        info.setText("名称：" + threat.name
                + "\n包名：" + threat.packageName
                + "\n类型：" + threat.category
                + "\n危险等级：" + threat.risk + " · " + threat.score + "%"
                + "\n特征：" + threat.desc
                + "\n建议：" + threat.advice);
        info.setTextSize(13);
        info.setTextColor(Color.parseColor(INK));
        info.setGravity(Gravity.START);
        info.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        GradientDrawable ibg = new GradientDrawable();
        ibg.setColor(Color.parseColor("#F4F6F7"));
        ibg.setCornerRadius(dp(ctx, 10));
        info.setBackground(ibg);
        box.addView(info, lpx(ctx, 0, 12));

        final TextView cd = new TextView(ctx);
        cd.setTextSize(12);
        cd.setTextColor(Color.parseColor(RED));
        cd.setGravity(Gravity.CENTER);
        box.addView(cd, lpx(ctx, 0, 8));

        LinearLayout btns = new LinearLayout(ctx);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        Button del = new Button(ctx);
        del.setId(0x7f010001);
        del.setText("立即删除");
        del.setTextSize(14);
        del.setTypeface(Typeface.DEFAULT_BOLD);
        del.setTextColor(Color.WHITE);
        GradientDrawable dbg = new GradientDrawable();
        dbg.setColor(Color.parseColor(GREEN));
        dbg.setCornerRadius(dp(ctx, 8));
        del.setBackground(dbg);
        del.setAllCaps(false);
        Button cancel = new Button(ctx);
        cancel.setId(0x7f010002);
        cancel.setText("暂不处理");
        cancel.setTextSize(14);
        cancel.setAllCaps(false);
        cancel.setTextColor(Color.parseColor(GRAY));
        GradientDrawable cbg = new GradientDrawable();
        cbg.setColor(Color.WHITE);
        cbg.setCornerRadius(dp(ctx, 8));
        cbg.setStroke(1, Color.parseColor(LINE));
        cancel.setBackground(cbg);
        OverlayActions actions = new OverlayActions(ctx, cd, threat.packageName);
        del.setOnClickListener(actions);
        cancel.setOnClickListener(actions);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        btns.addView(del, bp);
        btns.addView(cancel, bp);
        box.addView(btns);

        TextView tip = new TextView(ctx);
        tip.setText("由悬浮窗权限绘制 · 可覆盖任意应用");
        tip.setTextSize(10);
        tip.setTextColor(Color.parseColor(GRAY));
        tip.setGravity(Gravity.CENTER);
        box.addView(tip, lpx(ctx, 10, 0));

        dialogView = box;
        try { wm.addView(dialogView, lp); } catch (Exception e) { showing = false; return; }

        timer = new VirusCountdown(cd, ctx, threat.name, threat.packageName);
        timer.start();
    }

    static void openDelete(Context ctx, String pkg) {
        Intent i = new Intent(ctx, DeleteActivity.class);
        i.putExtra("pkg", pkg == null ? "" : pkg);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        ctx.startActivity(i);
    }

    public static void close() {
        if (timer != null) { timer.cancel(); timer = null; }
        if (wm != null && dialogView != null) {
            try { wm.removeView(dialogView); } catch (Exception ignored) { }
        }
        dialogView = null; showing = false;
    }

    static int dp(Context c, int v) { return (int) (v * c.getResources().getDisplayMetrics().density); }
    static LinearLayout.LayoutParams lpx(Context c, int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(c, top); p.bottomMargin = dp(c, bottom); return p;
    }
}
