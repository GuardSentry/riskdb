package com.youlong.shield;

import android.content.Context;
import android.widget.Toast;

import java.util.List;

/** 触发扫描的回调：命中才弹窗，未命中给提示（独立顶层类） */
public class TriggerScanCallback implements ScanCallback {
    private final Context ctx;

    public TriggerScanCallback(Context c) { this.ctx = c; }

    public void onScanDone(List<VirusEntry> hits, int scanned) {
        if (hits != null && !hits.isEmpty()) {
            OverlayHelper.showVirusDialog(ctx, hits.get(0));
        } else {
            Toast.makeText(ctx, "已扫描 " + scanned + " 个应用，未发现与病毒库匹配的风险", Toast.LENGTH_LONG).show();
        }
    }
}
