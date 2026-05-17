package com.content.audit.entity;

import lombok.Data;

import java.util.Map;

@Data
public class AuditStatistics {
    private Long totalSubmitted;
    private Long totalApproved;
    private Long totalRejected;
    private Double approvalRate;
    private Map<String, Long> rejectReasons;
    private Double avgReportHandleTimeHours;
    private Double minReportHandleTimeHours;
    private Double maxReportHandleTimeHours;
    private Long totalReports;
    private Long pendingReports;
    private Long reviewedReports;
    private Long pendingAuditCount;
}
