package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.response.ApiResponse;
import com.software.clothing_advisor.service.SmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@Tag(name = "测试接口", description = "用于测试系统是否正常运行的接口")
public class TestController {

    @Autowired
    private SmsService smsService;

    @Operation(summary = "测试接口", description = "返回一个简单的测试消息")
    @GetMapping("/hello")
    public ApiResponse<String> hello() {
        return ApiResponse.success("Hello, API is working!");
    }

    @Operation(summary = "测试SMS服务", description = "测试SMS服务是否正常工作")
    @GetMapping("/sms")
    public ApiResponse<String> testSms() {
        try {
            // 测试发送验证码
            smsService.sendSms("13800138000");
            return ApiResponse.success("SMS服务正常工作");
        } catch (Exception e) {
            return ApiResponse.error("SMS服务异常: " + e.getMessage());
        }
    }
} 