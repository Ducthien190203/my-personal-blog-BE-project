package com.blog.api.service.impl;

import com.blog.api.config.AppProperties;
import com.blog.api.exception.BadRequestException;
import com.blog.api.service.interfaces.FileStorageService;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Service
@Slf4j
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {

    private final AppProperties appProperties;
    private Path fileStorageLocation;
    private final List<String> allowedImageExtensions = Arrays.asList("jpg", "jpeg", "png", "gif");
    private final long maxFileSize = 5 * 1024 * 1024; // 5MB

    @PostConstruct
    public void init() {
        this.fileStorageLocation = Paths.get(appProperties.getUpload().getUploadDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            log.error("Could not create the directory where the uploaded files will be stored: {}", this.fileStorageLocation, ex);
            throw new BadRequestException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @Override
    public String storeFile(MultipartFile file) {
        String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));

        if (file.isEmpty()) {
            throw new BadRequestException("Failed to store empty file " + originalFileName);
        }

        if (file.getSize() > maxFileSize) {
            throw new BadRequestException("File size exceeds the limit of 5MB: " + originalFileName);
        }

        String fileExtension = getFileExtension(originalFileName);
        if (!allowedImageExtensions.contains(fileExtension.toLowerCase())) {
            throw new BadRequestException("Invalid file type. Only JPG, JPEG, PNG, GIF are allowed: " + originalFileName);
        }

        String fileName = UUID.randomUUID().toString() + "." + fileExtension;
        Path targetLocation = null; // Declare outside try block

        try {
            targetLocation = this.fileStorageLocation.resolve(fileName); // Assign value inside try
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            log.info("File stored successfully: {}", fileName);
            
            return ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/images/")
                    .path(fileName)
                    .toUriString();
        } catch (IOException ex) {
            log.error("Could not store file {}. Target location: {}", originalFileName, targetLocation, ex);
            throw new BadRequestException("Could not store file " + originalFileName + ". Please try again!", ex);
        }
    }

    private String getFileExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            return fileName.substring(dotIndex + 1);
        }
        return "";
    }
}