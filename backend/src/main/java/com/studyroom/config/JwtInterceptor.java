package com.studyroom.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyroom.common.Result;
import com.studyroom.entity.AccessRule;
import com.studyroom.mapper.AccessRuleMapper;
import com.studyroom.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT 鉴权 + 基于角色的访问控制（功能1、功能3）
 * 1) 校验 Token 合法性，解析用户身份放入上下文
 * 2) 根据请求路径映射到资源标识，按角色检查 access_rule 权限
 */
@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final AccessRuleMapper accessRuleMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JwtInterceptor(JwtUtil jwtUtil, AccessRuleMapper accessRuleMapper) {
        this.jwtUtil = jwtUtil;
        this.accessRuleMapper = accessRuleMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        String token = request.getHeader("Authorization");
        if (token == null || token.isEmpty()) {
            writeDeny(response, 401, "未登录或缺少Token");
            return false;
        }
        if (token.startsWith("Bearer ")) token = token.substring(7);

        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (ExpiredJwtException e) {
            writeDeny(response, 401, "登录已过期，请重新登录");
            return false;
        } catch (Exception e) {
            writeDeny(response, 401, "无效的Token");
            return false;
        }

        Long userId = ((Number) claims.get("userId")).longValue();
        String username = (String) claims.get("username");
        String role = (String) claims.get("role");
        AuthContext.set(new AuthContext.LoginUser(userId, username, role));

        // RBAC：仅对 admin / security 类接口做强校验，防止越权访问后台资源
        String uri = request.getRequestURI();
        String resourceKey = mapResource(uri);
        if (resourceKey != null) {
            AccessRule rule = accessRuleMapper.findRule(role, resourceKey);
            // 管理员始终放行；命中显式拒绝规则则拦截
            if (!"ADMIN".equals(role) && rule != null && rule.getAllowed() != null && rule.getAllowed() == 0) {
                log.warn("[越权拦截] user={} role={} uri={} resource={}", username, role, uri, resourceKey);
                writeDeny(response, 403, "权限不足：当前角色无权访问该资源");
                return false;
            }
            // 管理员专属接口，非管理员一律拒绝
            if (isAdminOnly(resourceKey) && !"ADMIN".equals(role)) {
                log.warn("[越权拦截-管理员专属] user={} role={} uri={}", username, role, uri);
                writeDeny(response, 403, "权限不足：该资源仅管理员可访问");
                return false;
            }
        }
        return true;
    }

    /** 将请求路径映射为资源标识 */
    private String mapResource(String uri) {
        if (uri.contains("/api/audit")) return "api:audit:list";
        if (uri.contains("/api/security")) return "api:security:*";
        if (uri.contains("/api/reservation/all")) return "api:reservation:all";
        if (uri.contains("/api/profile/others") || uri.contains("/api/user/other")) return "dir:others";
        if (uri.contains("/api/admin/")) return "api:admin:*";
        return null;
    }

    private boolean isAdminOnly(String resourceKey) {
        return "api:security:*".equals(resourceKey)
                || "api:admin:*".equals(resourceKey)
                || "api:audit:list".equals(resourceKey)
                || "dir:others".equals(resourceKey);
    }

    private void writeDeny(HttpServletResponse response, int status, String message) throws IOException {
        AuthContext.clear();
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(status, message)));
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        AuthContext.clear();
    }
}
