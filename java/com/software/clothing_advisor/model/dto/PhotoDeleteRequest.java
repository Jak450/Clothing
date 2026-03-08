package com.software.clothing_advisor.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "删除图片请求")
public class PhotoDeleteRequest {
    
    @Schema(description = "用户ID", example = "1", required = true)
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @Schema(description = "图片URL", example = "http://example.com/image.jpg", required = true)
    @NotBlank(message = "图片URL不能为空")
    private String photoUrl;
}