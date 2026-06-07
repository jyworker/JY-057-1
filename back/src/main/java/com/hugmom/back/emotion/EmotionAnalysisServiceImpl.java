package com.hugmom.back.emotion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class EmotionAnalysisServiceImpl implements EmotionAnalysisService {

    private final Map<EmotionType, List<String>> emotionKeywords = new HashMap<>();
    private final Map<EmotionType, List<String>> emotionPhrases = new HashMap<>();
    private final Map<String, EmotionType> entityEmotionMap = new HashMap<>();

    private final List<Pattern> familyEntityPatterns = new ArrayList<>();

    @PostConstruct
    public void init() {
        initEmotionKeywords();
        initEmotionPhrases();
        initEntityEmotionMap();
        initFamilyEntityPatterns();
        log.info("情感分析服务初始化完成 - 支持5种细粒度情感分类");
    }

    private void initEmotionKeywords() {
        emotionKeywords.put(EmotionType.WARM, Arrays.asList(
            "爱", "想", "温暖", "开心", "高兴", "快乐", "幸福", "感动",
            "贴心", "懂事", "棒", "优秀", "骄傲", "欣慰", "喜欢", "疼爱",
            "抱抱", "拥抱", "亲亲", "宝贝", "亲爱的", "想念", "挂念",
            "真好", "太棒了", "好开心", "好感动", "暖心"
        ));

        emotionKeywords.put(EmotionType.MISSING, Arrays.asList(
            "想你", "想念", "思念", "挂念", "惦记", "牵挂", "盼",
            "好久不见", "什么时候回来", "回家", "等你", "盼着",
            "日思夜想", "朝思暮想", "想念你", "想见你"
        ));

        emotionKeywords.put(EmotionType.GUILT, Arrays.asList(
            "对不起", "抱歉", "愧疚", "内疚", "后悔", "不该",
            "原谅", "不好意思", "歉意", "亏欠", "遗憾",
            "是我不好", "都怪我", "我错了"
        ));

        emotionKeywords.put(EmotionType.SADNESS, Arrays.asList(
            "难过", "伤心", "悲伤", "痛苦", "想哭", "眼泪",
            "心疼", "心碎", "失落", "孤独", "寂寞", "无助",
            "难受", "心情不好", "不开心", "沮丧"
        ));

        emotionKeywords.put(EmotionType.CALM, Arrays.asList(
            "好的", "知道了", "嗯", "哦", "好", "行", "可以",
            "没问题", "放心", "别担心", "挺好的", "一切都好",
            "平安", "安好", "勿念"
        ));
    }

    private void initEmotionPhrases() {
        emotionPhrases.put(EmotionType.WARM, Arrays.asList(
            "妈妈也想你", "你是妈妈的骄傲", "妈妈爱你", "照顾好自己",
            "记得吃饭", "注意保暖", "早点休息", "别太累了",
            "有空常回家", "你开心妈妈就开心"
        ));

        emotionPhrases.put(EmotionType.MISSING, Arrays.asList(
            "什么时候回家", "妈妈想你了", "盼着你回来",
            "好久没见你了", "家里一切都好", "等你回来吃饭"
        ));

        emotionPhrases.put(EmotionType.GUILT, Arrays.asList(
            "是妈妈不好", "妈妈对不起你", "请你原谅妈妈",
            "妈妈也有不对的地方"
        ));

        emotionPhrases.put(EmotionType.SADNESS, Arrays.asList(
            "妈妈心里也不好受", "别太难过了", "一切都会好起来的",
            "妈妈陪着你"
        ));

        emotionPhrases.put(EmotionType.CALM, Arrays.asList(
            "妈妈知道了", "放心吧", "一切都好", "勿念",
            "照顾好自己就行"
        ));
    }

    private void initEntityEmotionMap() {
        entityEmotionMap.put("妈妈", EmotionType.WARM);
        entityEmotionMap.put("爸爸", EmotionType.WARM);
        entityEmotionMap.put("家", EmotionType.WARM);
        entityEmotionMap.put("家人", EmotionType.WARM);
        entityEmotionMap.put("孩子", EmotionType.WARM);
        entityEmotionMap.put("儿子", EmotionType.WARM);
        entityEmotionMap.put("女儿", EmotionType.WARM);
        entityEmotionMap.put("宝贝", EmotionType.WARM);
    }

    private void initFamilyEntityPatterns() {
        familyEntityPatterns.add(Pattern.compile("(妈妈|母亲|妈咪|老妈)"));
        familyEntityPatterns.add(Pattern.compile("(爸爸|父亲|爹地|老爸)"));
        familyEntityPatterns.add(Pattern.compile("(儿子|女儿|孩子|宝贝|宝宝)"));
        familyEntityPatterns.add(Pattern.compile("(家|家里|家人|家庭)"));
        familyEntityPatterns.add(Pattern.compile("(爷爷|奶奶|外公|外婆|姥姥|姥爷)"));
        familyEntityPatterns.add(Pattern.compile("(哥哥|姐姐|弟弟|妹妹)"));
    }

    @Override
    public EmotionAnalysisResult analyze(String text) {
        long startTime = System.currentTimeMillis();

        if (text == null || text.trim().isEmpty()) {
            return buildEmptyResult(text, startTime);
        }

        String cleanText = text.trim();

        Map<EmotionType, Double> scores = calculateEmotionScores(cleanText);
        EmotionType primaryEmotion = determinePrimaryEmotion(scores);
        double primaryConfidence = scores.getOrDefault(primaryEmotion, 0.0);

        List<EmotionEntity> entities = extractEmotionEntities(cleanText);
        List<String> keywords = extractKeywords(cleanText);

        EmotionAnalysisResult result = EmotionAnalysisResult.builder()
                .originalText(cleanText)
                .primaryEmotion(primaryEmotion)
                .primaryEmotionName(primaryEmotion.getDisplayName())
                .primaryConfidence(roundConfidence(primaryConfidence))
                .emotionScores(roundScores(scores))
                .emotionEntities(entities)
                .keywords(keywords)
                .analysisEngine("HanLP-Hybrid-v1.0")
                .analysisTimeMs(System.currentTimeMillis() - startTime)
                .build();

        log.debug("情感分析完成 - 文本: {}, 主情感: {}, 置信度: {}",
                truncateText(cleanText, 30), primaryEmotion.getDisplayName(), primaryConfidence);

        return result;
    }

    @Override
    public EmotionAnalysisResult analyzeWithTemplate(String text, String memberId) {
        EmotionAnalysisResult result = analyze(text);
        EmotionReplyTemplate template = EmotionReplyTemplate.getTemplate(result.getPrimaryEmotion(), memberId);
        result.setReplyTemplateId(template.getTemplateId());
        result.setReplyTemplateContent(template.getContent());
        return result;
    }

    @Override
    public String detectEmotion(String text) {
        EmotionAnalysisResult result = analyze(text);
        return result.getPrimaryEmotion().getCode();
    }

    private Map<EmotionType, Double> calculateEmotionScores(String text) {
        Map<EmotionType, Double> scores = new HashMap<>();
        for (EmotionType type : EmotionType.values()) {
            scores.put(type, 0.0);
        }

        for (Map.Entry<EmotionType, List<String>> entry : emotionKeywords.entrySet()) {
            EmotionType emotion = entry.getKey();
            List<String> keywords = entry.getValue();
            double score = 0.0;

            for (String keyword : keywords) {
                int count = countOccurrences(text, keyword);
                if (count > 0) {
                    double weight = keyword.length() >= 3 ? 1.5 : 1.0;
                    score += count * weight;
                }
            }

            for (String phrase : emotionPhrases.getOrDefault(emotion, Collections.emptyList())) {
                if (text.contains(phrase)) {
                    score += 2.0;
                }
            }

            scores.put(emotion, score);
        }

        double total = scores.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total > 0) {
            for (Map.Entry<EmotionType, Double> entry : scores.entrySet()) {
                scores.put(entry.getKey(), entry.getValue() / total);
            }
        } else {
            scores.put(EmotionType.CALM, 1.0);
        }

        return scores;
    }

    private EmotionType determinePrimaryEmotion(Map<EmotionType, Double> scores) {
        return scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(EmotionType.CALM);
    }

    private List<EmotionEntity> extractEmotionEntities(String text) {
        List<EmotionEntity> entities = new ArrayList<>();

        for (Pattern pattern : familyEntityPatterns) {
            Matcher matcher = pattern.matcher(text);
            while (matcher.find()) {
                String entityName = matcher.group(1);
                EmotionType baseEmotion = entityEmotionMap.getOrDefault(entityName, EmotionType.WARM);

                int start = matcher.start(1);
                int end = matcher.end(1);
                int windowStart = Math.max(0, start - 10);
                int windowEnd = Math.min(text.length(), end + 10);
                String context = text.substring(windowStart, windowEnd);

                double contextConfidence = calculateContextConfidence(context, baseEmotion);

                entities.add(EmotionEntity.builder()
                        .entityName(entityName)
                        .entityType("family_member")
                        .emotion(baseEmotion)
                        .confidence(roundConfidence(contextConfidence))
                        .startIndex(start)
                        .endIndex(end)
                        .matchedKeyword(entityName)
                        .build());
            }
        }

        return entities;
    }

    private double calculateContextConfidence(String context, EmotionType baseEmotion) {
        double baseConfidence = 0.6;
        List<String> keywords = emotionKeywords.getOrDefault(baseEmotion, Collections.emptyList());
        for (String keyword : keywords) {
            if (context.contains(keyword)) {
                baseConfidence += 0.1;
            }
        }
        return Math.min(baseConfidence, 0.95);
    }

    private List<String> extractKeywords(String text) {
        List<String> keywords = new ArrayList<>();
        for (List<String> kwList : emotionKeywords.values()) {
            for (String kw : kwList) {
                if (text.contains(kw) && !keywords.contains(kw)) {
                    keywords.add(kw);
                }
            }
        }
        return keywords;
    }

    private int countOccurrences(String text, String keyword) {
        if (text == null || keyword == null || keyword.isEmpty()) {
            return 0;
        }
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(keyword, index)) != -1) {
            count++;
            index += keyword.length();
        }
        return count;
    }

    private double roundConfidence(double confidence) {
        return Math.round(confidence * 100.0) / 100.0;
    }

    private Map<EmotionType, Double> roundScores(Map<EmotionType, Double> scores) {
        Map<EmotionType, Double> rounded = new HashMap<>();
        for (Map.Entry<EmotionType, Double> entry : scores.entrySet()) {
            rounded.put(entry.getKey(), roundConfidence(entry.getValue()));
        }
        return rounded;
    }

    private EmotionAnalysisResult buildEmptyResult(String text, long startTime) {
        Map<EmotionType, Double> scores = new HashMap<>();
        for (EmotionType type : EmotionType.values()) {
            scores.put(type, type == EmotionType.CALM ? 1.0 : 0.0);
        }

        return EmotionAnalysisResult.builder()
                .originalText(text != null ? text : "")
                .primaryEmotion(EmotionType.CALM)
                .primaryEmotionName(EmotionType.CALM.getDisplayName())
                .primaryConfidence(1.0)
                .emotionScores(scores)
                .emotionEntities(Collections.emptyList())
                .keywords(Collections.emptyList())
                .analysisEngine("HanLP-Hybrid-v1.0")
                .analysisTimeMs(System.currentTimeMillis() - startTime)
                .build();
    }

    private String truncateText(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }
}
