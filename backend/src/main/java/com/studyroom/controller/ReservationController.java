package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.config.AuthContext;
import com.studyroom.dto.ReserveRequest;
import com.studyroom.entity.Reservation;
import com.studyroom.service.ReservationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约主流程接口
 */
@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /** 预约座位（功能1：含归属校验；功能5：审计；功能6：异常检测） */
    @PostMapping("/book")
    public Result<Reservation> book(@RequestBody ReserveRequest req) {
        return Result.ok(reservationService.reserve(req));
    }

    /** 取消预约 */
    @PostMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        reservationService.cancel(id);
        return Result.ok();
    }

    /** 签到 */
    @PostMapping("/checkin/{id}")
    public Result<?> checkin(@PathVariable Long id) {
        reservationService.checkin(id);
        return Result.ok();
    }

    /** 我的预约（仅本人） */
    @GetMapping("/mine")
    public Result<List<Reservation>> mine() {
        return Result.ok(reservationService.listMine());
    }

    /** 全部预约（教师/管理员，RBAC 校验） */
    @GetMapping("/all")
    public Result<List<Reservation>> all() {
        return Result.ok(reservationService.listAll());
    }
}
