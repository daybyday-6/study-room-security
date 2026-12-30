package com.studyroom.mapper;

import com.studyroom.entity.Seat;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SeatMapper {

    @Select("SELECT * FROM seat WHERE room_id = #{roomId} ORDER BY seat_no")
    List<Seat> listByRoom(Long roomId);

    @Select("SELECT * FROM seat WHERE id = #{id}")
    Seat findById(Long id);

    @Select("SELECT s.* FROM seat s LEFT JOIN reservation r " +
            "ON r.seat_id = s.id AND r.reserve_date = #{date} AND r.time_slot = #{slot} AND r.status = 'BOOKED' " +
            "WHERE s.room_id = #{roomId} AND r.id IS NULL AND s.status = 1 ORDER BY s.seat_no")
    List<Seat> listAvailable(@Param("roomId") Long roomId, @Param("date") String date, @Param("slot") String slot);
}
