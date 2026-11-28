package com.youlong.shield;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 删除进度视图（独立顶层类，避免 d8 对嵌套类的兼容问题） */
public class DeleteView extends LinearLayout {

    private static final String GREEN = "#00A94F";
    private static final String INK = "#263238";
    private static final String GRAY = "#7A878C";
    private static final String TRACK = "#E3E8EA";

    private final TextView pct, title, desc, icon;
    private final TextView[] steps = new TextView[4];
    private final String[] labels = {"终止病毒进程", "冻结自启动项", "清除安装包与数据", "完成清理"};
    private final View fill;
    private final Button done;
    private int progress = 0;
    private final Handler h = new Handler();
    private final DeleteTicker ticker;
    private final String pkg;

    public DeleteView(Context ctx, String packageName) {
        super(ctx);
        this.pkg = packageName == null ? "" : packageName;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setPadding(dp(24), dp(56), dp(24), dp(40));

        icon = new TextView(ctx);
        icon.setText("🛡"); icon.setTextSize(52); icon.setGravity(Gravity.CENTER);
        icon.setTextColor(Color.parseColor(GREEN));
        addView(icon, lp(0, 16));

        title = new TextView(ctx);
        title.setText("正在清除威胁…"); title.setTextSize(21);
        title.setTypeface(Typeface.DEFAULT_BOLD); title.setTextColor(Color.parseColor(INK));
        title.setGravity(Gravity.CENTER);
        addView(title);

        desc = new TextView(ctx);
        desc.setText("强制终止进程并清除安装包"); desc.setTextSize(13);
        desc.setTextColor(Color.parseColor(GRAY)); desc.setGravity(Gravity.CENTER);
        addView(desc, lp(6, 20));

        LinearLayout bar = new LinearLayout(ctx);
        bar.setBackgroundColor(Color.parseColor(TRACK));
        bar.setLayoutParams(new LinearLayout.LayoutParams(dp(300), dp(8)));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(TRACK)); bg.setCornerRadius(dp(4));
        bar.setBackground(bg);
        addView(bar, lp(0, 6));
        fill = new View(ctx);
        fill.setBackgroundColor(Color.parseColor(GREEN));
        fill.setLayoutParams(new LinearLayout.LayoutParams(0, dp(8)));
        bar.addView(fill);

        pct = new TextView(ctx);
        pct.setText("0%"); pct.setTextSize(13); pct.setTextColor(Color.parseColor(GREEN));
        pct.setGravity(Gravity.CENTER);
        addView(pct, lp(8, 22));

        for (int i = 0; i < 4; i++) {
            steps[i] = new TextView(ctx);
            steps[i].setText("○ " + labels[i]);
            steps[i].setTextSize(13);
            steps[i].setTextColor(Color.parseColor(GRAY));
            steps[i].setPadding(dp(8), dp(6), dp(8), dp(6));
            addView(steps[i], lp(0, 4));
        }

        done = new Button(ctx);
        done.setText("前往应用详情手动卸载"); done.setTextSize(14); done.setAllCaps(false);
        done.setTextColor(Color.WHITE);
        GradientDrawable dbg = new GradientDrawable();
        dbg.setColor(Color.parseColor(GREEN)); dbg.setCornerRadius(dp(10));
        done.setBackground(dbg);
        done.setVisibility(GONE);
        addView(done, lp(24, 0));

        ticker = new DeleteTicker(this);
        done.setOnClickListener(ticker);
        h.postDelayed(ticker, 300);
    }

    void advance() {
        progress += 7 + (int) (Math.random() * 8);
        if (progress > 100) progress = 100;
        fill.setLayoutParams(new LinearLayout.LayoutParams((int) (dp(300) * progress / 100f), dp(8)));
        pct.setText(progress + "%");
        int step = Math.min(4, (progress + 24) / 25);
        for (int i = 0; i < 4; i++) {
            if (i < step) {
                steps[i].setText("✓ " + labels[i]);
                steps[i].setTextColor(Color.parseColor(GREEN));
            }
        }
        if (progress < 100) h.postDelayed(ticker, 260);
        else {
            title.setText("清理流程已完成");
            desc.setText("打开系统应用详情后，请点「卸载」彻底移除该应用");
            icon.setText("✓");
            done.setVisibility(VISIBLE);
        }
    }

    void stop() { h.removeCallbacks(ticker); }

    /** 跳到系统应用详情页，让用户在系统里手动卸载 */
    void openAppDetails() {
        if (pkg == null || pkg.length() == 0) {
            Toast.makeText(getContext(), "病毒库未提供包名，无法跳转", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent i = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(android.net.Uri.parse("package:" + pkg));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
        } catch (Exception e) {
            Toast.makeText(getContext(), "该应用未安装或无法打开详情页：" + pkg, Toast.LENGTH_LONG).show();
        }
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    private LayoutParams lp(int t, int b) {
        LayoutParams p = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        p.topMargin = t; p.bottomMargin = b; return p;
    }
}
