package com.software.clothing_advisor.controller;

import com.software.clothing_advisor.response.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class OotdControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testGetOotdList() throws Exception {
        mockMvc.perform(get("/api/ootd/list"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    public void testAddOotd() throws Exception {
        mockMvc.perform(post("/api/ootd/add")
               .param("userId", "1")
               .param("ootdImageUrl", "http://example.com/image.jpg"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    public void testLikeOotd() throws Exception {
        mockMvc.perform(post("/api/ootd/like")
               .param("userId", "1")
               .param("ootdId", "100"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    public void testGetFavoriteOotds() throws Exception {
        mockMvc.perform(get("/api/ootd/favorites")
               .param("userId", "1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.data").isArray());
    }
}