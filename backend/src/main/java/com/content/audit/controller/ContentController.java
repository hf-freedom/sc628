package com.content.audit.controller;

import com.content.audit.common.Result;
import com.content.audit.entity.AuditStatistics;
import com.content.audit.entity.Content;
import com.content.audit.entity.Report;
import com.content.audit.enums.ContentType;
import com.content.audit.service.ContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/content")
public class ContentController {
    @Autowired
    private ContentService contentService;

    @PostMapping("/submit")
    public Result<Content> submitContent(@RequestBody Content content) {
        Content saved = contentService.submitContent(content);
        return Result.success(saved);
    }

    @GetMapping("/list")
    public Result<List<Content>> getAllContents() {
        return Result.success(contentService.getAllContents());
    }

    @GetMapping("/type/{type}")
    public Result<List<Content>> getContentByType(@PathVariable ContentType type) {
        return Result.success(contentService.getContentByType(type));
    }

    @GetMapping("/pending")
    public Result<List<Content>> getPendingAuditContents() {
        return Result.success(contentService.getPendingAuditContents());
    }

    @GetMapping("/{id}")
    public Result<Content> getContentById(@PathVariable String id) {
        Content content = contentService.getContentById(id);
        if (content == null) {
            return Result.error("内容不存在");
        }
        return Result.success(content);
    }

    @PostMapping("/approve/{id}")
    public Result<Content> approveContent(@PathVariable String id, @RequestBody Map<String, String> body) {
        String auditor = body.getOrDefault("auditor", "system");
        Content content = contentService.approveContent(id, auditor);
        if (content == null) {
            return Result.error("审核失败");
        }
        return Result.success(content);
    }

    @PostMapping("/reject/{id}")
    public Result<Content> rejectContent(@PathVariable String id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        String auditor = body.getOrDefault("auditor", "system");
        Content content = contentService.rejectContent(id, reason, auditor);
        if (content == null) {
            return Result.error("驳回失败");
        }
        return Result.success(content);
    }

    @PostMapping("/resubmit/{id}")
    public Result<Content> resubmitContent(@PathVariable String id, @RequestBody Map<String, String> body) {
        String content = body.get("content");
        Content updated = contentService.resubmitContent(id, content);
        if (updated == null) {
            return Result.error("重新提交失败");
        }
        return Result.success(updated);
    }

    @PostMapping("/publish/{id}")
    public Result<Content> publishContent(@PathVariable String id, @RequestBody Map<String, String> body) {
        String channel = body.getOrDefault("channel", "默认渠道");
        Content content = contentService.publishContent(id, channel);
        if (content == null) {
            return Result.error("高风险内容无法发布，请先人工审核");
        }
        return Result.success(content);
    }

    @PostMapping("/report/{id}")
    public Result<Report> reportContent(@PathVariable String id, @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        String reporter = body.getOrDefault("reporter", "anonymous");
        Report report = contentService.reportContent(id, reason, reporter);
        if (report == null) {
            return Result.error("举报失败");
        }
        return Result.success(report);
    }

    @GetMapping("/reports")
    public Result<List<Report>> getAllReports() {
        return Result.success(contentService.getAllReports());
    }

    @PostMapping("/review-report/{reportId}")
    public Result<Content> reviewReport(@PathVariable String reportId, @RequestBody Map<String, Object> body) {
        boolean approved = (Boolean) body.getOrDefault("approved", false);
        String result = (String) body.getOrDefault("result", "");
        Content content = contentService.reviewReport(reportId, approved, result);
        if (content == null) {
            return Result.error("复审失败");
        }
        return Result.success(content);
    }

    @GetMapping("/statistics")
    public Result<AuditStatistics> getStatistics() {
        return Result.success(contentService.getStatistics());
    }
}
