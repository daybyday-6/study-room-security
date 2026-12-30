package com.studyroom.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 前端单页应用（Vue Router history 模式）路由回退：
 * 直接访问或刷新 /dashboard 等前端路由时转发到 index.html。
 * 只列出已知前端路由，不匹配 /api/**，不影响接口。
 */
@Controller
public class SpaController {

    @GetMapping({"/", "/login", "/dashboard", "/reserve", "/my-reservation", "/profile", "/audit", "/security"})
    public String forward() {
        return "forward:/index.html";
    }
}
