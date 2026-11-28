package com.youlong.shield;

import java.util.ArrayList;
import java.util.List;

/** 扫描结果切回主线程（独立顶层类） */
public class ScanResult implements Runnable {
    private final ScanCallback cb;
    private final VirusEntry top;
    private final int scanned;
    private final int hitCount;

    public ScanResult(ScanCallback cb, VirusEntry top, int scanned, int hitCount) {
        this.cb = cb;
        this.top = top;
        this.scanned = scanned;
        this.hitCount = hitCount;
    }

    public void run() {
        List<VirusEntry> hits = new ArrayList<>();
        if (top != null) hits.add(top);
        if (cb != null) cb.onScanDone(hits, scanned);
    }
}
