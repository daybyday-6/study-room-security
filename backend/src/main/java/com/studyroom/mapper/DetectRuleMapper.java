package com.studyroom.mapper;

import com.studyroom.entity.DetectRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DetectRuleMapper {
    @Select("SELECT * FROM detect_rule WHERE enabled = 1")
    List<DetectRule> listEnabled();

    @Select("SELECT * FROM detect_rule")
    List<DetectRule> listAll();
}
