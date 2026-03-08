package com.software.clothing_advisor.service.impl;

import com.software.clothing_advisor.model.entity.User;
import com.software.clothing_advisor.exception.BusinessException;
import com.software.clothing_advisor.model.dto.LoginResponse;
import com.software.clothing_advisor.model.dto.UserInfoResponse;
import com.software.clothing_advisor.repository.UserRepository;
import com.software.clothing_advisor.service.SmssService;
import com.software.clothing_advisor.service.UserService;
import com.software.clothing_advisor.util.JwtUtil;
import com.alibaba.fastjson2.JSONObject;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${weixin.appid}")
    private String appId;

    @Value("${weixin.secret}")
    private String secret;

    @Autowired
    private SmssService smssService;

    @Override
    public LoginResponse loginByPhone(String phoneNumber) {
        User user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setPhoneNumber(phoneNumber);
                    newUser.setNickname("用户" + phoneNumber.substring(7));
                    return userRepository.save(newUser);
                });

        String token = jwtUtil.generateToken(user.getUserId());

        return LoginResponse.builder()
                .userId(user.getUserId())
                .access_token(token)
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatar())
                .build();
    }

    @Override
    public LoginResponse loginByWeixin(String code, String nickname, String avatarUrl) {
        System.out.println("开始微信登录流程，code: " + code);
        WxSession wxSession = getWxSession(code);
        String openId = wxSession.getOpenid();
        String sessionKey = wxSession.getSession_key();
        
        // 先查找是否存在该openId的用户
        User user = userRepository.findByOpenId(openId)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setOpenId(openId);
                    newUser.setNickname(nickname != null ? nickname : "微信用户");
                    newUser.setAvatar(avatarUrl);
                    return userRepository.save(newUser);
                });
        
        String token = jwtUtil.generateToken(user.getUserId());
        
        return LoginResponse.builder()
                .userId(user.getUserId())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatar())
                .access_token(token)
                .openid(openId)
                .sessionKey(sessionKey)
                .build();
    }

    private WxSession getWxSession(String code) {
        String url = String.format(
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
            appId, secret, code
        );
        System.out.println("请求微信API的URL: " + url);
        RestTemplate restTemplate = new RestTemplate();
        try {
            String respStr = restTemplate.getForObject(url, String.class);
            System.out.println("微信API返回: " + respStr);
            JSONObject json = JSONObject.parseObject(respStr);
            
            if (json.containsKey("errcode") && json.getIntValue("errcode") != 0) {
                throw new BusinessException("微信登录失败: " + json.getString("errmsg"));
            }
            
            if (json.containsKey("openid") && json.containsKey("session_key")) {
                WxSession wxSession = new WxSession();
                wxSession.setOpenid(json.getString("openid"));
                wxSession.setSession_key(json.getString("session_key"));
                return wxSession;
            }
            throw new BusinessException("获取openId/session_key失败: 返回数据格式错误");
        } catch (Exception e) {
            System.out.println("微信登录异常: " + e.getMessage());
            throw new BusinessException("微信登录失败: " + e.getMessage());
        }
    }

    @Override
    public String getPhoneNumber(String code) {
        // 获取手机号
        String url = String.format(
            "https://api.weixin.qq.com/wxa/business/getuserphonenumber?access_token=%s",
            getAccessToken()
        );

        JSONObject requestBody = new JSONObject();
        requestBody.put("code", code);

        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestBody, String.class);
            JSONObject result = JSONObject.parseObject(response.getBody());
            
            if (result.getIntValue("errcode") == 0) {
                JSONObject phoneInfo = result.getJSONObject("phone_info");
                return phoneInfo.getString("phoneNumber");
            }
            
            throw new BusinessException("获取手机号失败: " + result.getString("errmsg"));
        } catch (Exception e) {
            throw new BusinessException("获取手机号失败: " + e.getMessage());
        }
    }

    private String getAccessToken() {
        String url = String.format(
            "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=%s&secret=%s",
            appId, secret
        );
        
        RestTemplate restTemplate = new RestTemplate();
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JSONObject result = JSONObject.parseObject(response.getBody());
            
            if (result.containsKey("access_token")) {
                return result.getString("access_token");
            }
            
            throw new BusinessException("获取access_token失败: " + result.getString("errmsg"));
        } catch (Exception e) {
            throw new BusinessException("获取access_token失败: " + e.getMessage());
        }
    }

    @Override
    public void updateUserInfo(Long userId, String nickname, Integer age, String gender) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (nickname != null && !nickname.isEmpty()) {
            user.setNickname(nickname);
        }
        if (age != null) {
            user.setAge(age);
        }
        if (gender != null && !gender.isEmpty()) {
            user.setGender(gender);
        }
        userRepository.save(user);
    }

    @Override
    public UserInfoResponse getUserInfo(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        UserInfoResponse resp = new UserInfoResponse();
        resp.setUserId(user.getUserId());
        resp.setNickname(user.getNickname());
        resp.setAvatarUrl(user.getAvatar());
        resp.setAge(user.getAge());
        resp.setGender(user.getGender());
        return resp;
    }

    @Override
    public LoginResponse loginBySms(String phone, String code) {
        // 验证短信验证码
        if (!smssService.verifySmsCode(phone, code)) {
            throw new BusinessException("验证码错误或已过期");
        }
        
        User user = userRepository.findByPhoneNumber(phone)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setPhoneNumber(phone);
                    return userRepository.save(newUser);
                });
        
        String token = jwtUtil.generateToken(user.getUserId());
        return LoginResponse.builder()
                .userId(user.getUserId())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatar())
                .access_token(token)
                .build();
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        // 创建用户专属头像目录
        String avatarDir = "uploads/user_" + userId + "/avatar";
        File folder = new File(avatarDir);
        if (!folder.exists()) folder.mkdirs();
    
        // 生成带时间戳的文件名
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HH_mm_ss");
        String filename = sdf.format(new Date()) + ".png";
    
        try {
            // 保存文件到本地
            Path filePath = Paths.get(avatarDir, filename);
            Files.copy(file.getInputStream(), filePath);

            String avatarUrl = "http://192.168.1.211:9090/user_" + userId + "/avatar/" + filename;
        
            // 更新数据库中的头像URL
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException("用户不存在"));
            user.setAvatar(avatarUrl);
            userRepository.save(user);
        
            return avatarUrl;
        } catch (IOException e) {
            throw new BusinessException("头像上传失败: " + e.getMessage());
        }
    }

    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    @Data
    private static class WxSession {
        private String openid;
        private String session_key;
    }
} 