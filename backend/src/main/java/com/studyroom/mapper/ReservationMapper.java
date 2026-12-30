package com.studyroom.mapper;

import com.studyroom.entity.Reservation;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReservationMapper {

    @Insert("INSERT INTO reservation(user_id,username,seat_id,room_id,seat_no,room_name,reserve_date,time_slot,status,client_ip) " +
            "VALUES(#{userId},#{username},#{seatId},#{roomId},#{seatNo},#{roomName},#{reserveDate},#{timeSlot},#{status},#{clientIp})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Reservation r);

    @Select("SELECT * FROM reservation WHERE id = #{id}")
    Reservation findById(Long id);

    @Select("SELECT * FROM reservation WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Reservation> listByUser(Long userId);

    @Select("SELECT * FROM reservation ORDER BY create_time DESC")
    List<Reservation> listAll();

    @Select("SELECT COUNT(*) FROM reservation WHERE seat_id = #{seatId} AND reserve_date = #{date} " +
            "AND time_slot = #{slot} AND status = 'BOOKED'")
    int countBooked(@Param("seatId") Long seatId, @Param("date") String date, @Param("slot") String slot);

    @Update("UPDATE reservation SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM reservation WHERE user_id = #{userId} AND status = 'CANCELLED' " +
            "AND update_time >= DATE_SUB(NOW(), INTERVAL #{minutes} MINUTE)")
    int countRecentCancels(@Param("userId") Long userId, @Param("minutes") int minutes);

    @Select("SELECT COUNT(*) FROM reservation WHERE user_id = #{userId} AND status = 'CANCELLED' " +
            "AND DATE(create_time) = CURDATE()")
    int countTodayCancels(@Param("userId") Long userId);
}
