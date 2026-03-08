package com.software.clothing_advisor.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Schema(description = "用户信息响应")
public class UserInfoResponse {
    @Schema(description = "用户ID")
    @JsonProperty("userId")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickname;

    @Schema(description = "用户头像URL")
    private String avatarUrl;

    @Schema(description = "用户年龄")
    private Integer age;

    @Schema(description = "用户性别")
    private String gender;
} 