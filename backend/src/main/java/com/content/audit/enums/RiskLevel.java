package com.content.audit.enums;

public enum RiskLevel {
    LOW("低风险"),
    MEDIUM("中风险"),
    HIGH("高风险");

    private String desc;

    RiskLevel(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
