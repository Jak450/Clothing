package com.software.clothing_advisor.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "微信登录请求")
public class WxLoginRequest {
    
    @Schema(description = "微信登录code", example = "023Ld5000Qz8X14qZ3000Qz8X1Ld50g", required = true)
    @NotBlank(message = "code不能为空")
    private String code;
    
    @Schema(description = "用户昵称", example = "张三")
    private String nickname;
    
    @Schema(description = "用户头像URL", example = "https://thirdwx.qlogo.cn/...")
    private String avatarUrl;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}