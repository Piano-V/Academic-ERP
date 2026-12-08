package com.erp.placement_portal.service;

import com.erp.placement_portal.exception.BadRequestException;
import com.erp.placement_portal.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class CvStorageService {

    private final Path uploadRoot;

    public CvStorageService(@Value("${app.upload.cv-dir}") String cvDir) {
        this.uploadRoot = Paths.get(cvDir).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file, Integer studentId, Integer placementId) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please upload a CV file.");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".pdf")) {
            throw new BadRequestException("CV must be a PDF file.");
        }

        if (!hasPdfHeader(file)) {
            throw new BadRequestException("Uploaded file is not a valid PDF document.");
        }

        String storedName = "cv_s" + studentId + "_p" + placementId + "_"
            + UUID.randomUUID().toString().substring(0, 8) + ".pdf";

        try {
            Files.createDirectories(uploadRoot);
            Path destination = uploadRoot.resolve(storedName).normalize();
            if (!destination.startsWith(uploadRoot)) {
                throw new BadRequestException("Invalid CV file path.");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return storedName;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store CV file.", ex);
        }
    }

    public Resource loadAsResource(String storedFileName) {
        Path filePath = uploadRoot.resolve(Paths.get(storedFileName).getFileName()).normalize();
        if (!filePath.startsWith(uploadRoot) || !Files.exists(filePath)) {
            throw new ResourceNotFoundException("CV file not found.");
        }
        try {
            return new UrlResource(filePath.toUri());
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("CV file not found.");
        }
    }

    public void deleteQuietly(String storedFileName) {
        if (storedFileName == null || storedFileName.isBlank()) {
            return;
        }
        Path filePath = uploadRoot.resolve(Paths.get(storedFileName).getFileName()).normalize();
        if (filePath.startsWith(uploadRoot)) {
            try {
                Files.deleteIfExists(filePath);
            } catch (IOException ignored) {
            }
        }
    }

    private boolean hasPdfHeader(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(4);
            return header.length == 4 && "%PDF".equals(new String(header, StandardCharsets.US_ASCII));
        } catch (IOException ex) {
            return false;
        }
    }
}
