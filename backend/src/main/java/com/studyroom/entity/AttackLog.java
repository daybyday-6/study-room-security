package com.studyroom.entity;

import lombok.Data;
import java.util.Date;

@Data
public class AttackLog {
    private Long id;
    private String username;
    private String ip;
    private String uri;
    private String paramName;
    private String paramValue;
    private String pattern;
    private String action;
    private Date createTime;
}
