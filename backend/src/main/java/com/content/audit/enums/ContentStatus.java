package com.content.audit.enums;

public enum ContentStatus {
    DRAFT("草稿"),
    PENDING_REVIEW("待审核"),
    REVIEWING("审核中"),
    APPROVED("审核通过"),
    REJECTED("审核驳回"),
    PENDING_PUBLISH("待发布"),
    PUBLISHED("已发布"),
    TAKEN_DOWN("已下架");

    private String desc;

    ContentStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
