package com.skybook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class WebController {

    // Тестовые эндпоинты
    @GetMapping("/hello")
    @ResponseBody
    public String hello() {
        return "Привет! SkyBook работает!";
    }

    @GetMapping("/ping")
    @ResponseBody
    public String ping() {
        return "SkyBook is ALIVE! 🚀";
    }

    @GetMapping("/test")
    @ResponseBody
    public String test() {
        return "✅ Сервер работает! Время: " + java.time.LocalDateTime.now();
    }
}