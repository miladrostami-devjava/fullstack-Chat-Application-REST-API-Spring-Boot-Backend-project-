package com.onlinechat.storage;


import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    /**
     * Save file and return storagePath (relative path under root, e.g. "chat/{roomId}/uuid_filename.ext")
     */
    String saveFile(MultipartFile file, String subFolder);

    Resource loadAsResource(String storagePath);

    void deleteFile(String storagePath);
}
