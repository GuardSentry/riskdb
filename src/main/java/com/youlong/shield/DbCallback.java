package com.youlong.shield;

/** 病毒库拉取结果回调 */
public interface DbCallback {
    void onDone(boolean success, String message, int remoteVersion);
}
