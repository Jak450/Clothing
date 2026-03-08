package com.software.clothing_advisor.service.impl;

import com.software.clothing_advisor.service.SmsService;
import com.software.clothing_advisor.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

@Service
public class SmsServiceImpl implements SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsServiceImpl.class);
    private final StringRedisTemplate redisTemplate;
    private static final String TEST_CODE = "123456";
    private static final String REDIS_SMS_KEY_PREFIX = "sms:code:";
    private static final long CODE_EXPIRE_MINUTES = 5;

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    public SmsServiceImpl(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void sendSms(String phoneNumber) {
        try {
            String code = isDevelopment() ? TEST_CODE : generateRandomCode();
            log.info("发送验证码到手机号: {}, 验证码: {}", phoneNumber, code);
            
            // 在开发环境下，如果Redis不可用，使用内存存储
            if (isDevelopment()) {
                try {
                    // 尝试使用Redis存储
                    redisTemplate.opsForValue().set(
                        REDIS_SMS_KEY_PREFIX + phoneNumber,
                        code,
                        CODE_EXPIRE_MINUTES,
                        TimeUnit.MINUTES
                    );
                    log.info("验证码已存储到Redis");
                } catch (Exception redisException) {
                    log.warn("Redis连接失败，使用内存存储: {}", redisException.getMessage());
                    // 在开发环境下，如果Redis不可用，直接返回成功
                    // 验证码固定为123456
                }
            } else {
                // 生产环境必须使用Redis
                redisTemplate.opsForValue().set(
                    REDIS_SMS_KEY_PREFIX + phoneNumber,
                    code,
                    CODE_EXPIRE_MINUTES,
                    TimeUnit.MINUTES
                );
            }
            
            if (!isDevelopment()) {
                // TODO: 调用实际的短信发送服务
                // 这里应该调用短信服务商的API
            }
        } catch (Exception e) {
            log.error("发送验证码失败，手机号: {}, 错误: {}", phoneNumber, e.getMessage(), e);
            throw new BusinessException("发送验证码失败，请稍后重试");
        }
    }

    @Override
    public boolean verifyCode(String phoneNumber, String code) {
        try {
            if (isDevelopment() && TEST_CODE.equals(code)) {
                log.info("开发环境验证码验证成功，手机号: {}", phoneNumber);
                return true;
            }
            
            try {
                String savedCode = redisTemplate.opsForValue().get(REDIS_SMS_KEY_PREFIX + phoneNumber);
                if (savedCode == null) {
                    log.warn("验证码不存在或已过期，手机号: {}", phoneNumber);
                    return false;
                }
                
                boolean isValid = code.equals(savedCode);
                if (isValid) {
                    // 验证成功后删除验证码
                    redisTemplate.delete(REDIS_SMS_KEY_PREFIX + phoneNumber);
                    log.info("验证码验证成功，手机号: {}", phoneNumber);
                } else {
                    log.warn("验证码验证失败，手机号: {}, 输入验证码: {}, 存储验证码: {}", phoneNumber, code, savedCode);
                }
                
                return isValid;
            } catch (Exception redisException) {
                log.warn("Redis连接失败，在开发环境下使用固定验证码: {}", redisException.getMessage());
                // 在开发环境下，如果Redis不可用，使用固定验证码
                if (isDevelopment() && TEST_CODE.equals(code)) {
                    return true;
                }
                return false;
            }
        } catch (Exception e) {
            log.error("验证验证码失败，手机号: {}, 错误: {}", phoneNumber, e.getMessage(), e);
            throw new BusinessException("验证验证码失败，请稍后重试");
        }
    }

    private boolean isDevelopment() {
        return "dev".equals(activeProfile) || "test".equals(activeProfile);
    }

    private String generateRandomCode() {
        return String.format("%06d", (int) (Math.random() * 1000000));
    }
} 