package com.content.audit.entity;

import com.content.audit.enums.ContentStatus;
import com.content.audit.enums.ContentType;
import com.content.audit.enums.RiskLevel;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Content {
    private String id;
    private String title;
    private String content;
    private String author;
    private ContentType type;
    private ContentStatus status;
    private RiskLevel riskLevel;
    private List<String> hitSensitiveWords = new ArrayList<>();
    private String rejectReason;
    private String publishChannel;
    private LocalDateTime submitTime;
    private LocalDateTime auditTime;
    private LocalDateTime publishTime;
    private LocalDateTime takenDownTime;
    private Integer reportCount = 0;
}
