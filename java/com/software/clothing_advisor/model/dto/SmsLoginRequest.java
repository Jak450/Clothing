package com.software.clothing_advisor.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

@Schema(description = "短信验证码登录请求")
public class SmsLoginRequest {
    
    @Schema(description = "手机号", example = "13800138000", required = true)
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phoneNumber;
    
    @Schema(description = "验证码", example = "123456", required = true)
    @Pattern(regexp = "^\\d{6}$", message = "验证码必须是6位数字")
    private String code;

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
} 