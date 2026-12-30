package com.studyroom.config;

import com.studyroom.entity.SysUser;
import com.studyroom.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据初始化：启动时将所有占位密码重置为 BCrypt(123456)
 * 保证初始账号可直接登录，且数据库中只存哈希不存明文。
 */
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataInitializer(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public void run(String... args) {
        List<SysUser> users = userMapper.listAll();
        int reset = 0;
        for (SysUser u : users) {
            String pwd = u.getPassword();
            if (pwd == null || pwd.startsWith("__BCRYPT") || pwd.startsWith("$2a$") == false) {
                userMapper.updatePassword(u.getUsername(), encoder.encode("123456"));
                reset++;
            }
        }
        log.info("=== 数据初始化完成，重置密码用户数: {}，初始密码均为 123456 ===", reset);
    }
}
