package com.studyroom.mapper;

import com.studyroom.entity.AuditLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AuditLogMapper {

    @Insert("INSERT INTO audit_log(username,operation,module,detail,ip,user_agent,status) " +
            "VALUES(#{username},#{operation},#{module},#{detail},#{ip},#{userAgent},#{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AuditLog log);

    @Select("<script>SELECT * FROM audit_log WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>" +
            " AND username LIKE CONCAT('%',#{username},'%') </if>" +
            "<if test='startTime != null and startTime != \"\"'>" +
            " AND create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'>" +
            " AND create_time &lt;= #{endTime} </if>" +
            " ORDER BY create_time DESC LIMIT #{offset}, #{size}" +
            "</script>")
    List<AuditLog> query(@Param("username") String username, @Param("startTime") String startTime,
                         @Param("endTime") String endTime, @Param("offset") int offset, @Param("size") int size);

    @Select("<script>SELECT COUNT(*) FROM audit_log WHERE 1=1 " +
            "<if test='username != null and username != \"\"'>" +
            " AND username LIKE CONCAT('%',#{username},'%') </if>" +
            "<if test='startTime != null and startTime != \"\"'>" +
            " AND create_time &gt;= #{startTime} </if>" +
            "<if test='endTime != null and endTime != \"\"'>" +
            " AND create_time &lt;= #{endTime} </if>" +
            "</script>")
    long count(@Param("username") String username, @Param("startTime") String startTime, @Param("endTime") String endTime);
}
