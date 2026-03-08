package com.software.clothing_advisor.service;

import com.software.clothing_advisor.model.dto.PhotoResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

public interface PhotoService {
    /**
     * 获取用户的所有照片
     * @param userId 用户ID
     * @return 照片URL列表
     */
    List<String> getUserPhotos(Long userId);

    /**
     * 删除照片
     * @param userId 用户ID
     * @param photoUrl 照片URL
     */
    @Transactional
    void deletePhoto(Long userId, String photoUrl);

    /**
     * 上传照片
     * @param userId 用户ID
     * @param file 用户照片文件
     */
    String uploadUserPhoto(Long userId, MultipartFile file);
    
    /**
     * 上传衣服照片
     * @param userId 用户ID
     * @param file 衣服照片文件
     */
    String uploadClothPhoto(Long userId, MultipartFile file);
    
    /**
     * 上传照片并返回生成后图片的url
     * @param userId 用户ID
     * @param userPhotoUrl 用户照片URL
     * @param clothPhotoUrl 衣服照片URL
     * @return 生成后照片URL
     */
    String changeClothesWithAI(Long userId, String userPhotoUrl, String clothPhotoUrl) throws IOException;

    /**
     * 切换图片喜欢状态
     * @param userId 用户ID
     * @param photoUrl 图片URL
     */
    void toggleLike(Long userId, String photoUrl);

    /**
     * 获取用户灵感箱图片
     * @param userId 用户ID
     * @return 图片响应列表
     */
    List<PhotoResponse> getInspirationPhotos(Long userId);

    /**
     * 获取用户所有喜欢的图片
     * @param userId 用户ID
     * @return 喜欢的图片列表
     */
    List<PhotoResponse> getLikedPhotos(Long userId);
}