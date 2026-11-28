package com.youlong.shield;

import java.util.List;

/** 应用扫描结果回调 */
public interface ScanCallback {
    void onScanDone(List<VirusEntry> hits, int scanned);
}
