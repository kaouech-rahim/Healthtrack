package com.healthtrack.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_SIZE = 5 * 1024 * 1024L;

    public String saveAttestation(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        if (file.getSize() > MAX_SIZE) return null;

        String contentType = file.getContentType();
        if (contentType == null || !contentType.matches("image/(jpeg|jpg|png|gif)")) return null;

        String originalName = file.getOriginalFilename();
        if (originalName == null) return null;
        String ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
        if (!ext.matches("\\.(jpg|jpeg|png|gif)")) return null;

        String fileName = UUID.randomUUID() + ext;
        Path uploadsDir = Paths.get("uploads/attestations");
        Files.createDirectories(uploadsDir);
        Files.copy(file.getInputStream(), uploadsDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/attestations/" + fileName;
    }
}
