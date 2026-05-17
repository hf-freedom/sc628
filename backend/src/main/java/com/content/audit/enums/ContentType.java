package com.content.audit.enums;

public enum ContentType {
    ARTICLE("文章"),
    COMMENT("评论"),
    VIDEO("视频"),
    IMAGE("图片");

    private String desc;

    ContentType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
