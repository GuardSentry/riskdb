package com.youlong.shield;

/** 把拉取结果切回主线程（独立顶层类） */
public class DbResult implements Runnable {
    private final DbCallback cb;
    private final boolean success;
    private final String message;
    private final int remoteVersion;

    public DbResult(DbCallback cb, boolean success, String message, int remoteVersion) {
        this.cb = cb;
        this.success = success;
        this.message = message;
        this.remoteVersion = remoteVersion;
    }

    public void run() {
        if (cb != null) cb.onDone(success, message, remoteVersion);
    }
}
