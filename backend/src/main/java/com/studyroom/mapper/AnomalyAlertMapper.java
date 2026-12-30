package com.studyroom.mapper;

import com.studyroom.entity.AnomalyAlert;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AnomalyAlertMapper {

    @Insert("INSERT INTO anomaly_alert(rule_code,rule_name,username,ip,detail,level,status) " +
            "VALUES(#{ruleCode},#{ruleName},#{username},#{ip},#{detail},#{level},#{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AnomalyAlert alert);

    @Select("SELECT * FROM anomaly_alert ORDER BY create_time DESC LIMIT #{offset}, #{size}")
    List<AnomalyAlert> list(@Param("offset") int offset, @Param("size") int size);

    @Select("SELECT COUNT(*) FROM anomaly_alert")
    long count();

    @Update("UPDATE anomaly_alert SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM anomaly_alert WHERE rule_code = #{ruleCode} AND ip = #{ip} " +
            "AND create_time >= DATE_SUB(NOW(), INTERVAL #{minutes} MINUTE)")
    int countRecentByIp(@Param("ruleCode") String ruleCode, @Param("ip") String ip, @Param("minutes") int minutes);
}
