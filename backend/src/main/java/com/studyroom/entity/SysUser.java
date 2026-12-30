package com.studyroom.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String studentNo;
    private String phone;
    private String roleCode;
    private Integer status;
    private String lastIp;
    private Date createTime;
}
