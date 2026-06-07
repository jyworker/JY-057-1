package com.hugmom.back.emotion;

import lombok.Getter;

@Getter
public enum EmotionType {

    WARM("warm", "温暖", 1),
    MISSING("missing", "思念", 2),
    GUILT("guilt", "愧疚", 3),
    SADNESS("sadness", "悲伤", 4),
    CALM("calm", "平静", 5);

    private final String code;
    private final String displayName;
    private final int priority;

    EmotionType(String code, String displayName, int priority) {
        this.code = code;
        this.displayName = displayName;
        this.priority = priority;
    }

    public static EmotionType fromCode(String code) {
        for (EmotionType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return CALM;
    }
}
