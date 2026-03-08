package com.software.clothing_advisor.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.software.clothing_advisor.response.ApiResponse;
import com.software.clothing_advisor.model.dto.WxLoginRequest;
import com.software.clothing_advisor.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.software.clothing_advisor.model.dto.UserInfoResponse;
import com.software.clothing_advisor.model.dto.UpdateUserInfoRequest;
import jakarta.validation.Valid;
import com.software.clothing_advisor.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "用户接口", description = "用户相关操作接口")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    // 刚进入界面可以直接检索本微信手机号显示在手机号一栏
    @Operation(summary = "获取手机号", description = "通过微信手机号获取凭证获取用户手机号")
    @PostMapping("/phone")
    public ApiResponse<String> getPhoneNumber(@Valid @RequestBody WxLoginRequest request) {
        String phoneNumber = userService.getPhoneNumber(request.getCode());
        return ApiResponse.success(phoneNumber);
    }

    @Operation(summary = "获取用户信息", description = "根据用户ID获取用户头像和昵称")
    @PostMapping("/info")
    public ApiResponse<UserInfoResponse> getUserInfo(@Valid @RequestBody WxLoginRequest request) {
        UserInfoResponse resp = userService.getUserInfo(request.getUserId());
        return ApiResponse.success(resp);
    }

    @Operation(summary = "保存用户信息", description = "登录后保存用户新设置的头像、昵称、年龄和性别")
    @PostMapping("/update")
    public ApiResponse<Void> saveUserInfo(@Valid @RequestBody UpdateUserInfoRequest request) {
        userService.updateUserInfo(
            request.getUserId(), 
            request.getNickname(),
            request.getAge(),
            request.getGender()
        );
        return ApiResponse.success();
}

    // 微信用户可以用此方法通过access_token进行获取用户信息的操作
    @PostMapping("/profile")
    @io.swagger.v3.oas.annotations.Operation(summary = "用Authorization获取当前用户信息", description = "携带自定义登录态access_token获取当前用户信息")
    public ApiResponse<UserInfoResponse> getProfile(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        if (!jwtUtil.validateToken(token)) {
            return ApiResponse.error(401, "无效的登录凭证");
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        UserInfoResponse resp = userService.getUserInfo(userId);
        return ApiResponse.success(resp);
    }

    @Operation(summary = "上传用户头像", description = "上传用户头像图片，返回图片URL")
    @PostMapping("/uploadAvatar")
    public ApiResponse<String> uploadAvatar(
            @RequestParam("file") MultipartFile file, 
            @RequestParam("userId") String userIdJson) {
        try {
            JSONObject data = JSON.parseObject(userIdJson);
            Long userId = data.getLong("userId");
            String avatarUrl = userService.uploadAvatar(userId, file);
            return ApiResponse.success("上传成功", avatarUrl);
        } catch (Exception e) {
            return ApiResponse.error(500, "头像上传失败: " + e.getMessage());
        }
    }
}
