package com.studyroom.config;

import com.studyroom.annotation.Audit;
import com.studyroom.common.Result;
import com.studyroom.dto.UserVO;
import com.studyroom.entity.AuditLog;
import com.studyroom.mapper.AuditLogMapper;
import com.studyroom.util.IpUtil;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 操作审计日志切面（功能5）
 * 自动记录被 @Audit 标注方法的关键操作：时间、用户、IP、操作类型。
 */
@Slf4j
@Aspect
@Component
public class AuditAspect {

    private final AuditLogMapper auditLogMapper;

    public AuditAspect(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    @AfterReturning(value = "@annotation(audit)", returning = "result")
    public void record(JoinPoint joinPoint, Audit audit, Object result) {
        try {
            HttpServletRequest request = null;
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes) {
                request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            }
            AuditLog logEntity = new AuditLog();
            // 登录/注册时尚未经过 JWT 拦截器，AuthContext 中没有用户，
            // 此时从返回结果中取本次登录/注册成功的用户名，避免审计记录成 anonymous
            String username = AuthContext.getUsername();
            if ("anonymous".equals(username) && result instanceof Result) {
                Object data = ((Result<?>) result).getData();
                if (data instanceof Map) {
                    Object user = ((Map<?, ?>) data).get("user");
                    if (user instanceof UserVO) {
                        username = ((UserVO) user).getUsername();
                    }
                }
            }
            logEntity.setUsername(username);
            logEntity.setOperation(audit.operation());
            logEntity.setModule(audit.module());
            String detail = audit.detail();
            // 拼接方法入参简要信息
            Object[] args = joinPoint.getArgs();
            if (detail.isEmpty() && args != null && args.length > 0) {
                detail = "args=" + args.length;
            }
            logEntity.setDetail(detail.length() > 500 ? detail.substring(0, 500) : detail);
            logEntity.setIp(request == null ? "-" : IpUtil.getIp(request));
            logEntity.setUserAgent(request == null ? "-" : request.getHeader("User-Agent"));
            logEntity.setStatus("SUCCESS");
            auditLogMapper.insert(logEntity);
        } catch (Exception e) {
            log.error("记录审计日志失败", e);
        }
    }
}
