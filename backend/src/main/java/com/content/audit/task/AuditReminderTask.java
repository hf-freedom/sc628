package com.content.audit.task;

import com.content.audit.entity.Content;
import com.content.audit.service.ContentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuditReminderTask {
    private static final Logger logger = LoggerFactory.getLogger(AuditReminderTask.class);

    @Autowired
    private ContentService contentService;

    @Scheduled(fixedRate = 60000)
    public void checkLongPendingContents() {
        List<Content> longPending = contentService.getLongPendingContents(1);
        if (!longPending.isEmpty()) {
            logger.warn("发现 {} 条内容等待审核超过1小时，请及时处理！", longPending.size());
            for (Content content : longPending) {
                logger.warn("内容ID: {}, 标题: {}, 提交时间: {}",
                        content.getId(), content.getTitle(), content.getSubmitTime());
            }
        }
    }
}
