package com.studyroom.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studyroom.common.Result;
import com.studyroom.entity.AttackLog;
import com.studyroom.mapper.AttackLogMapper;
import com.studyroom.util.IpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * SQL 注入检测与拦截过滤器（功能2）
 * 对所有 GET 查询参数、POST form 参数做注入特征检测；
 * 命中立即拦截（401/400）并记录攻击日志。
 */
@Slf4j
@Component
@Order(1)
public class SqlInjectionFilter implements Filter {

    private final AttackLogMapper attackLogMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SqlInjectionFilter(AttackLogMapper attackLogMapper) {
        this.attackLogMapper = attackLogMapper;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;

        // 只检测业务接口，跳过静态资源与登录页
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/")) {
            Map<String, String[]> params = request.getParameterMap();
            for (Map.Entry<String, String[]> entry : params.entrySet()) {
                for (String value : entry.getValue()) {
                    String hit = SqlInjectionUtil.detect(value);
                    if (hit != null) {
                        blockAndLog(request, response, entry.getKey(), value, hit);
                        return;
                    }
                }
            }
        }
        chain.doFilter(req, resp);
    }

    private void blockAndLog(HttpServletRequest request, HttpServletResponse response,
                             String paramName, String paramValue, String pattern) throws IOException {
        String ip = IpUtil.getIp(request);
        log.warn("[SQL注入拦截] uri={} param={} value={} ip={}", request.getRequestURI(), paramName, paramValue, ip);

        AttackLog attackLog = new AttackLog();
        attackLog.setUsername("-");
        attackLog.setIp(ip);
        attackLog.setUri(request.getRequestURI());
        attackLog.setParamName(paramName);
        attackLog.setParamValue(paramValue.length() > 500 ? paramValue.substring(0, 500) : paramValue);
        attackLog.setPattern(pattern.length() > 255 ? pattern.substring(0, 255) : pattern);
        attackLog.setAction("BLOCKED");
        try {
            attackLogMapper.insert(attackLog);
        } catch (Exception e) {
            log.error("记录攻击日志失败", e);
        }

        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.fail(430, "请求参数包含危险的SQL注入特征，已被安全系统拦截");
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
