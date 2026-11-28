package com.youlong.shield;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** 病毒库：云端拉取 + 本地缓存 + 内置兜底 + 包名比对 */
public final class VirusDb {

    public static final String URL_PRIMARY = "https://raw.githubusercontent.com/GuardSentry/riskdb/main/virus-db.json";
    public static final String URL_MIRROR = "https://cdn.jsdelivr.net/gh/GuardSentry/riskdb@main/virus-db.json";

    private static final String CACHE_FILE = "virus-db.json";
    private static List<VirusEntry> entries = new ArrayList<>();
    private static int version = 0;
    private static String updatedAt = "";
    private static String source = "内置";

    static { loadBuiltin(); }

    /** 解析 JSON 并替换内存库 */
    static synchronized void apply(String json, String from) throws Exception {
        JSONObject root = new JSONObject(json);
        int v = root.optInt("version", 0);
        String t = root.optString("updated_at", "");
        JSONArray arr = root.optJSONArray("entries");
        if (arr == null) throw new Exception("缺少 entries 字段");
        List<VirusEntry> list = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            list.add(new VirusEntry(
                    o.optString("id", ""),
                    o.optString("package", ""),
                    o.optString("name", ""),
                    o.optString("category", ""),
                    o.optString("risk", ""),
                    o.optInt("score", 0),
                    o.optString("desc", ""),
                    o.optString("advice", ""),
                    o.optString("added_at", "")));
        }
        entries = list;
        version = v;
        updatedAt = t;
        source = from;
    }

    /** 启动时先加载本地缓存，没有则用内置 */
    public static synchronized void loadCache(Context ctx) {
        try {
            File f = new File(ctx.getCacheDir(), CACHE_FILE);
            if (f.exists()) {
                StringBuilder sb = new StringBuilder();
                BufferedReader r = new BufferedReader(new FileReader(f));
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
                r.close();
                apply(sb.toString(), "本地缓存");
                return;
            }
        } catch (Exception ignored) { }
        loadBuiltin();
    }

    /** 拉取成功后写入本地缓存 */
    static synchronized void saveCache(Context ctx, String json) {
        try {
            File f = new File(ctx.getCacheDir(), CACHE_FILE);
            FileWriter w = new FileWriter(f);
            w.write(json);
            w.close();
        } catch (Exception ignored) { }
    }

    static synchronized void loadBuiltin() {
        // 不预置任何假条目：无网络且无缓存时库为空，扫描不会误报。
        entries = new ArrayList<>();
        version = 0;
        updatedAt = "未加载";
        source = "空库（待联网）";
    }

    public static synchronized List<VirusEntry> all() { return new ArrayList<>(entries); }
    public static synchronized int version() { return version; }
    public static synchronized String updatedAt() { return updatedAt; }
    public static synchronized String source() { return source; }
    public static synchronized int count() { return entries.size(); }

    /** 演示弹窗随机取一条库内记录 */
    public static synchronized VirusEntry pick() {
        if (entries.isEmpty()) return null;
        return entries.get(new Random().nextInt(entries.size()));
    }

    /** 按包名精确匹配 */
    public static synchronized VirusEntry find(String packageName) {
        for (VirusEntry e : entries) {
            if (e.packageName.equalsIgnoreCase(packageName)) return e;
        }
        return null;
    }

    public static synchronized String summary() {
        return "v" + version + " · " + updatedAt + " · " + entries.size() + " 条 · " + source;
    }
}
