package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.response.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PhotoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private MockMultipartFile createMockFile(String name) {
        return new MockMultipartFile(
            "file",
            name,
            "image/jpeg",
            "test content".getBytes()
        );
    }

    // 获取用户照片列表
    @Test
    void testGetUserPhotos() throws Exception {
        mockMvc.perform(post("/api/photos/list")
               .contentType("application/json")
               .content("{ \"userId\": 1 }"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isArray());
    }

    // 获取灵感箱图片
    @Test
    void testGetInspirationPhotos() throws Exception {
        mockMvc.perform(post("/api/photos/inspiration")
               .param("userId", "{ \"userId\": 1 }"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isArray());
    }

    // 获取喜欢的图片
    @Test
    void testGetLikedPhotos() throws Exception {
        mockMvc.perform(post("/api/photos/liked")
               .param("userId", "{ \"userId\": 1 }"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isArray());
    }

    // 删除图片
    @Test
    void testDeletePhoto() throws Exception {
        mockMvc.perform(delete("/api/photos/delete")
               .contentType("application/json")
               .content("{ \"userId\":1, \"photoUrl\":\"test.jpg\" }"))
               .andExpect(status().isOk());
    }

    // 切换喜欢状态
    @Test
    void testToggleLike() throws Exception {
        mockMvc.perform(post("/api/photos/toggleLike")
               .contentType("application/json")
               .content("{ \"userId\":1, \"photoUrl\":\"test.jpg\" }"))
               .andExpect(status().isOk());
    }

    // 上传用户全身照
    @Test
    void testUploadUserPhoto() throws Exception {
        MockMultipartFile file = createMockFile("user.jpg");
        mockMvc.perform(multipart("/api/photos/uploadUserPhoto")
               .file(file)
               .param("data", "{ \"userId\": 1 }"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isString());
    }

    // 上传衣服照
    @Test
    void testUploadClothPhoto() throws Exception {
        MockMultipartFile file = createMockFile("cloth.jpg");
        mockMvc.perform(multipart("/api/photos/uploadClothPhoto")
               .file(file)
               .param("data", "{ \"userId\": 1 }"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isString());
    }

    // AI换衣
    @Test
    void testChangeClothes() throws Exception {
        String requestBody = "{\"userId\":1,\"userPhotoUrl\":\"user.jpg\",\"clothPhotoUrl\":\"cloth.jpg\"}";
        mockMvc.perform(post("/api/photos/changeClothes")
               .contentType("application/json")
               .content(requestBody))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isString());
    }
}