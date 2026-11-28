package com.youlong.shield;

import android.view.View;

/** 删除进度定时器 + 完成按钮（独立顶层类） */
public class DeleteTicker implements Runnable, View.OnClickListener {
    private final DeleteView view;
    public DeleteTicker(DeleteView v) { this.view = v; }
    public void run() { view.advance(); }
    public void onClick(View v) {
        view.stop();
        view.openAppDetails();
        ((android.app.Activity) v.getContext()).finish();
    }
}
