package com.software.clothing_advisor.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "上传图片请求")
public class UploadPhotoRequest {
    @Schema(description = "用户ID", required = true)
    private Long userId;
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
} 