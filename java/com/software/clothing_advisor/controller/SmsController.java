package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.response.ApiResponse;
import com.software.clothing_advisor.model.dto.SendSmsRequest;
import com.software.clothing_advisor.model.dto.SmsLoginRequest;
import com.software.clothing_advisor.service.SmssService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sms")
@Validated
@Tag(name = "短信服务", description = "短信验证码相关接口")
public class SmsController {

    @Autowired
    private SmssService smssService;

    // 发送验证码
    @Operation(summary = "发送短信验证码", description = "向指定手机号发送验证码")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "发送成功",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "手机号格式错误",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiResponse.class)
                    )
            )
    })
    @PostMapping("/send")
    public ApiResponse<String> sendSmsCode(@Valid @RequestBody SendSmsRequest request) {
        smssService.sendSmsCode(request.getPhoneNumber());
        return ApiResponse.success("验证码已发送");
    }

    @Operation(summary = "验证验证码", description = "验证指定手机号的验证码")
    @PostMapping("/verify")
    public ApiResponse<Boolean> verifyCode(@Valid @RequestBody SmsLoginRequest request) {
        boolean isValid = smssService.verifySmsCode(request.getPhoneNumber(), request.getCode());
        return ApiResponse.success(isValid);
    }
} 