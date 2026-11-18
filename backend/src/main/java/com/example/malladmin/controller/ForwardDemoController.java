package com.example.malladmin.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
@RequestMapping("/api/demo/forward")
public class ForwardDemoController {

    @GetMapping("/a")
    public String endpointA() {
        // Spring 把当前请求转发到接口 B。
        return "forward:/api/demo/forward/b";
    }

    @GetMapping("/b")
    @ResponseBody
    public Map<String, Object> endpointB(@RequestParam(value = "id", defaultValue = "1") long id) {
        return Map.of("from", "B", "id", id);
    }
}
