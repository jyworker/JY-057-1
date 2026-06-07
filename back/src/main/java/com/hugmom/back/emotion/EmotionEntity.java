package com.hugmom.back.emotion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmotionEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private String entityName;

    private String entityType;

    private EmotionType emotion;

    private double confidence;

    private int startIndex;

    private int endIndex;

    private String matchedKeyword;
}
