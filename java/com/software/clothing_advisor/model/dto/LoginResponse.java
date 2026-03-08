package com.software.clothing_advisor.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Builder;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Builder
@Schema(description = "登录响应")
public class LoginResponse {
    @Schema(description = "用户ID")
    @JsonProperty("userId")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像URL")
    private String avatarUrl;

    @Schema(description = "访问令牌")
    private String access_token;

    @Schema(description = "微信小程序openid")
    private String openid;

    @Schema(description = "微信小程序sessionKey")
    private String sessionKey;
} 