package com.studyroom.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String realName;
    private String studentNo;
    private String phone;
}
