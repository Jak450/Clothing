package com.software.clothing_advisor.service.impl;

import com.software.clothing_advisor.exception.BusinessException;
import com.software.clothing_advisor.model.dto.PhotoResponse;
import com.software.clothing_advisor.model.entity.Photo;
import com.software.clothing_advisor.repository.PhotoRepository;
import com.software.clothing_advisor.repository.UserRepository;
import com.software.clothing_advisor.service.PhotoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.io.*;
import java.nio.file.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.core.io.FileSystemResource;
import java.net.URL;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PhotoServiceImpl implements PhotoService {

    @Value("${upload.path:uploads}")
    private String uploadPath;

    @Value("${generated.path:generatedImage}")
    private String generatedPath;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PhotoRepository photoRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public List<String> getUserPhotos(Long userId) {
        // 由于user表已无照片字段，直接返回空列表
        return Collections.emptyList();
    }

    // 上传用户全身照
    @Override
    public String uploadUserPhoto(Long userId, MultipartFile file) {
        String userDir = uploadPath + File.separator + "user_" + userId + File.separator + "userPhoto";
        return saveFileToDir(userDir, file);
    }

    // 上传衣服照
    @Override
    public String uploadClothPhoto(Long userId, MultipartFile file) {
        String clothDir = uploadPath + File.separator + "user_" + userId + File.separator + "clothPhoto";
        return saveFileToDir(clothDir, file);
    }

    // 保存文件到指定目录
    private String saveFileToDir(String dir, MultipartFile file) {
        File folder = new File(dir);
        if (!folder.exists()) folder.mkdirs();
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String filename = System.currentTimeMillis() + "." + extension;
        try {
            Path filePath = Paths.get(dir, filename);
            Files.copy(file.getInputStream(), filePath);
            // 返回相对路径
            return filePath.toString()
                    .replace("\\", "/")
                    .replaceFirst("^.*?user_", "/user_");
        } catch (IOException e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }

    // AI换衣
    @Override
    public String changeClothesWithAI(Long userId, String userPhotoUrl, String clothPhotoUrl) throws IOException {
        // 1. 上传用户全身照到ComfyUI
        String userPhotoFilename = uploadImageToComfyUI(userPhotoUrl);
        // 2. 上传衣服照到ComfyUI
        String clothPhotoFilename = uploadImageToComfyUI(clothPhotoUrl);
        // 3. 调用ComfyUI的prompt接口
        String promptId = callComfyUIPrompt(userPhotoFilename, clothPhotoFilename);
        // 4. 轮询history接口获取生成结果
        String generatedImageFilename = pollComfyUIHistory(promptId);
        // 5. 下载生成的图片并保存到generatedImage目录
        return saveGeneratedImage(userId, generatedImageFilename);
    }

    private String uploadImageToComfyUI(String imageUrl) {
        String comfyUIUploadUrl = "http://10.7.10.158:8188/upload/image";
        File imageFile = new File(uploadPath + imageUrl);
        if (!imageFile.exists()) {
            throw new BusinessException("图片文件不存在: " + imageUrl);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("image", new FileSystemResource(imageFile));
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(comfyUIUploadUrl, requestEntity, String.class);
        if (response.getStatusCode() != HttpStatus.OK) {
            throw new BusinessException("上传图片到ComfyUI失败: " + response.getStatusCode());
        }
        JSONObject result = JSONObject.parseObject(response.getBody());
        return result.getString("name");
    }

    private String callComfyUIPrompt(String userPhotoFilename, String clothPhotoFilename) throws IOException {
        String comfyUIPromptUrl = "http://10.7.10.158:8188/api/prompt";
        JSONObject promptJson = JSONObject.parseObject(new String(Files.readAllBytes(Paths.get("./comfyuiApi.json"))));
        promptJson.getJSONObject("prompt").getJSONObject("408").getJSONObject("inputs").put("image", userPhotoFilename);
        promptJson.getJSONObject("prompt").getJSONObject("417").getJSONObject("inputs").put("image", clothPhotoFilename);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> requestEntity = new HttpEntity<>(promptJson.toJSONString(), headers);
        ResponseEntity<String> response = restTemplate.postForEntity(comfyUIPromptUrl, requestEntity, String.class);
        if (response.getStatusCode() != HttpStatus.OK) {
            throw new BusinessException("调用ComfyUI prompt接口失败: " + response.getStatusCode());
        }
        JSONObject result = JSONObject.parseObject(response.getBody());
        return result.getString("prompt_id");
    }

    private String pollComfyUIHistory(String promptId) {
        String comfyUIHistoryUrl = "http://10.7.10.158:8188/history/" + promptId;
        int maxAttempts = 30;
        int attempt = 0;
        while (attempt < maxAttempts) {
            ResponseEntity<String> response = restTemplate.getForEntity(comfyUIHistoryUrl, String.class);
            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject result = JSONObject.parseObject(response.getBody());
                JSONObject promptObj = result.getJSONObject(promptId);
                if (promptObj != null) {
                    JSONObject statusObj = promptObj.getJSONObject("status");
                    String statusStr = statusObj != null ? statusObj.getString("status_str") : null;
                    if ("success".equals(statusStr)) {
                        JSONObject outputs = promptObj.getJSONObject("outputs");
                        JSONObject node416 = outputs != null ? outputs.getJSONObject("416") : null;
                        if (node416 != null && node416.getJSONArray("images") != null && !node416.getJSONArray("images").isEmpty()) {
                            return node416.getJSONArray("images").getJSONObject(0).getString("filename");
                        }
                    }
                }
            }
            try {
                Thread.sleep(8000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new BusinessException("轮询ComfyUI history接口被中断");
            }
            attempt++;
        }
        throw new BusinessException("轮询ComfyUI history接口超时");
    }

    private String saveGeneratedImage(Long userId, String filename) {
        String comfyUIViewUrl = "http://10.7.10.158:8188/api/view?filename=" + filename;
        String userDir = generatedPath + File.separator + "user_" + userId;
        File folder = new File(userDir);
        if (!folder.exists()) folder.mkdirs();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HH_mm_ss");
        String localFilename = sdf.format(new Date()) + ".png";
        Path filePath = Paths.get(userDir, localFilename);
        try (InputStream in = new URL(comfyUIViewUrl).openStream()) {
            Files.copy(in, filePath);
        } catch (IOException e) {
            throw new BusinessException("保存AI生成图片失败: " + e.getMessage());
        }
        String photoUrl = "http://192.168.1.211:9090/user_" + userId + "/" + localFilename;

        // 保存到数据库
        Photo photo = new Photo();
        photo.setUserId(userId);
        photo.setPhotoUrl(photoUrl);
        photo.setPhotoType("generated");
        photoRepository.save(photo);

        return photoUrl;
    }

    @Override
    public void toggleLike(Long userId, String photoUrl) {
        Photo photo = photoRepository.findByUserIdAndPhotoUrl(userId,photoUrl)
                .orElseThrow(() -> new BusinessException("图片不存在"));
        photo.setIsLiked(!photo.getIsLiked());
        photoRepository.save(photo);
    }

    @Override
    @Transactional
    public void deletePhoto(Long userId, String photoUrl) {
        // 1. 先删除文件

        String relativePath = photoUrl.replace("http://192.168.1.211:9090/", "");
        String userDir = generatedPath + File.separator + relativePath;
        Path filePath = Paths.get(userDir);
        
        try {
            if (!Files.deleteIfExists(filePath)) {
                throw new BusinessException("文件不存在或删除失败:" + filePath);
            }
        } catch (IOException e) {
            throw new BusinessException("文件删除失败: " + e.getMessage());
        }
        
        // 2. 再删除数据库记录
        photoRepository.deleteByUserIdAndPhotoUrl(userId, photoUrl);
    }

    @Override
    public List<PhotoResponse> getInspirationPhotos(Long userId) {
        return photoRepository.findByUserId(userId).stream()
                .map(photo -> new PhotoResponse(
                        photo.getId(),
                        photo.getUserId(),
                        photo.getPhotoUrl(),
                        photo.getIsLiked() != null ? photo.getIsLiked() : false,
                        photo.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<PhotoResponse> getLikedPhotos(Long userId) {
        return photoRepository.findByUserIdAndIsLiked(userId, true).stream()
                .map(photo -> new PhotoResponse(
                        photo.getId(),
                        photo.getUserId(),
                        photo.getPhotoUrl(),
                        true,
                        photo.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }
}