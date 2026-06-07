package com.hugmom.back.emotion;

public interface EmotionAnalysisService {

    EmotionAnalysisResult analyze(String text);

    EmotionAnalysisResult analyzeWithTemplate(String text, String memberId);

    String detectEmotion(String text);
}
