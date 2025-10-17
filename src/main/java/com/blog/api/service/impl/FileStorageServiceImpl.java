package com.blog.api.service.impl;

import com.blog.api.exception.BadRequestException;
import com.blog.api.service.interfaces.FileStorageService;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final Cloudinary cloudinary;

    @Override
    public String storeFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Failed to store empty file.");
        }

        try {
            Map<String, Object> uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());
            String secureUrl = (String) uploadResult.get("secure_url");
            log.info("File uploaded successfully to Cloudinary. URL: {}", secureUrl);
            return secureUrl;
        } catch (IOException e) {
            log.error("Could not store file {}. Error: {}", file.getOriginalFilename(), e.getMessage());
            throw new BadRequestException("Could not store file " + file.getOriginalFilename() + ". Please try again!", e);
        }
    }
}
