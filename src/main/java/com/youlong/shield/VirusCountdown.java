package com.youlong.shield;

import android.content.Context;
import android.os.CountDownTimer;
import android.widget.TextView;

/** 病毒窗口倒计时（独立顶层类） */
public class VirusCountdown extends CountDownTimer {
    private final TextView cd;
    private final Context ctx;
    private final String threatName;
    private final String pkg;

    public VirusCountdown(TextView view, Context c, String name, String packageName) {
        super(5000, 1000);
        this.cd = view;
        this.ctx = c;
        this.threatName = name;
        this.pkg = packageName;
    }
    public void onTick(long ms) { cd.setText("「" + threatName + "」· " + (ms / 1000) + " 秒后自动清除"); }
    public void onFinish() { OverlayHelper.close(); OverlayHelper.openDelete(ctx, pkg); }
}
