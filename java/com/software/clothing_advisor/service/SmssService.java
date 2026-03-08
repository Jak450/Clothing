package com.software.clothing_advisor.service;


import com.software.clothing_advisor.util.RedisCache;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sms.v20190711.models.SendSmsRequest;
import com.tencentcloudapi.sms.v20190711.models.SendSmsResponse;
import com.tencentcloudapi.sms.v20190711.SmsClient;
import io.micrometer.common.util.StringUtils;
import org.hibernate.service.spi.ServiceException;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;

// 如遇到 com.tencentcloudapi.sms.v20210111 包找不到，请先执行 mvn clean install -U 并确保 pom.xml 已添加 tencentcloud-sdk-java 及 tencentcloud-sdk-java-common 依赖。

@Service
public class SmssService {

    private static final Logger log = LoggerFactory.getLogger(SmssService.class);

    @Value("${tencent.sms.secretId}")
    private String secretId;

    @Value("${tencent.sms.secretKey}")
    private String secretKey;

    @Value("${tencent.sms.appId}")
    private String appId;

    @Value("${tencent.sms.signName}")
    private String signName;

    @Value("${tencent.sms.templateId}")
    private String templateId;

    @Autowired
    private RedisCache redisCache;

    /**
     * 发送短信验证码
     *
     * @param mobile 手机号
     */
    public void sendSmsCode(String mobile) {
        System.out.println("当前secretId=" + secretId);
        try {
            System.out.println("当前secretId=" + secretId);
            // 生成6位随机数字验证码
            String code = generateRandomCode(6);

            // 实例化一个认证对象
            Credential cred = new Credential(secretId, secretKey);

            // 实例化一个http选项，可选的，没有特殊需求可以跳过
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("sms.tencentcloudapi.com");

            // 实例化一个client选项，可选的，没有特殊需求可以跳过
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);

            // 实例化要请求产品的client对象
            SmsClient client = new SmsClient(cred, "ap-beijing", clientProfile);

            // 实例化一个请求对象，每个接口都会对应一个request对象
            SendSmsRequest req = new SendSmsRequest();
            String[] phoneNumberSet = {"+86" + mobile};
            req.setPhoneNumberSet(phoneNumberSet);
            req.setSmsSdkAppid(appId);
            req.setSign(signName);
            //req.setSignName(signName);
            req.setTemplateID(templateId);
            //req.setTemplateId(templateId);
            String[] templateParamSet = {code};
            req.setTemplateParamSet(templateParamSet);

            // 返回的resp是一个SendSmsResponse的实例，与请求对象对应
            SendSmsResponse resp = client.SendSms(req);
            System.out.println(resp);

            log.info("\n发送短信验证码成功，手机号：{}, 验证码：{}", mobile, code);

            // 将验证码保存到Redis缓存，设置5分钟过期
            String key = "sms:code:" + mobile;
            redisCache.setCacheObject(key, code, 5, TimeUnit.MINUTES);

        } catch (TencentCloudSDKException e) {
            log.error("发送短信验证码失败，手机号：{}, 错误：{}", mobile, e.getMessage());
            throw new ServiceException("短信发送失败：" + e.getMessage());
        }
    }

    /**
     * 验证短信验证码
     *
     * @param mobile 手机号
     * @param code 验证码
     * @return 是否验证通过
     */
    public boolean verifySmsCode(String mobile, String code) {
        if (StringUtils.isEmpty(mobile) || StringUtils.isEmpty(code)) {
            return false;
        }

        String key = "sms:code:" + mobile;
        String cacheCode = redisCache.getCacheObject(key);

        if (StringUtils.isEmpty(cacheCode)) {
            return false;
        }

        // 验证通过后删除验证码
        if (code.equals(cacheCode)) {
            //redisCache.deleteObject(key);
            return true;
        }

        return false;
    }

    /**
     * 生成指定长度的随机数字验证码
     *
     * @param length 长度
     * @return 随机数字字符串
     */
    private String generateRandomCode(int length) {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
