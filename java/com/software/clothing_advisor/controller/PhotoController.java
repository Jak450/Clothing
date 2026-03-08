package com.software.clothing_advisor.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.software.clothing_advisor.model.dto.*;
import com.software.clothing_advisor.response.ApiResponse;
import com.software.clothing_advisor.service.PhotoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;

@RestController
@RequestMapping("/api/photos")
public class PhotoController {

    @Autowired
    private PhotoService photoService;

    @Operation(summary = "获取用户照片列表", description = "获取指定用户的所有照片")
    @PostMapping("/list")
    public ApiResponse<List<String>> getUserPhotos(@RequestBody UploadPhotoRequest request) {
        List<String> photos = photoService.getUserPhotos(request.getUserId());
        return ApiResponse.success(photos);
    }

    @Operation(summary = "获取灵感箱图片", description = "获取用户所有生成的图片")
    @PostMapping("/inspiration")
    public ApiResponse<List<PhotoResponse>> getInspirationPhotos (@RequestParam("userId") String userIdJson) {
        JSONObject data = JSON.parseObject(userIdJson);
        Long userId = data.getLong("userId");
        return ApiResponse.success(photoService.getInspirationPhotos(userId));
    }

    @Operation(summary = "获取添加为喜欢的图片", description = "获取用户所有标记为喜欢的图片")
    @PostMapping("/liked")
    public ApiResponse<List<PhotoResponse>> getLikedPhotos(@RequestParam("userId") String userIdJson) {
        JSONObject data = JSON.parseObject(userIdJson);
        Long userId = data.getLong("userId");
        return ApiResponse.success(photoService.getLikedPhotos(userId));
    }

    @Operation(summary = "删除图片", description = "删除指定图片")
    @DeleteMapping("/delete")
    public ApiResponse<Void> deletePhoto(@RequestBody PhotoDeleteRequest request) {
        photoService.deletePhoto(request.getUserId(), request.getPhotoUrl());
        return ApiResponse.success();
    }

    @Operation(summary = "切换图片喜欢状态", description = "喜欢或取消喜欢图片")
    @PostMapping("/toggleLike")
    public ApiResponse<Void> toggleLike(@RequestBody PhotoLikeRequest request) {
        photoService.toggleLike(request.getUserId(), request.getPhotoUrl());
        return ApiResponse.success();
    }

    @Operation(summary = "上传用户全身照", description = "上传用户的全身照片")
    @PostMapping("/uploadUserPhoto")
    public ApiResponse<String> uploadUserPhoto(@RequestParam("file") MultipartFile file, @RequestParam("data") String dataJson) {
        // 解析JSON字符串获取userId
        JSONObject data = JSON.parseObject(dataJson);
        Long userId = data.getLong("userId");
        String url = photoService.uploadUserPhoto(userId, file);
        return ApiResponse.success("上传成功", url);
    }

    @Operation(summary = "上传衣服照", description = "上传用户的衣服照片")
    @PostMapping("/uploadClothPhoto")
    public ApiResponse<String> uploadClothPhoto(@RequestParam("file") MultipartFile file, @RequestParam("data") String dataJson) {
        // 解析JSON字符串获取userId
        JSONObject data = JSON.parseObject(dataJson);
        Long userId = data.getLong("userId");
        String url = photoService.uploadClothPhoto(userId, file);
        return ApiResponse.success("上传成功", url);
    }

    @Operation(summary = "AI换衣", description = "调用AI接口进行自动换衣，生成新图片")
    @PostMapping("/changeClothes")
    public ApiResponse<String> changeClothes(@RequestBody ChangeClothesRequest request) throws IOException {
        String generatedUrl = photoService.changeClothesWithAI(request.getUserId(), request.getUserPhotoUrl(), request.getClothPhotoUrl());
        return ApiResponse.success("生成成功", generatedUrl);
    }


}