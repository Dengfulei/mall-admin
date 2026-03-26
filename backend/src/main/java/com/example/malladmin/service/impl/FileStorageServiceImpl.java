package com.example.malladmin.service.impl;

import com.example.malladmin.exception.BusinessException;
import com.example.malladmin.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageServiceImpl implements FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException("文件大小不能超过 5MB");
        }
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = getExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("仅支持 jpg、jpeg、png、webp、gif 格式");
        }
        try {
            Path dateDir = Paths.get(uploadDir, LocalDate.now().toString());
            Files.createDirectories(dateDir);
            String filename = UUID.randomUUID() + "." + extension;
            Files.copy(file.getInputStream(), dateDir.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + LocalDate.now() + "/" + filename;
        } catch (IOException ex) {
            throw new BusinessException("文件保存失败");
        }
    }

    private String getExtension(String name) {
        int index = name.lastIndexOf('.');
        if (index < 0 || index == name.length() - 1) {
            throw new BusinessException("文件后缀不合法");
        }
        return name.substring(index + 1).toLowerCase();
    }
}
