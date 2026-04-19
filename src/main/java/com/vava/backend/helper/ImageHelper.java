package com.vava.backend.helper;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ImageHelper {

    @Value("${upload.dir}")
    private String uploadDir;

    @Value("${upload.url}")
    private String uploadUrl;

    private static final List<String> ALLOWED_TYPES =
            List.of("jpg", "jpeg", "png", "webp");

    private static final String DEFAULT_IMAGE = "default.png";

    public String saveImage(MultipartFile image) {

        if (image == null || image.isEmpty()) {
            return getDefaultImage();
        }

        String extension = getImageExtension(image.getOriginalFilename());

        if (!ALLOWED_TYPES.contains(extension.toLowerCase())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid image format. Allowed formats: " + String.join(", ", ALLOWED_TYPES)
            );
        }

        try (InputStream inputStream = image.getInputStream()) {

            Path uploadPath = getUploadDir();

            String fileName = UUID.randomUUID() + "." + extension;

            Path filePath = uploadPath.resolve(fileName);

            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);

            return uploadUrl + "/" + fileName;

        } catch (IOException e) {
            throw new RuntimeException("Failed to save image", e);
        }
    }

    public String replaceImage(String oldImagePath, MultipartFile newImage) {
        deleteImage(oldImagePath);
        return saveImage(newImage);
    }

    public void deleteImage(String imagePath) {

        if (imagePath == null || imagePath.contains(DEFAULT_IMAGE)) {
            return;
        }

        try {

            String fileName = imagePath.substring(imagePath.lastIndexOf("/") + 1);

            Path filePath = Paths.get(uploadDir).resolve(fileName);

            Files.deleteIfExists(filePath);

        } catch (IOException e) {
            throw new RuntimeException("Failed to delete image", e);
        }
    }

    public String getDefaultImage() {
        return uploadUrl + "/" + DEFAULT_IMAGE;
    }

    private Path getUploadDir() throws IOException {

        Path path = Paths.get(uploadDir);

        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }

        return path;
    }

    private String getImageExtension(String imageName) {

        if (imageName == null || !imageName.contains(".")) {
            throw new RuntimeException("Invalid image name");
        }

        return imageName.substring(imageName.lastIndexOf('.') + 1);
    }
}