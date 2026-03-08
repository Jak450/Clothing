package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.exception.BusinessException;
import com.software.clothing_advisor.model.dto.LoginResponse;
import com.software.clothing_advisor.repository.UserRepository;
import com.software.clothing_advisor.response.ApiResponse;
import com.software.clothing_advisor.service.SmsService;
import com.software.clothing_advisor.service.UserService;
import com.software.clothing_advisor.model.dto.SmsLoginRequest;
import com.software.clothing_advisor.model.dto.WxLoginRequest;
import com.software.clothing_advisor.util.AjaxResult;
import com.software.clothing_advisor.service.SmssService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.software.clothing_advisor.util.JwtUtil;
import com.software.clothing_advisor.model.entity.User;

@Validated
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证接口", description = "包含登录、验证码等认证相关接口")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private SmssService smssService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(summary = "短信验证码登录", description = "使用手机号和验证码进行登录")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "登录成功",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "参数错误",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    @PostMapping("/sms/login")
    public ApiResponse<LoginResponse> smsLogin(@Valid @RequestBody SmsLoginRequest request) {
        if (!smssService.verifySmsCode(request.getPhoneNumber(), request.getCode())) {
            return ApiResponse.error(400, "验证码错误或已过期");
        }
        
        LoginResponse loginResponse = userService.loginByPhone(request.getPhoneNumber());
        User user= userRepository.findById(loginResponse.getUserId())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        user.setUserPhoto("http://192.168.1.211:9090/user_" + user.getUserId());
        userRepository.save(user);
        return ApiResponse.success("登录成功", loginResponse);
    }

    @Operation(summary = "微信登录", description = "使用微信小程序code登录")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "登录成功",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "参数错误",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        )
    })
    @PostMapping("/weixin/login")
    public ApiResponse<LoginResponse> weixinLogin(@Valid @RequestBody WxLoginRequest request) {
        LoginResponse loginResponse = userService.loginByWeixin(
            request.getCode(), 
            request.getNickname(), 
            request.getAvatarUrl()
        );
        User user= userRepository.findById(loginResponse.getUserId())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        user.setUserPhoto("http://192.168.1.211:9090/user_" + user.getUserId());
        userRepository.save(user);
        return ApiResponse.success("登录成功", loginResponse);
    }

    @PostMapping("/code/send")
    public AjaxResult sendCode(@RequestBody SmsCodeRequest request) {
        if (request.getPhoneNumber() == null || request.getPhoneNumber().trim().isEmpty()) {
            return AjaxResult.error("手机号不能为空");
        }
        smssService.sendSmsCode(request.getPhoneNumber());
        return AjaxResult.success("验证码发送成功");
    }

    @GetMapping("/check-token")
    @io.swagger.v3.oas.annotations.Operation(summary = "校验自定义登录态", description = "校验access_token是否有效并返回用户信息")
    public ApiResponse<LoginResponse> checkToken(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        if (!jwtUtil.validateToken(token)) {
            return ApiResponse.error(401, "无效的登录凭证");
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        User user = userService.getUserById(userId);
        LoginResponse resp = LoginResponse.builder()
            .userId(user.getUserId())
            .nickname(user.getNickname())
            .avatarUrl(user.getAvatar())
            .access_token(token)
            .build();
        return ApiResponse.success(resp);
    }
}