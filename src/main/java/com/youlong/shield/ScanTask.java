package com.youlong.shield;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;

import java.util.ArrayList;
import java.util.List;

/** 扫描已安装应用，包名命中病毒库即收集（独立顶层类） */
public class ScanTask implements Runnable {
    private final Context ctx;
    private final ScanCallback cb;

    public ScanTask(Context c, ScanCallback callback) {
        this.ctx = c;
        this.cb = callback;
    }

    public void run() {
        List<VirusEntry> hits = new ArrayList<>();
        int scanned = 0;
        try {
            List<PackageInfo> installed = ctx.getPackageManager().getInstalledPackages(0);
            scanned = installed.size();
            for (PackageInfo pi : installed) {
                VirusEntry e = VirusDb.find(pi.packageName);
                if (e != null) hits.add(e);
            }
        } catch (Exception ignored) { }

        // 取风险分最高的作为首要威胁
        VirusEntry top = null;
        for (VirusEntry e : hits) {
            if (top == null || e.score > top.score) top = e;
        }
        final VirusEntry result = top;
        final int total = scanned;
        final int hitCount = hits.size();
        new android.os.Handler(android.os.Looper.getMainLooper()).post(
                new ScanResult(cb, result, total, hitCount));
    }
}
