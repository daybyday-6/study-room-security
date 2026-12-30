package com.studyroom.dto;

import lombok.Data;

@Data
public class ReserveRequest {
    private Long seatId;
    private String reserveDate;   // yyyy-MM-dd
    private String timeSlot;      // 08:00-10:00
}
