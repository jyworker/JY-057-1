package com.hugmom.back.controller;

import com.hugmom.back.common.Result;
import com.hugmom.back.emotion.EmotionAnalysisResult;
import com.hugmom.back.emotion.EmotionAnalysisService;
import com.hugmom.back.emotion.EmotionReplyTemplate;
import com.hugmom.back.emotion.EmotionType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/emotion")
public class EmotionController {

    @Autowired
    private EmotionAnalysisService emotionAnalysisService;

    @PostMapping("/analyze")
    public Result<EmotionAnalysisResult> analyze(
            HttpServletRequest request,
            @RequestBody Map<String, Object> params) {

        String text = (String) params.get("text");
        if (text == null || text.trim().isEmpty()) {
            return Result.fail("分析文本不能为空");
        }

        log.info("情感分析请求 - 文本长度: {}", text.length());
        EmotionAnalysisResult result = emotionAnalysisService.analyze(text);
        return Result.success("分析成功", result);
    }

    @PostMapping("/analyze-with-template")
    public Result<EmotionAnalysisResult> analyzeWithTemplate(
            HttpServletRequest request,
            @RequestBody Map<String, Object> params) {

        String text = (String) params.get("text");
        String memberId = (String) params.get("memberId");

        if (text == null || text.trim().isEmpty()) {
            return Result.fail("分析文本不能为空");
        }

        if (memberId == null) {
            memberId = "member_001";
        }

        log.info("情感分析（带模板）请求 - 成员: {}, 文本长度: {}", memberId, text.length());
        EmotionAnalysisResult result = emotionAnalysisService.analyzeWithTemplate(text, memberId);
        return Result.success("分析成功", result);
    }

    @GetMapping("/types")
    public Result<List<Map<String, Object>>> getEmotionTypes() {
        List<Map<String, Object>> types = new java.util.ArrayList<>();
        for (EmotionType type : EmotionType.values()) {
            Map<String, Object> item = new HashMap<>();
            item.put("code", type.getCode());
            item.put("name", type.getDisplayName());
            item.put("priority", type.getPriority());
            types.add(item);
        }
        return Result.success("获取成功", types);
    }

    @GetMapping("/templates")
    public Result<List<EmotionReplyTemplate>> getTemplates(
            @RequestParam(required = false) String emotionCode) {

        List<EmotionReplyTemplate> templates;
        if (emotionCode != null && !emotionCode.isEmpty()) {
            EmotionType emotionType = EmotionType.fromCode(emotionCode);
            templates = EmotionReplyTemplate.getTemplatesForEmotion(emotionType);
        } else {
            templates = EmotionReplyTemplate.getAllTemplates();
        }
        return Result.success("获取成功", templates);
    }

    @PostMapping("/batch-analyze")
    public Result<List<EmotionAnalysisResult>> batchAnalyze(
            HttpServletRequest request,
            @RequestBody Map<String, Object> params) {

        @SuppressWarnings("unchecked")
        List<String> texts = (List<String>) params.get("texts");
        if (texts == null || texts.isEmpty()) {
            return Result.fail("文本列表不能为空");
        }

        log.info("批量情感分析请求 - 文本数量: {}", texts.size());
        List<EmotionAnalysisResult> results = new java.util.ArrayList<>();
        for (String text : texts) {
            results.add(emotionAnalysisService.analyze(text));
        }
        return Result.success("批量分析成功", results);
    }
}
