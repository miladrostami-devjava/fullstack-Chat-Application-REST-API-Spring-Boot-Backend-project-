package com.onlinechat.storage;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LocalFileStorageService implements FileStorageService {

    @Value("${attachment.storage.location:uploads}")
    private String storageRoot;

    private Path rootPath;

    @PostConstruct
    public void init() {
        this.rootPath = Paths.get(storageRoot).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootPath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create root storage directory", e);
        }
    }

    @Override
    public String saveFile(MultipartFile file, String subFolder) {
        try {
            String original = StringUtils.cleanPath(file.getOriginalFilename());
            String ext = "";
            int i = original.lastIndexOf('.');
            if (i > -1) ext = original.substring(i);

            String clean = original.replaceAll("[^a-zA-Z0-9\\.\\-\\_]", "_");
            String storedName = UUID.randomUUID().toString() + "_" + clean;

            Path folder = (subFolder == null || subFolder.isBlank()) ? rootPath : rootPath.resolve(subFolder);
            Files.createDirectories(folder);

            Path target = folder.resolve(storedName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            // return relative path (relative to root), e.g. chat/{roomId}/uuid_name.ext
            Path relative = rootPath.relativize(target);
            return relative.toString().replace('\\', '/');
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    @Override
    public Resource loadAsResource(String storagePath) {
        try {
            Path file = rootPath.resolve(storagePath).normalize();
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) return resource;
            throw new FileNotFoundException("File not found: " + storagePath);
        } catch (MalformedURLException | FileNotFoundException e) {
            throw new RuntimeException("Could not read file: " + storagePath, e);
        }
    }

    @Override
    public void deleteFile(String storagePath) {
        try {
            Path file = rootPath.resolve(storagePath).normalize();
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete file: " + storagePath, e);
        }
    }
}
