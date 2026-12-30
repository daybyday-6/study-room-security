package com.studyroom.service;

import com.studyroom.entity.AnomalyAlert;
import com.studyroom.entity.DetectRule;
import com.studyroom.mapper.AnomalyAlertMapper;
import com.studyroom.mapper.ReservationMapper;
import com.studyroom.mapper.DetectRuleMapper;
import com.studyroom.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 异常预约行为检测服务（功能6）
 * 规则1：短时间频繁预约取消
 * 规则2：同一IP多账号操作
 */
@Slf4j
@Service
public class AnomalyDetectService {

    private final DetectRuleMapper detectRuleMapper;
    private final AnomalyAlertMapper anomalyAlertMapper;
    private final UserMapper userMapper;
    private final ReservationMapper reservationMapper;

    public AnomalyDetectService(DetectRuleMapper detectRuleMapper,
                                AnomalyAlertMapper anomalyAlertMapper,
                                UserMapper userMapper,
                                ReservationMapper reservationMapper) {
        this.detectRuleMapper = detectRuleMapper;
        this.anomalyAlertMapper = anomalyAlertMapper;
        this.userMapper = userMapper;
        this.reservationMapper = reservationMapper;
    }

    private DetectRule getRule(String code) {
        List<DetectRule> rules = detectRuleMapper.listAll();
        for (DetectRule r : rules) {
            if (code.equals(r.getRuleCode())) return r;
        }
        return null;
    }

    private void raiseAlert(DetectRule rule, String username, String ip, String detail) {
        if (rule == null) return;
        AnomalyAlert alert = new AnomalyAlert();
        alert.setRuleCode(rule.getRuleCode());
        alert.setRuleName(rule.getRuleName());
        alert.setUsername(username);
        alert.setIp(ip);
        alert.setDetail(detail);
        alert.setLevel("MEDIUM");
        alert.setStatus("PENDING");
        anomalyAlertMapper.insert(alert);
        log.warn("[异常行为告警] rule={} user={} ip={} detail={}", rule.getRuleName(), username, ip, detail);
    }

    /** 取消预约时检测：短时间频繁取消 */
    public void checkFrequentCancel(Long userId, String username, String ip) {
        DetectRule rule = getRule("FREQUENT_CANCEL");
        if (rule == null || (rule.getEnabled() != null && rule.getEnabled() == 0)) return;
        int cnt = reservationMapper.countRecentCancels(userId, rule.getWindowMinutes());
        if (cnt >= rule.getThreshold()) {
            raiseAlert(rule, username, ip,
                    String.format("%d分钟内取消预约%d次，达到阈值%d", rule.getWindowMinutes(), cnt, rule.getThreshold()));
        }
    }

    /** 登录/注册时检测：同一IP多账号 */
    public void checkMultiAccountLogin(String ip) {
        DetectRule rule = getRule("MULTI_ACCOUNT_SAME_IP");
        if (rule == null || (rule.getEnabled() != null && rule.getEnabled() == 0)) return;
        // 用 sys_user.last_ip 粗粒度统计同IP账号数
        int accountCount = userMapper.countAccountsByIp(ip);
        if (accountCount >= rule.getThreshold()) {
            raiseAlert(rule, "-", ip,
                    String.format("同一IP %s 关联账号数%d，达到阈值%d", ip, accountCount, rule.getThreshold()));
        }
    }
}
