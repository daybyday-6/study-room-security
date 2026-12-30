package com.studyroom.mapper;

import com.studyroom.entity.AttackLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AttackLogMapper {

    @Insert("INSERT INTO attack_log(username,ip,uri,param_name,param_value,pattern,action) " +
            "VALUES(#{username},#{ip},#{uri},#{paramName},#{paramValue},#{pattern},#{action})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AttackLog log);

    @Select("SELECT * FROM attack_log ORDER BY create_time DESC LIMIT #{offset}, #{size}")
    List<AttackLog> list(@Param("offset") int offset, @Param("size") int size);

    @Select("SELECT COUNT(*) FROM attack_log")
    long count();
}
