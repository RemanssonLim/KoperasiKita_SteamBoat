package com.example.demokoperasikita.model;

public class AuditLog {
    private String id;
    private long timestamp;
    private String action;
    private String detail;
    private String actor;

    public AuditLog() {}

    public AuditLog(String id, long timestamp, String action, String detail, String actor) {
        this.id = id;
        this.timestamp = timestamp;
        this.action = action;
        this.detail = detail;
        this.actor = actor;
    }

    public String getId() { return id; }
    public long getTimestamp() { return timestamp; }
    public String getAction() { return action; }
    public String getDetail() { return detail; }
    public String getActor() { return actor; }
}
