package com.hugmom.back.emotion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmotionAnalysisResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String originalText;

    private EmotionType primaryEmotion;

    private String primaryEmotionName;

    private double primaryConfidence;

    private Map<EmotionType, Double> emotionScores;

    private List<EmotionEntity> emotionEntities;

    private List<String> keywords;

    private String replyTemplateId;

    private String replyTemplateContent;

    private long analysisTimeMs;

    private String analysisEngine;
}
