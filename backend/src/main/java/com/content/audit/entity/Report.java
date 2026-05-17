package com.content.audit.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Report {
    private String id;
    private String contentId;
    private String reason;
    private String reporter;
    private LocalDateTime reportTime;
    private String reviewResult;
    private LocalDateTime reviewTime;
    private Boolean reviewed = false;
}
