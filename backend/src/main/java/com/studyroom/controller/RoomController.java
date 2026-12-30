package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.entity.Seat;
import com.studyroom.entity.StudyRoom;
import com.studyroom.mapper.RoomMapper;
import com.studyroom.mapper.SeatMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 自习室与座位查询接口（座位筛选参数走 SQL 注入检测）
 */
@RestController
@RequestMapping("/api/room")
public class RoomController {

    private final RoomMapper roomMapper;
    private final SeatMapper seatMapper;

    public RoomController(RoomMapper roomMapper, SeatMapper seatMapper) {
        this.roomMapper = roomMapper;
        this.seatMapper = seatMapper;
    }

    @GetMapping("/list")
    public Result<List<StudyRoom>> list() {
        return Result.ok(roomMapper.listAll());
    }

    @GetMapping("/seats/{roomId}")
    public Result<List<Seat>> seats(@PathVariable Long roomId) {
        return Result.ok(seatMapper.listByRoom(roomId));
    }

    /** 查询可用座位：日期 + 时间段 */
    @GetMapping("/available")
    public Result<List<Seat>> available(@RequestParam Long roomId,
                                        @RequestParam String date,
                                        @RequestParam String slot) {
        return Result.ok(seatMapper.listAvailable(roomId, date, slot));
    }
}
