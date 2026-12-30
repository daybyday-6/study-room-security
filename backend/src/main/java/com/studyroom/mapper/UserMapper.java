package com.studyroom.mapper;

import com.studyroom.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser findByUsername(String username);

    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    SysUser findById(Long id);

    @Insert("INSERT INTO sys_user(username,password,real_name,student_no,phone,role_code) " +
            "VALUES(#{username},#{password},#{realName},#{studentNo},#{phone},#{roleCode})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);

    @Select("SELECT COUNT(*) FROM sys_user WHERE username = #{username}")
    int countByUsername(String username);

    @Select("SELECT * FROM sys_user ORDER BY id")
    List<SysUser> listAll();

    @Select("SELECT * FROM sys_user WHERE role_code = #{roleCode} ORDER BY id")
    List<SysUser> listByRole(String roleCode);

    @Update("UPDATE sys_user SET password = #{password} WHERE username = #{username}")
    int updatePassword(@Param("username") String username, @Param("password") String password);

    @Update("UPDATE sys_user SET last_ip = #{ip} WHERE username = #{username}")
    int updateLastIp(@Param("username") String username, @Param("ip") String ip);

    @Select("SELECT COUNT(DISTINCT username) FROM sys_user WHERE last_ip = #{ip}")
    int countAccountsByIp(String ip);
}
