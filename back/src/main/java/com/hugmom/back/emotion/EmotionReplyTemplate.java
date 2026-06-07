package com.hugmom.back.emotion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmotionReplyTemplate {

    private static final Random RANDOM = new Random();

    private String templateId;
    private String emotionCode;
    private String content;
    private int weight;

    private static final List<EmotionReplyTemplate> WARM_TEMPLATES = Arrays.asList(
        EmotionReplyTemplate.builder()
                .templateId("tpl_warm_001")
                .emotionCode("warm")
                .content("妈妈也想你了，你是妈妈最贴心的小棉袄！")
                .weight(5)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_warm_002")
                .emotionCode("warm")
                .content("宝贝真棒！妈妈为你感到骄傲，记得照顾好自己哦~")
                .weight(4)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_warm_003")
                .emotionCode("warm")
                .content("妈妈收到你的消息啦，心里暖暖的，你也要开开心心的！")
                .weight(3)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_warm_004")
                .emotionCode("warm")
                .content("有你真好，妈妈的心里满满的都是爱！")
                .weight(3)
                .build()
    );

    private static final List<EmotionReplyTemplate> MISSING_TEMPLATES = Arrays.asList(
        EmotionReplyTemplate.builder()
                .templateId("tpl_missing_001")
                .emotionCode("missing")
                .content("妈妈也天天想着你，什么时候回家呀？妈妈给你做好吃的！")
                .weight(5)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_missing_002")
                .emotionCode("missing")
                .content("好长时间没见你了，妈妈心里空落落的，有空就回来看看吧。")
                .weight(4)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_missing_003")
                .emotionCode("missing")
                .content("儿行千里母担忧，妈妈每天都在盼着你平安归来。")
                .weight(3)
                .build()
    );

    private static final List<EmotionReplyTemplate> GUILT_TEMPLATES = Arrays.asList(
        EmotionReplyTemplate.builder()
                .templateId("tpl_guilt_001")
                .emotionCode("guilt")
                .content("傻孩子，妈妈怎么会怪你呢？你永远是妈妈的心肝宝贝。")
                .weight(5)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_guilt_002")
                .emotionCode("guilt")
                .content("过去的就让它过去吧，妈妈只希望你能开开心心的。")
                .weight(4)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_guilt_003")
                .emotionCode("guilt")
                .content("妈妈也有做得不好的地方，我们母子/女之间不说这些。")
                .weight(3)
                .build()
    );

    private static final List<EmotionReplyTemplate> SADNESS_TEMPLATES = Arrays.asList(
        EmotionReplyTemplate.builder()
                .templateId("tpl_sadness_001")
                .emotionCode("sadness")
                .content("孩子，别难过了，妈妈的心都碎了。不管发生什么，妈妈永远在你身边。")
                .weight(5)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_sadness_002")
                .emotionCode("sadness")
                .content("想哭就哭出来吧，妈妈的肩膀永远给你靠。一切都会好起来的。")
                .weight(4)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_sadness_003")
                .emotionCode("sadness")
                .content("妈妈知道你心里难受，但你要相信，风雨过后总会有彩虹。")
                .weight(3)
                .build()
    );

    private static final List<EmotionReplyTemplate> CALM_TEMPLATES = Arrays.asList(
        EmotionReplyTemplate.builder()
                .templateId("tpl_calm_001")
                .emotionCode("calm")
                .content("好的，妈妈知道了。你照顾好自己，不用挂念家里。")
                .weight(5)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_calm_002")
                .emotionCode("calm")
                .content("放心吧，家里一切都好。你专心做自己的事情就好。")
                .weight(4)
                .build(),
        EmotionReplyTemplate.builder()
                .templateId("tpl_calm_003")
                .emotionCode("calm")
                .content("嗯，妈妈收到了。记得按时吃饭，早点休息。")
                .weight(3)
                .build()
    );

    public static EmotionReplyTemplate getTemplate(EmotionType emotionType, String memberId) {
        List<EmotionReplyTemplate> templates = getTemplatesForEmotion(emotionType);
        return selectWeightedRandom(templates);
    }

    public static List<EmotionReplyTemplate> getTemplatesForEmotion(EmotionType emotionType) {
        switch (emotionType) {
            case WARM:
                return WARM_TEMPLATES;
            case MISSING:
                return MISSING_TEMPLATES;
            case GUILT:
                return GUILT_TEMPLATES;
            case SADNESS:
                return SADNESS_TEMPLATES;
            case CALM:
            default:
                return CALM_TEMPLATES;
        }
    }

    private static EmotionReplyTemplate selectWeightedRandom(List<EmotionReplyTemplate> templates) {
        if (templates.isEmpty()) {
            return EmotionReplyTemplate.builder()
                    .templateId("tpl_default")
                    .emotionCode("calm")
                    .content("妈妈收到了你的消息。")
                    .weight(1)
                    .build();
        }

        int totalWeight = templates.stream().mapToInt(EmotionReplyTemplate::getWeight).sum();
        int random = RANDOM.nextInt(totalWeight);

        int currentWeight = 0;
        for (EmotionReplyTemplate template : templates) {
            currentWeight += template.getWeight();
            if (random < currentWeight) {
                return template;
            }
        }

        return templates.get(0);
    }

    public static List<EmotionReplyTemplate> getAllTemplates() {
        List<EmotionReplyTemplate> all = new java.util.ArrayList<>();
        all.addAll(WARM_TEMPLATES);
        all.addAll(MISSING_TEMPLATES);
        all.addAll(GUILT_TEMPLATES);
        all.addAll(SADNESS_TEMPLATES);
        all.addAll(CALM_TEMPLATES);
        return Collections.unmodifiableList(all);
    }
}
