package com.software.clothing_advisor.service;

import org.springframework.stereotype.Service;


/**
 * 验证短信验证码服务
 */
@Service
public interface SmsService {
    /**
     * 发送短信验证码
     * @param phoneNumber 手机号
     */
    void sendSms(String phoneNumber);

    /**
     * 验证短信验证码
     * @param phoneNumber 手机号
     * @param code 验证码
     * @return 是否验证成功
     */
    boolean verifyCode(String phoneNumber, String code);
}


