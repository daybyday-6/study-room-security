package com.studyroom.mapper;

import com.studyroom.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoleMapper {
    @Select("SELECT * FROM sys_role")
    List<SysRole> listAll();
}
