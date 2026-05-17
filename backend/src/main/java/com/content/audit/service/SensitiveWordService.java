package com.content.audit.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class SensitiveWordService {
    private List<String> sensitiveWords = Arrays.asList(
            "暴力", "色情", "赌博", "毒品", "恐怖",
            "反动", "邪教", "诈骗", "传销", "洗钱"
    );

    public List<String> detectSensitiveWords(String text) {
        List<String> hitWords = new ArrayList<>();
        if (text == null) {
            return hitWords;
        }
        for (String word : sensitiveWords) {
            if (text.contains(word)) {
                hitWords.add(word);
            }
        }
        return hitWords;
    }
}
