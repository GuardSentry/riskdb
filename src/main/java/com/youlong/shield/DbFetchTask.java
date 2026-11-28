package com.youlong.shield;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** 后台拉取病毒库（独立顶层类，避免 d8 匿名类兼容问题） */
public class DbFetchTask implements Runnable {
    private final Context ctx;
    private final DbCallback cb;

    public DbFetchTask(Context c, DbCallback callback) {
        this.ctx = c;
        this.cb = callback;
    }

    public void run() {
        String json = null;
        String source = "云端";
        String[] urls = {VirusDb.URL_PRIMARY, VirusDb.URL_MIRROR};
        for (int i = 0; i < urls.length && json == null; i++) {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(urls[i]).openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "NeonShield/1.0");
                if (conn.getResponseCode() == 200) {
                    BufferedReader r = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line).append('\n');
                    r.close();
                    json = sb.toString();
                    source = i == 0 ? "GitHub" : "镜像";
                }
                conn.disconnect();
            } catch (Exception ignored) { }
        }

        boolean success = false;
        String message;
        int remoteVersion = 0;
        if (json != null) {
            try {
                org.json.JSONObject obj = new org.json.JSONObject(json);
                remoteVersion = obj.optInt("version", 0);
                VirusDb.apply(json, source);
                VirusDb.saveCache(ctx, json);
                success = true;
                message = "病毒库已更新 · " + VirusDb.summary();
            } catch (Exception e) {
                message = "病毒库解析失败：" + e.getMessage();
            }
        } else {
            message = "联网拉取失败，使用本地数据 · " + VirusDb.summary();
        }

        new Handler(Looper.getMainLooper()).post(new DbResult(cb, success, message, remoteVersion));
    }
}
