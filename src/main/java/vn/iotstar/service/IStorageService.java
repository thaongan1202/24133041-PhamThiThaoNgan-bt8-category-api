package vn.iotstar.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface IStorageService {
    void store(MultipartFile file, String storeFilename);
    Resource loadAsResource(String filename);
    String getStorageFilename(MultipartFile file);
    void delete(String filename);
}
