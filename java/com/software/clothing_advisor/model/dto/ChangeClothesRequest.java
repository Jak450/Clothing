package com.software.clothing_advisor.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "AI换衣请求")
public class ChangeClothesRequest {
    @Schema(description = "用户ID", required = true)
    private Long userId;
    @Schema(description = "用户全身照URL", required = true)
    private String userPhotoUrl;
    @Schema(description = "衣服图片URL", required = true)
    private String clothPhotoUrl;
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getUserPhotoUrl() { return userPhotoUrl; }
    public void setUserPhotoUrl(String userPhotoUrl) { this.userPhotoUrl = userPhotoUrl; }
    public String getClothPhotoUrl() { return clothPhotoUrl; }
    public void setClothPhotoUrl(String clothPhotoUrl) { this.clothPhotoUrl = clothPhotoUrl; }
}