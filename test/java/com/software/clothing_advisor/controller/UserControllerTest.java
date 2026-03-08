package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.model.dto.UserInfoResponse;
import com.software.clothing_advisor.response.ApiResponse;
import com.software.clothing_advisor.service.UserService;
import com.software.clothing_advisor.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    // 测试获取手机号
    @Test
    void testGetPhoneNumber_Success() throws Exception {
        when(userService.getPhoneNumber(anyString())).thenReturn("13812345678");
        
        mockMvc.perform(post("/api/user/phone")
               .contentType("application/json")
               .content("{ \"code\": \"test_code\" }"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").value("13812345678"));
    }

    // 测试获取用户信息
    @Test
    void testGetUserInfo_Success() throws Exception {
        UserInfoResponse mockResponse = new UserInfoResponse();
        when(userService.getUserInfo(anyLong())).thenReturn(mockResponse);

        mockMvc.perform(post("/api/user/info")
               .contentType("application/json")
               .content("{ \"userId\": 1 }"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data.nickname").value("test"));
    }

    // 测试JWT验证
    @Test
    void testGetProfile_InvalidToken() throws Exception {
        when(jwtUtil.validateToken(anyString())).thenReturn(false);

        mockMvc.perform(post("/api/user/profile")
               .header("Authorization", "Bearer invalid_token"))
               .andExpect(status().isUnauthorized());
    }

    // 测试文件上传
    @Test
    void testUploadAvatar_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", 
            "test.jpg", 
            "image/jpeg", 
            "test content".getBytes()
        );

        when(userService.uploadAvatar(anyLong(), any())).thenReturn("http://example.com/avatar.jpg");

        mockMvc.perform(multipart("/api/user/uploadAvatar")
               .file(file)
               .param("userId", "{ \"userId\": 1 }"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isString());
    }

    // 测试参数校验
    @Test
    void testUpdateUserInfo_Validation() throws Exception {
        mockMvc.perform(post("/api/user/update")
               .contentType("application/json")
               .content("{}"))
               .andExpect(status().isBadRequest());
    }
}