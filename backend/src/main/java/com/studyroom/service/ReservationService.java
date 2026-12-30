package com.studyroom.service;

import com.studyroom.annotation.Audit;
import com.studyroom.common.BusinessException;
import com.studyroom.config.AuthContext;
import com.studyroom.dto.ReserveRequest;
import com.studyroom.entity.Reservation;
import com.studyroom.entity.Seat;
import com.studyroom.entity.StudyRoom;
import com.studyroom.mapper.ReservationMapper;
import com.studyroom.mapper.RoomMapper;
import com.studyroom.mapper.SeatMapper;
import com.studyroom.util.IpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 预约主流程服务：预约、取消、签到、查询
 * 集成越权拦截（功能1）、操作审计（功能5）、异常检测（功能6）
 */
@Slf4j
@Service
public class ReservationService {

    private final ReservationMapper reservationMapper;
    private final SeatMapper seatMapper;
    private final RoomMapper roomMapper;
    private final AnomalyDetectService anomalyDetectService;

    public ReservationService(ReservationMapper reservationMapper, SeatMapper seatMapper,
                              RoomMapper roomMapper, AnomalyDetectService anomalyDetectService) {
        this.reservationMapper = reservationMapper;
        this.seatMapper = seatMapper;
        this.roomMapper = roomMapper;
        this.anomalyDetectService = anomalyDetectService;
    }

    private String currentIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes) {
            HttpServletRequest req = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            return IpUtil.getIp(req);
        }
        return "-";
    }

    @Audit(operation = "RESERVE", module = "预约管理", detail = "预约座位")
    public Reservation reserve(ReserveRequest req) {
        Seat seat = seatMapper.findById(req.getSeatId());
        if (seat == null || (seat.getStatus() != null && seat.getStatus() != 1)) {
            throw new BusinessException(400, "座位不存在或维护中");
        }
        if (reservationMapper.countBooked(req.getSeatId(), req.getReserveDate(), req.getTimeSlot()) > 0) {
            throw new BusinessException(400, "该座位在此时间段已被预约");
        }
        StudyRoom room = roomMapper.findById(seat.getRoomId());

        Reservation r = new Reservation();
        r.setUserId(AuthContext.getUserId());
        r.setUsername(AuthContext.getUsername());
        r.setSeatId(req.getSeatId());
        r.setRoomId(seat.getRoomId());
        r.setSeatNo(seat.getSeatNo());
        r.setRoomName(room == null ? "" : room.getRoomName());
        r.setReserveDate(java.sql.Date.valueOf(req.getReserveDate()));
        r.setTimeSlot(req.getTimeSlot());
        r.setStatus("BOOKED");
        r.setClientIp(currentIp());
        reservationMapper.insert(r);
        return r;
    }

    @Audit(operation = "CANCEL", module = "预约管理", detail = "取消预约")
    public void cancel(Long id) {
        Reservation r = checkOwnership(id);
        reservationMapper.updateStatus(id, "CANCELLED");
        anomalyDetectService.checkFrequentCancel(r.getUserId(), r.getUsername(), currentIp());
    }

    @Audit(operation = "CHECKIN", module = "预约管理", detail = "签到")
    public void checkin(Long id) {
        checkOwnership(id);
        reservationMapper.updateStatus(id, "CHECKED_IN");
    }

    /**
     * 功能1：访问目录与资源权限 —— 校验预约记录归属，学生仅能操作本人记录
     */
    private Reservation checkOwnership(Long id) {
        Reservation r = reservationMapper.findById(id);
        if (r == null) throw new BusinessException(404, "预约记录不存在");
        if (!AuthContext.isAdmin()
                && (AuthContext.getUserId() == null || !AuthContext.getUserId().equals(r.getUserId()))) {
            throw new BusinessException(403, "越权访问：只能操作本人的预约记录");
        }
        return r;
    }

    /** 学生只能看自己；教师/管理员可看全部 */
    public List<Reservation> listMine() {
        return reservationMapper.listByUser(AuthContext.getUserId());
    }

    public List<Reservation> listAll() {
        return reservationMapper.listAll();
    }
}
