package com.studyroom.entity;

import lombok.Data;

@Data
public class StudyRoom {
    private Long id;
    private String roomName;
    private String location;
    private Integer capacity;
    private String openTime;
    private String closeTime;
    private Integer status;
}
