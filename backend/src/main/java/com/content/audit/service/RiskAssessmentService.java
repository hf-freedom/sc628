package com.content.audit.service;

import com.content.audit.enums.RiskLevel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiskAssessmentService {
    public RiskLevel calculateRiskLevel(List<String> hitSensitiveWords) {
        if (hitSensitiveWords == null || hitSensitiveWords.isEmpty()) {
            return RiskLevel.LOW;
        }
        int count = hitSensitiveWords.size();
        if (count >= 2) {
            return RiskLevel.HIGH;
        } else if (count >= 1) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }
}
