package com.software.clothing_advisor.model.dto;

import lombok.Data;

@Data
public class WxUserInfo {
    private String nickName;
    private String avatarUrl;
    private String code;  // 微信登录code
} 