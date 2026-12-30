package com.studyroom.dto;

import lombok.Data;

/**
 * 用户视图对象：敏感字段按角色脱敏（功能4）
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String realName;
    private String studentNo;
    private String phone;
    private String roleCode;
    private Integer status;
}
