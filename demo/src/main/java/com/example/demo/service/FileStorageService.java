package com.example.demo.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.exception.FileUploadException;

import jakarta.annotation.PostConstruct;

@Service
public class FileStorageService {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.upload.max-size:10485760}")
    private long maxFileSize;

    @Value("${app.upload.allowed-extensions:pdf,docx,png,jpg,jpeg}")
    private String allowedExtensions;

    private List<String> allowedExtensionList;

    @PostConstruct
    public void init() {
        allowedExtensionList = Arrays.stream(allowedExtensions.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .toList();
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            throw new FileUploadException("Could not create upload directory", e);
        }
    }

    public String storeFile(MultipartFile file) {
        validateFile(file);

        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);
        String storedName = UUID.randomUUID() + "." + extension;
        Path targetPath = Paths.get(uploadDir).resolve(storedName);

        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return storedName;
        } catch (IOException e) {
            throw new FileUploadException("Failed to store file: " + originalName, e);
        }
    }

    public Path getFilePath(String fileName) {
        Path path = Paths.get(uploadDir).resolve(fileName);
        if (!Files.exists(path)) {
            throw new FileUploadException("File not found: " + fileName);
        }
        return path;
    }

    public void deleteFile(String fileName) {
        try {
            Files.deleteIfExists(Paths.get(uploadDir).resolve(fileName));
        } catch (IOException e) {
            throw new FileUploadException("Failed to delete file: " + fileName, e);
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileUploadException("File is empty");
        }
        if (file.getSize() > maxFileSize) {
            throw new FileUploadException("File size exceeds maximum allowed limit of 10MB");
        }

        String extension = getExtension(file.getOriginalFilename());
        if (!allowedExtensionList.contains(extension)) {
            throw new FileUploadException(
                    "File type not allowed. Allowed types: PDF, DOCX, PNG, JPG");
        }
    }

    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new FileUploadException("Invalid file name");
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }
}
