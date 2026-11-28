package com.youlong.shield;

/** 病毒库条目（云端 JSON 与本地缓存共用） */
public class VirusEntry {
    public final String id;
    public final String packageName;
    public final String name;
    public final String category;
    public final String risk;
    public final int score;
    public final String desc;
    public final String advice;
    public final String addedAt;

    public VirusEntry(String id, String packageName, String name, String category,
                      String risk, int score, String desc, String advice, String addedAt) {
        this.id = id;
        this.packageName = packageName;
        this.name = name;
        this.category = category;
        this.risk = risk;
        this.score = score;
        this.desc = desc;
        this.advice = advice;
        this.addedAt = addedAt;
    }
}
