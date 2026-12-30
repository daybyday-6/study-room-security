package com.studyroom.controller;

import com.studyroom.common.Result;
import com.studyroom.config.AuthContext;
import com.studyroom.dto.ChangePasswordRequest;
import com.studyroom.dto.UserVO;
import com.studyroom.entity.SysUser;
import com.studyroom.mapper.UserMapper;
import com.studyroom.service.AuthService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户管理接口：敏感字段脱敏展示（功能4）
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserMapper userMapper;
    private final AuthService authService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserController(UserMapper userMapper, AuthService authService) {
        this.userMapper = userMapper;
        this.authService = authService;
    }

    /** 修改当前登录用户密码 */
    @PostMapping("/change-password")
    public Result<Void> changePassword(@RequestBody ChangePasswordRequest req) {
        if (req.getOldPassword() == null || req.getNewPassword() == null) {
            return Result.fail(400, "请输入原密码和新密码");
        }
        if (req.getNewPassword().length() < 6) {
            return Result.fail(400, "新密码长度不能少于 6 位");
        }
        if (req.getNewPassword().equals(req.getOldPassword())) {
            return Result.fail(400, "新密码不能与原密码相同");
        }
        SysUser user = userMapper.findByUsername(AuthContext.getUsername());
        if (user == null) {
            return Result.fail(404, "用户不存在");
        }
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            return Result.fail(400, "原密码不正确");
        }
        userMapper.updatePassword(user.getUsername(), passwordEncoder.encode(req.getNewPassword()));
        return Result.ok();
    }

    /** 用户列表：按角色脱敏（管理员见完整，其他见掩码） */
    @GetMapping("/list")
    public Result<List<UserVO>> list() {
        List<UserVO> vos = userMapper.listAll().stream()
                .map(authService::toVO)
                .collect(Collectors.toList());
        return Result.ok(vos);
    }

    /** 他人信息目录：默认拒绝越权（功能1演示） */
    @GetMapping("/other/{id}")
    public Result<UserVO> other(@PathVariable Long id) {
        SysUser u = userMapper.findById(id);
        if (u == null) return Result.fail(404, "用户不存在");
        // toVO 内部已按角色脱敏；目录级越权由 JwtInterceptor 的 dir:others 规则拦截
        return Result.ok(authService.toVO(u));
    }
}
