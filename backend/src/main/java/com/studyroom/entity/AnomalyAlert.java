package com.studyroom.entity;

import lombok.Data;
import java.util.Date;

@Data
public class AnomalyAlert {
    private Long id;
    private String ruleCode;
    private String ruleName;
    private String username;
    private String ip;
    private String detail;
    private String level;
    private String status;
    private Date createTime;
}
