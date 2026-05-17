package com.content.audit.service;

import com.content.audit.entity.AuditStatistics;
import com.content.audit.entity.Content;
import com.content.audit.entity.Report;
import com.content.audit.enums.ContentStatus;
import com.content.audit.enums.ContentType;
import com.content.audit.enums.RiskLevel;
import com.content.audit.storage.InMemoryStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ContentService {
    @Autowired
    private InMemoryStorage storage;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Autowired
    private RiskAssessmentService riskAssessmentService;

    public Content submitContent(Content content) {
        content.setId(UUID.randomUUID().toString());
        content.setSubmitTime(LocalDateTime.now());
        content.setStatus(ContentStatus.PENDING_REVIEW);

        List<String> hitWords = sensitiveWordService.detectSensitiveWords(content.getContent());
        content.setHitSensitiveWords(hitWords);

        RiskLevel riskLevel = riskAssessmentService.calculateRiskLevel(hitWords);
        content.setRiskLevel(riskLevel);

        if (riskLevel == RiskLevel.LOW) {
            content.setStatus(ContentStatus.PENDING_PUBLISH);
            content.setAuditTime(LocalDateTime.now());
        }

        storage.saveContent(content);
        return content;
    }

    public List<Content> getContentByType(ContentType type) {
        return storage.getAllContents().stream()
                .filter(c -> c.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Content> getPendingAuditContents() {
        return storage.getAllContents().stream()
                .filter(c -> c.getStatus() == ContentStatus.PENDING_REVIEW)
                .collect(Collectors.toList());
    }

    public Content approveContent(String contentId, String auditor) {
        Content content = storage.getContent(contentId);
        if (content == null) {
            return null;
        }
        content.setStatus(ContentStatus.APPROVED);
        content.setAuditTime(LocalDateTime.now());
        storage.saveContent(content);
        return content;
    }

    public Content rejectContent(String contentId, String reason, String auditor) {
        Content content = storage.getContent(contentId);
        if (content == null) {
            return null;
        }
        content.setStatus(ContentStatus.REJECTED);
        content.setRejectReason(reason);
        content.setAuditTime(LocalDateTime.now());
        storage.saveContent(content);
        return content;
    }

    public Content resubmitContent(String contentId, String updatedContent) {
        Content content = storage.getContent(contentId);
        if (content == null || content.getStatus() != ContentStatus.REJECTED) {
            return null;
        }
        content.setContent(updatedContent);
        content.setSubmitTime(LocalDateTime.now());
        content.setStatus(ContentStatus.PENDING_REVIEW);
        content.setRejectReason(null);

        List<String> hitWords = sensitiveWordService.detectSensitiveWords(updatedContent);
        content.setHitSensitiveWords(hitWords);

        RiskLevel riskLevel = riskAssessmentService.calculateRiskLevel(hitWords);
        content.setRiskLevel(riskLevel);

        if (riskLevel == RiskLevel.LOW) {
            content.setStatus(ContentStatus.PENDING_PUBLISH);
            content.setAuditTime(LocalDateTime.now());
        }

        storage.saveContent(content);
        return content;
    }

    public Content publishContent(String contentId, String channel) {
        Content content = storage.getContent(contentId);
        if (content == null) {
            return null;
        }
        if (content.getRiskLevel() == RiskLevel.HIGH && content.getStatus() == ContentStatus.PENDING_REVIEW) {
            return null;
        }
        content.setStatus(ContentStatus.PUBLISHED);
        content.setPublishChannel(channel);
        content.setPublishTime(LocalDateTime.now());
        storage.saveContent(content);
        return content;
    }

    public Report reportContent(String contentId, String reason, String reporter) {
        Content content = storage.getContent(contentId);
        if (content == null) {
            return null;
        }
        if (content.getStatus() != ContentStatus.PUBLISHED) {
            return null;
        }
        content.setStatus(ContentStatus.TAKEN_DOWN);
        content.setTakenDownTime(LocalDateTime.now());
        content.setReportCount(content.getReportCount() + 1);
        storage.saveContent(content);

        Report report = new Report();
        report.setId(UUID.randomUUID().toString());
        report.setContentId(contentId);
        report.setReason(reason);
        report.setReporter(reporter);
        report.setReportTime(LocalDateTime.now());
        storage.saveReport(report);
        return report;
    }

    public Content reviewReport(String reportId, boolean approved, String result) {
        Report report = storage.getReport(reportId);
        if (report == null) {
            return null;
        }
        report.setReviewed(true);
        report.setReviewResult(result);
        report.setReviewTime(LocalDateTime.now());
        storage.saveReport(report);

        Content content = storage.getContent(report.getContentId());
        if (content != null && approved) {
            content.setStatus(ContentStatus.PUBLISHED);
            storage.saveContent(content);
        }
        return content;
    }

    public List<Content> getLongPendingContents(int hours) {
        LocalDateTime threshold = LocalDateTime.now().minusHours(hours);
        return storage.getAllContents().stream()
                .filter(c -> c.getStatus() == ContentStatus.PENDING_REVIEW)
                .filter(c -> c.getSubmitTime().isBefore(threshold))
                .collect(Collectors.toList());
    }

    public AuditStatistics getStatistics() {
        List<Content> allContents = storage.getAllContents();
        List<Report> allReports = storage.getAllReports();

        AuditStatistics stats = new AuditStatistics();
        stats.setTotalSubmitted((long) allContents.size());

        long approvedCount = allContents.stream()
                .filter(c -> c.getStatus() == ContentStatus.APPROVED ||
                        c.getStatus() == ContentStatus.PENDING_PUBLISH ||
                        c.getStatus() == ContentStatus.PUBLISHED)
                .count();
        stats.setTotalApproved(approvedCount);

        long rejectedCount = allContents.stream()
                .filter(c -> c.getStatus() == ContentStatus.REJECTED)
                .count();
        stats.setTotalRejected(rejectedCount);

        long totalAudited = approvedCount + rejectedCount;
        stats.setApprovalRate(totalAudited > 0 ? (double) approvedCount / totalAudited * 100 : 0.0);

        Map<String, Long> rejectReasons = new HashMap<>();
        allContents.stream()
                .filter(c -> c.getRejectReason() != null)
                .forEach(c -> rejectReasons.merge(c.getRejectReason(), 1L, Long::sum));
        stats.setRejectReasons(rejectReasons);

        stats.setTotalReports((long) allReports.size());
        stats.setPendingReports(allReports.stream().filter(r -> !r.getReviewed()).count());
        stats.setReviewedReports(allReports.stream().filter(r -> r.getReviewed()).count());

        List<Long> handleTimes = allReports.stream()
                .filter(r -> r.getReviewed())
                .map(r -> Duration.between(r.getReportTime(), r.getReviewTime()).toMinutes())
                .collect(Collectors.toList());

        if (!handleTimes.isEmpty()) {
            double avgMinutes = handleTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
            stats.setAvgReportHandleTimeHours(Math.round(avgMinutes / 60.0 * 100.0) / 100.0);

            long minMinutes = handleTimes.stream().mapToLong(Long::longValue).min().orElse(0);
            stats.setMinReportHandleTimeHours(Math.round(minMinutes / 60.0 * 100.0) / 100.0);

            long maxMinutes = handleTimes.stream().mapToLong(Long::longValue).max().orElse(0);
            stats.setMaxReportHandleTimeHours(Math.round(maxMinutes / 60.0 * 100.0) / 100.0);
        } else {
            stats.setAvgReportHandleTimeHours(0.0);
            stats.setMinReportHandleTimeHours(0.0);
            stats.setMaxReportHandleTimeHours(0.0);
        }

        long pendingCount = allContents.stream()
                .filter(c -> c.getStatus() == ContentStatus.PENDING_REVIEW)
                .count();
        stats.setPendingAuditCount(pendingCount);

        return stats;
    }

    public Content getContentById(String id) {
        return storage.getContent(id);
    }

    public List<Content> getAllContents() {
        return storage.getAllContents();
    }

    public List<Report> getAllReports() {
        return storage.getAllReports();
    }
}
