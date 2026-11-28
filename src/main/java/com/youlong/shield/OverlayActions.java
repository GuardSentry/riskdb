package com.youlong.shield;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

/** 悬浮窗按钮点击处理（独立顶层类） */
public class OverlayActions implements View.OnClickListener {
    private final Context ctx;
    private final TextView countdown;
    private final String pkg;

    public OverlayActions(Context c, TextView cd, String packageName) {
        this.ctx = c;
        this.countdown = cd;
        this.pkg = packageName;
    }
    public void onClick(View v) {
        if (v.getId() == 0x7f010001) {
            OverlayHelper.close();
            OverlayHelper.openDelete(ctx, pkg);
        } else OverlayHelper.close();
    }
}
