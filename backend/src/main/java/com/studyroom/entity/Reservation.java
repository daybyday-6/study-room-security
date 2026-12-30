package com.studyroom.entity;

import lombok.Data;
import java.util.Date;

@Data
public class Reservation {
    private Long id;
    private Long userId;
    private String username;
    private Long seatId;
    private Long roomId;
    private String seatNo;
    private String roomName;
    private Date reserveDate;
    private String timeSlot;
    private String status;
    private String clientIp;
    private Date createTime;
    private Date updateTime;
}
