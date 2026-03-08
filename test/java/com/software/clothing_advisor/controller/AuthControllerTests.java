package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.model.entity.User;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import com.software.clothing_advisor.response.ApiResponse;
import com.software.clothing_advisor.model.dto.*;
import com.software.clothing_advisor.service.SmssService;
import com.software.clothing_advisor.service.UserService;
import com.software.clothing_advisor.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTests {
    // ... existing code ...
    
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private SmssService smssService;

    @MockBean
    private JwtUtil jwtUtil;

    @Test
    void smsLogin_ValidRequest_ReturnsSuccess() throws Exception {

        SmsLoginRequest request = new SmsLoginRequest();
        when(smssService.verifySmsCode(anyString(), anyString())).thenReturn(true);



        mockMvc.perform(post("/api/auth/sms/login")
                .contentType("application/json")
                .content("{\"phoneNumber\":\"13812345678\",\"code\":\"123456\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void weixinLogin_ValidRequest_ReturnsSuccess() throws Exception {

        WxLoginRequest request = new WxLoginRequest();

        mockMvc.perform(post("/api/auth/weixin/login")
                .contentType("application/json")
                .content("{\"code\":\"wxcode\",\"nickname\":\"nickname\",\"avatarUrl\":\"avatar.jpg\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void sendCode_EmptyPhone_ReturnsError() throws Exception {
        mockMvc.perform(post("/api/auth/code/send")
                .contentType("application/json")
                .content("{\"phoneNumber\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.msg").value("手机号不能为空"));
    }

    @Test
    void sendCode_ValidPhone_SendsSms() throws Exception {
        doNothing().when(smssService).sendSmsCode(anyString());
        
        mockMvc.perform(post("/api/auth/code/send")
                .contentType("application/json")
                .content("{\"phoneNumber\":\"13812345678\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("验证码发送成功"));
    }

    @Test
    void checkToken_InvalidToken_ReturnsUnauthorized() throws Exception {
        when(jwtUtil.validateToken(anyString())).thenReturn(false);
        
        mockMvc.perform(get("/api/auth/check-token")
                .header("Authorization", "Bearer invalid_token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void checkToken_ValidToken_ReturnsUserInfo() throws Exception {
        User mockUser = new User();
        mockUser.setUserId(1L);
        mockUser.setNickname("testUser");
        
        when(jwtUtil.validateToken(anyString())).thenReturn(true);
        when(jwtUtil.getUserIdFromToken(anyString())).thenReturn(1L);
        when(userService.getUserById(anyLong())).thenReturn(mockUser);
        
        mockMvc.perform(get("/api/auth/check-token")
                .header("Authorization", "Bearer valid_token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("testUser"));
    }
}