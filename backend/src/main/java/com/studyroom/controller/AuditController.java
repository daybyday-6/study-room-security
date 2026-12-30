package com.studyroom.controller;

import com.studyroom.common.PageResult;
import com.studyroom.common.Result;
import com.studyroom.entity.AuditLog;
import com.studyroom.mapper.AuditLogMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作审计日志查询接口（功能5，管理员专属）
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditLogMapper auditLogMapper;

    public AuditController(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    @GetMapping("/list")
    public Result<PageResult<AuditLog>> list(@RequestParam(required = false) String username,
                                             @RequestParam(required = false) String startTime,
                                             @RequestParam(required = false) String endTime,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "20") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<AuditLog> list = auditLogMapper.query(username, startTime, endTime, offset, pageSize);
        long total = auditLogMapper.count(username, startTime, endTime);
        return Result.ok(new PageResult<>(list, total, pageNum, pageSize));
    }
}
