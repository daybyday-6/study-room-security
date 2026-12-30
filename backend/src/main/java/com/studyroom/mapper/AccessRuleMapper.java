package com.studyroom.mapper;

import com.studyroom.entity.AccessRule;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AccessRuleMapper {

    @Select("SELECT * FROM access_rule WHERE role_code = #{roleCode}")
    List<AccessRule> listByRole(String roleCode);

    @Select("SELECT * FROM access_rule WHERE role_code = #{roleCode} AND resource_key = #{key}")
    AccessRule findRule(@Param("roleCode") String roleCode, @Param("key") String key);

    @Select("SELECT COUNT(*) FROM access_rule WHERE role_code = #{roleCode} AND resource_key = #{key} AND allowed = 1")
    int countAllowed(@Param("roleCode") String roleCode, @Param("key") String key);

    @Insert("INSERT INTO access_rule(role_code,resource_key,resource_name,allowed,description) " +
            "VALUES(#{roleCode},#{resourceKey},#{resourceName},#{allowed},#{description})")
    int insert(AccessRule rule);

    @Delete("DELETE FROM access_rule WHERE id = #{id}")
    int delete(Long id);

    @Select("SELECT * FROM access_rule ORDER BY role_code, id")
    List<AccessRule> listAll();
}
