package vn.iotstar.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.config.StorageProperties;
import vn.iotstar.exception.NotFoundException;
import vn.iotstar.exception.StorageException;

@Service
public class FileSystemStorageServiceImpl implements IStorageService {
    private final Path rootLocation;

    public FileSystemStorageServiceImpl(StorageProperties properties) {
        rootLocation = Paths.get(properties.getLocation()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new StorageException("Could not create the uploads directory", e);
        }
    }

    @Override
    public String getStorageFilename(MultipartFile file) {
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        int dot = original.lastIndexOf('.');
        String extension = dot >= 0 ? original.substring(dot + 1).replaceAll("[^A-Za-z0-9]", "") : "";
        return UUID.randomUUID() + (extension.isBlank() ? "" : "." + extension.toLowerCase());
    }

    @Override
    public void store(MultipartFile file, String storeFilename) {
        if (file == null || file.isEmpty()) {
            throw new StorageException("The uploaded file is empty", new IllegalArgumentException("empty file"));
        }
        try (InputStream input = file.getInputStream()) {
            Files.copy(input, resolveSafe(storeFilename), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Could not save the uploaded file", e);
        }
    }

    @Override
    public Resource loadAsResource(String filename) {
        Path file = resolveSafe(filename);
        try {
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) return resource;
        } catch (IOException e) {
            throw new NotFoundException("Image not found");
        }
        throw new NotFoundException("Image not found");
    }

    @Override
    public void delete(String filename) {
        if (filename == null || filename.isBlank()) return;
        try {
            Files.deleteIfExists(resolveSafe(filename));
        } catch (IOException e) {
            throw new StorageException("Could not delete the stored file", e);
        }
    }

    private Path resolveSafe(String filename) {
        if (filename == null || filename.isBlank()) throw new NotFoundException("Image not found");
        Path relative = Paths.get(filename).normalize();
        Path target = rootLocation.resolve(relative).normalize();
        if (relative.isAbsolute() || !target.startsWith(rootLocation) || filename.contains("..")) {
            throw new StorageException("Invalid stored filename", new IllegalArgumentException("invalid filename"));
        }
        return target;
    }
}
