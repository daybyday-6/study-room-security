package com.studyroom.entity;

import lombok.Data;

@Data
public class DetectRule {
    private Long id;
    private String ruleCode;
    private String ruleName;
    private String ruleType;
    private Integer threshold;
    private Integer windowMinutes;
    private Integer enabled;
    private String description;
}
