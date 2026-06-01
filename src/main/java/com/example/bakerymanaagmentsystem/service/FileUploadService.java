package com.example.bakerymanaagmentsystem.service;

import com.example.bakerymanaagmentsystem.util.FileUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class FileUploadService {

    public String uploadFile(String folderName, Long entityId, MultipartFile file){
        if (file == null || file.isEmpty()) {
            return null;
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            }

            if (!extension.matches("\\.(jpg|jpeg|png|pdf)")) {
                throw new RuntimeException("Invalid file type. Only JPG, PNG, and PDF are allowed.");
            }

            // --- THE FIX ---
            // 1. Convert to lowercase for server/URL safety
            String safeFolderName = folderName.toLowerCase();

            // 2. Use safeFolderName instead of hardcoding "product"
            String directoryPath = FileUtil.getApplicationPath(safeFolderName, entityId);
            File directory = new File(directoryPath);

            if (!directory.exists()) {
                directory.mkdirs();
            }

            SimpleDateFormat sdf = new SimpleDateFormat("MMddyyHHmmss");
            String date = sdf.format(new Date());
            String uniqueName = date + "_" + UUID.randomUUID().toString() + extension;

            Path targetLocation = Paths.get(directoryPath + uniqueName);

            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // 3. Return the exact matching safe path
            return safeFolderName + "/" + entityId + "/" + uniqueName;

        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + file.getOriginalFilename() + ". Please try again!", ex);
        }
    }

    public List<String> uploadMultipleFiles(String folderName, Long entityId, List<MultipartFile> files) {
        List<String> uploadedFilePaths = new ArrayList<>();

        if (files == null || files.isEmpty()) {
            return uploadedFilePaths;
        }

        for (MultipartFile file : files) {
            if (!file.isEmpty()) {
                try {
                    // Passes the folderName dynamically (e.g., "product", "gallery")
                    String savedPath = uploadFile(folderName, entityId, file);
                    if (savedPath != null) {
                        uploadedFilePaths.add(savedPath);
                    }
                } catch (RuntimeException e) {
                    System.err.println("Failed to upload file: " + file.getOriginalFilename() + " - " + e.getMessage());
                }
            }
        }
        return uploadedFilePaths;
    }
}
