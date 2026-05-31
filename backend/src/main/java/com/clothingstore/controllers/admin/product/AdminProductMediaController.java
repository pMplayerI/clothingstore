package com.clothingstore.controllers.admin.product;


import com.clothingstore.dtos.admin.product.AdminProductMediaResponse;
import com.clothingstore.repositories.storage.ObjectStorage;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/products/media")
public class AdminProductMediaController {

    private final ObjectStorage objectStorage;

    public AdminProductMediaController(ObjectStorage objectStorage) {
        this.objectStorage = objectStorage;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AdminProductMediaResponse upload(@RequestParam("file") MultipartFile file) {
        String filename = file.getOriginalFilename() == null ? "image" : file.getOriginalFilename();
        String contentType = file.getContentType() == null ? "" : file.getContentType();
        if (!isImage(filename, contentType)) {
            throw new IllegalArgumentException("Only image files are supported");
        }

        String objectKey = "products/admin/" + UUID.randomUUID() + "-" + safeFilename(filename);
        try {
            String url = objectStorage.upload(file.getInputStream(), file.getSize(), objectKey, contentType);
            return new AdminProductMediaResponse(0L, objectKey, url, filename, 1);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read uploaded image", exception);
        }
    }

    private boolean isImage(String filename, String contentType) {
        String lowerName = filename.toLowerCase(Locale.ROOT);
        return contentType.startsWith("image/") && (
                lowerName.endsWith(".jpg") ||
                        lowerName.endsWith(".jpeg") ||
                        lowerName.endsWith(".png") ||
                        lowerName.endsWith(".webp")
        );
    }

    private String safeFilename(String filename) {
        return filename.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "-");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> badRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
