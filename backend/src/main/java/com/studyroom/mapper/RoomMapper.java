package com.studyroom.mapper;

import com.studyroom.entity.StudyRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoomMapper {
    @Select("SELECT * FROM study_room WHERE status = 1 ORDER BY id")
    List<StudyRoom> listAll();

    @Select("SELECT * FROM study_room WHERE id = #{id}")
    StudyRoom findById(Long id);
}
