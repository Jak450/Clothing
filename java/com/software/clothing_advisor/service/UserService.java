package com.software.clothing_advisor.service;

import com.software.clothing_advisor.model.dto.LoginResponse;
import com.software.clothing_advisor.model.dto.UserInfoResponse;
import com.software.clothing_advisor.model.entity.User;
import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    /**
     * 通过手机号登录
     * @param phoneNumber 手机号
     * @return 登录响应
     */
    LoginResponse loginByPhone(String phoneNumber);

    /**
     * 通过微信登录
     * @param code 微信登录code
     * @param nickname 微信昵称
     * @param avatarUrl 微信头像
     * @return 登录响应
     */
    LoginResponse loginByWeixin(String code, String nickname, String avatarUrl);

    /**
     * 获取用户手机号
     * @param code 手机号获取凭证
     * @return 手机号
     */
    String getPhoneNumber(String code);

    /**
     * 更新用户信息
     */
    void updateUserInfo(Long userId, String nickname, Integer age, String gender);

    /**
     * 获取用户信息
     */
    UserInfoResponse getUserInfo(Long userId);

    /**
     * 短信验证码登录
     */
    LoginResponse loginBySms(String phone, String code);

    /**
     * 上传头像
     */
    String uploadAvatar(Long userId, MultipartFile file);

    /**
     * 通过用户ID获取用户实体
     */
    User getUserById(Long userId);
}