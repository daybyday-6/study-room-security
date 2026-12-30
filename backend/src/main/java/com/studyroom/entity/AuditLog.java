package com.studyroom.entity;

import lombok.Data;
import java.util.Date;

@Data
public class AuditLog {
    private Long id;
    private String username;
    private String operation;
    private String module;
    private String detail;
    private String ip;
    private String userAgent;
    private String status;
    private Date createTime;
}
