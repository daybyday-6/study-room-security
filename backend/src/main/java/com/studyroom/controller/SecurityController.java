package com.studyroom.controller;

import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.*;
import com.studyroom.mapper.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 安全中心接口（功能1/2/6 的管理端查询与配置，管理员专属）
 */
@RestController
@RequestMapping("/api/security")
public class SecurityController {

    private final AccessRuleMapper accessRuleMapper;
    private final AttackLogMapper attackLogMapper;
    private final AnomalyAlertMapper anomalyAlertMapper;
    private final DetectRuleMapper detectRuleMapper;

    public SecurityController(AccessRuleMapper accessRuleMapper, AttackLogMapper attackLogMapper,
                              AnomalyAlertMapper anomalyAlertMapper, DetectRuleMapper detectRuleMapper) {
        this.accessRuleMapper = accessRuleMapper;
        this.attackLogMapper = attackLogMapper;
        this.anomalyAlertMapper = anomalyAlertMapper;
        this.detectRuleMapper = detectRuleMapper;
    }

    /** 功能1：角色-资源权限配置列表 */
    @GetMapping("/rules")
    public Result<List<AccessRule>> accessRules() {
        return Result.ok(accessRuleMapper.listAll());
    }

    @PostMapping("/rules")
    public Result<?> addRule(@RequestBody AccessRule rule) {
        accessRuleMapper.insert(rule);
        return Result.ok();
    }

    @DeleteMapping("/rules/{id}")
    public Result<?> deleteRule(@PathVariable Long id) {
        accessRuleMapper.delete(id);
        return Result.ok();
    }

    /** 功能2：SQL注入攻击日志 */
    @GetMapping("/attacks")
    public Result<PageResult<AttackLog>> attacks(@RequestParam(defaultValue = "1") int pageNum,
                                                 @RequestParam(defaultValue = "20") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return Result.ok(new PageResult<>(attackLogMapper.list(offset, pageSize), attackLogMapper.count(), pageNum, pageSize));
    }

    /** 功能6：异常行为告警 */
    @GetMapping("/alerts")
    public Result<PageResult<AnomalyAlert>> alerts(@RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "20") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        return Result.ok(new PageResult<>(anomalyAlertMapper.list(offset, pageSize), anomalyAlertMapper.count(), pageNum, pageSize));
    }

    @PostMapping("/alerts/{id}/resolve")
    public Result<?> resolveAlert(@PathVariable Long id) {
        anomalyAlertMapper.updateStatus(id, "RESOLVED");
        return Result.ok();
    }

    /** 功能6：检测规则 */
    @GetMapping("/detect-rules")
    public Result<List<DetectRule>> detectRules() {
        return Result.ok(detectRuleMapper.listAll());
    }

    /** 安全概览统计 */
    @GetMapping("/overview")
    public Result<?> overview() {
        java.util.Map<String, Object> m = new java.util.HashMap<>();
        m.put("attackCount", attackLogMapper.count());
        m.put("alertCount", anomalyAlertMapper.count());
        m.put("accessRuleCount", accessRuleMapper.listAll().size());
        m.put("detectRuleCount", detectRuleMapper.listAll().size());
        return Result.ok(m);
    }
}
