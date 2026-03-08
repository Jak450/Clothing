package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ootd")
@Tag(name = "OOTD接口", description = "每日穿搭相关接口")
public class OotdController {

    @Operation(summary = "获取OOTD列表", description = "获取所有用户的OOTD列表")
    @GetMapping("/list")
    public ApiResponse<List<String>> getOotdList() {
        // TODO: 实现获取OOTD列表逻辑
        return ApiResponse.success(List.of());
    }

    @Operation(summary = "添加OOTD", description = "用户生成并添加一条OOTD")
    @PostMapping("/add")
    public ApiResponse<Void> addOotd(@RequestParam Long userId, @RequestParam String ootdImageUrl) {
        // TODO: 实现添加OOTD逻辑
        return ApiResponse.success();
    }

    @Operation(summary = "喜欢某个OOTD", description = "用户喜欢一条OOTD")
    @PostMapping("/like")
    public ApiResponse<Void> likeOotd(@RequestParam Long userId, @RequestParam Long ootdId) {
        // TODO: 实现喜欢逻辑
        return ApiResponse.success();
    }

    @Operation(summary = "获取喜欢的OOTD列表", description = "获取用户喜欢的OOTD列表")
    @GetMapping("/favorites")
    public ApiResponse<List<String>> getFavoriteOotds(@RequestParam Long userId) {
        // TODO: 实现获取喜欢OOTD逻辑
        return ApiResponse.success(List.of());
    }
} 