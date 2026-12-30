package com.studyroom.service;

import com.studyroom.common.BusinessException;
import com.studyroom.config.AuthContext;
import com.studyroom.dto.LoginRequest;
import com.studyroom.dto.RegisterRequest;
import com.studyroom.dto.UserVO;
import com.studyroom.entity.SysUser;
import com.studyroom.mapper.UserMapper;
import com.studyroom.util.IpUtil;
import com.studyroom.util.JwtUtil;
import com.studyroom.util.MaskUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证与用户服务：登录、注册、脱敏展示（功能4）、异常登录检测（功能6）
 */
@Slf4j
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final AnomalyDetectService anomalyDetectService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserMapper userMapper, JwtUtil jwtUtil, AnomalyDetectService anomalyDetectService) {
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
        this.anomalyDetectService = anomalyDetectService;
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes) {
            return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        }
        return null;
    }

    /** 登录，返回 token 与用户信息 */
    public Map<String, Object> login(LoginRequest req) {
        SysUser user = userMapper.findByUsername(req.getUsername());
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(401, "账号不存在或已被禁用");
        }
        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "密码错误");
        }

        HttpServletRequest request = currentRequest();
        String ip = IpUtil.getIp(request);
        // 记录登录 IP
        userMapper.updateLastIp(user.getUsername(), ip);

        // 功能6：同一IP多账号登录检测
        anomalyDetectService.checkMultiAccountLogin(ip);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleCode());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", toVO(user));
        return data;
    }

    /** 注册（默认学生角色） */
    public Map<String, Object> register(RegisterRequest req) {
        if (userMapper.countByUsername(req.getUsername()) > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(req.getUsername());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setRealName(req.getRealName());
        user.setStudentNo(req.getStudentNo());
        user.setPhone(req.getPhone());
        user.setRoleCode("STUDENT");
        user.setStatus(1);
        userMapper.insert(user);

        String ip = IpUtil.getIp(currentRequest());
        anomalyDetectService.checkMultiAccountLogin(ip);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleCode());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", toVO(user));
        return data;
    }

    /** 功能4：敏感字段按角色脱敏 —— 管理员可见完整，其他角色掩码 */
    public UserVO toVO(SysUser user) {
        // 登录/注册时 ThreadLocal 尚未建立，按用户自身角色判断
        String viewerRole = AuthContext.getRoleCode();
        boolean isAdmin = viewerRole != null ? "ADMIN".equals(viewerRole)
                : "ADMIN".equals(user.getRoleCode());
        return toVO(user, isAdmin);
    }

    public UserVO toVO(SysUser user, boolean fullFields) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoleCode(user.getRoleCode());
        vo.setStatus(user.getStatus());
        if (fullFields) {
            vo.setStudentNo(user.getStudentNo());
            vo.setPhone(user.getPhone());
        } else {
            vo.setStudentNo(MaskUtil.maskStudentNo(user.getStudentNo()));
            vo.setPhone(MaskUtil.maskPhone(user.getPhone()));
        }
        return vo;
    }
}
