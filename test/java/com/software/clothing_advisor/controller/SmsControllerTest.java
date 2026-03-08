package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.response.ApiResponse;
import com.software.clothing_advisor.service.SmssService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class SmsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SmssService smssService;

    // 测试发送验证码成功
    @Test
    void testSendSmsCode_Success() throws Exception {
        String requestBody = "{\"phoneNumber\":\"13812345678\"}";

        mockMvc.perform(post("/api/sms/send")
               .contentType("application/json")
               .content(requestBody))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").value("验证码已发送"));
    }

    // 测试手机号格式错误
    @Test
    void testSendSmsCode_InvalidPhone() throws Exception {
        String requestBody = "{\"phoneNumber\":\"1234\"}";

        mockMvc.perform(post("/api/sms/send")
               .contentType("application/json")
               .content(requestBody))
               .andExpect(status().isBadRequest());
    }

    // 测试验证码正确
    @Test
    void testVerifyCode_Correct() throws Exception {
        String requestBody = "{\"phoneNumber\":\"13812345678\",\"code\":\"123456\"}";
        when(smssService.verifySmsCode(anyString(), anyString())).thenReturn(true);

        mockMvc.perform(post("/api/sms/verify")
               .contentType("application/json")
               .content(requestBody))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").value(true));
    }

    // 测试验证码错误
    @Test
    void testVerifyCode_Wrong() throws Exception {
        String requestBody = "{\"phoneNumber\":\"13812345678\",\"code\":\"000000\"}";
        when(smssService.verifySmsCode(anyString(), anyString())).thenReturn(false);

        mockMvc.perform(post("/api/sms/verify")
               .contentType("application/json")
               .content(requestBody))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").value(false));
    }
}