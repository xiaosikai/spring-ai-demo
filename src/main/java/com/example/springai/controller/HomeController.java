package com.example.springai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页控制器 - 服务演示页面
 *
 * 将根路径映射到静态 HTML 页面
 */
@Controller
public class HomeController {

    /**
     * 首页 - 显示聊天演示界面
     * 访问 http://localhost:8080/ 即可看到演示页面
     */
    @GetMapping("/")
    public String home() {
        return "forward:/index.html";
    }
}