package com.vumundzuku.services;

import com.vumundzuku.exception.FileUploadException;
import com.vumundzuku.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService(@Value("${app.file-upload-dir:./uploads}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new FileUploadException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    private Path resolveSafePath(String subDirectory, String fileName) {
        Path targetDir = StringUtils.hasText(subDirectory)
                ? this.fileStorageLocation.resolve(subDirectory).normalize()
                : this.fileStorageLocation;

        if (!targetDir.startsWith(this.fileStorageLocation)) {
            throw new FileUploadException("Invalid storage sub-directory path: " + subDirectory);
        }

        if (fileName == null) {
            return targetDir;
        }

        Path resolvedFile = targetDir.resolve(fileName).normalize();
        if (!resolvedFile.startsWith(targetDir)) {
            throw new FileUploadException("Invalid file path: " + fileName);
        }

        return resolvedFile;
    }

    public String storeFile(MultipartFile file, String subDirectory) {

        String originalFilename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename(), "Filename must not be null"));

        try {
            if (originalFilename.contains("..")) {
                throw new FileUploadException("Filename contains invalid path sequence: " + originalFilename);
            }

            String extension = "";
            int i = originalFilename.lastIndexOf('.');
            if (i >= 0) {
                extension = originalFilename.substring(i);
            }

            String storedFileName = UUID.randomUUID().toString() + extension;

            Path targetDirectory = resolveSafePath(subDirectory, null);
            Files.createDirectories(targetDirectory);

            Path targetFilePath = resolveSafePath(subDirectory, storedFileName);
            Files.copy(file.getInputStream(), targetFilePath, StandardCopyOption.REPLACE_EXISTING);

            return storedFileName;
        } catch (IOException ex) {
            throw new FileUploadException("Could not store file " + originalFilename + ". Please try again.", ex);
        }
    }

    public Resource loadFileAsResource(String fileName, String subDirectory) {

        try {
            Path filePath = resolveSafePath(subDirectory, fileName);
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File not found: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Resource not found: " + fileName);
        }
    }

    public void deleteFile(String fileName, String subDirectory) {

        try {
            Path filePath = resolveSafePath(subDirectory, fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            log.error("Error deleting file: {}", fileName, ex);
        }
    }
}
