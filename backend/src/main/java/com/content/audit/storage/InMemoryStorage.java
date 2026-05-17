package com.content.audit.storage;

import com.content.audit.entity.Content;
import com.content.audit.entity.Report;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryStorage {
    private final Map<String, Content> contentMap = new ConcurrentHashMap<>();
    private final Map<String, Report> reportMap = new ConcurrentHashMap<>();

    public void saveContent(Content content) {
        contentMap.put(content.getId(), content);
    }

    public Content getContent(String id) {
        return contentMap.get(id);
    }

    public List<Content> getAllContents() {
        return contentMap.values().stream().collect(Collectors.toList());
    }

    public void saveReport(Report report) {
        reportMap.put(report.getId(), report);
    }

    public Report getReport(String id) {
        return reportMap.get(id);
    }

    public List<Report> getAllReports() {
        return reportMap.values().stream().collect(Collectors.toList());
    }

    public List<Report> getPendingReports() {
        return reportMap.values().stream()
                .filter(r -> !r.getReviewed())
                .collect(Collectors.toList());
    }
}
