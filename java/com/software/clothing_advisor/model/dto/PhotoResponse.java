package com.software.clothing_advisor.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "图片响应")
public class PhotoResponse {
    
    @Schema(description = "图片ID", example = "1")
    private Long id;
    
    @Schema(description = "用户ID", example = "1")
    @JsonProperty("userId")
    private Long userId;
    
    @Schema(description = "图片URL", example = "http://example.com/image.jpg")
    private String photoUrl;
    
    @Schema(description = "是否喜欢", example = "false")
    private Boolean isLiked;
    
    @Schema(description = "创建时间", example = "2023-01-01T12:00:00")
    private LocalDateTime createdAt;
}