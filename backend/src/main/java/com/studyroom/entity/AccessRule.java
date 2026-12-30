package com.studyroom.entity;

import lombok.Data;

@Data
public class AccessRule {
    private Long id;
    private String roleCode;
    private String resourceKey;
    private String resourceName;
    private Integer allowed;
    private String description;
}
