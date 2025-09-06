package com.Bondly.fileUpload.services;


import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FileService {

    private final Cloudinary cloudinary;

    public String uploadFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // Validate file type
        String contentType = file.getContentType();
        if (contentType == null ||
                (!contentType.startsWith("image/") && !contentType.startsWith("video/"))) {
            throw new IllegalArgumentException("Only image and video files are allowed");
        }

        // Validate file size
        if (file.getSize() > 10 * 1024 * 1024) { // 10MB limit
            throw new IllegalArgumentException("File size must be less than 10MB");
        }

        Map uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap("resource_type", "auto"));

        return (String) uploadResult.get("secure_url");
    }

    public void deleteFile(String fileUrl) throws IOException {
        // Extract public ID from Cloudinary URL
        String publicId = extractPublicIdFromUrl(fileUrl);
        if (publicId != null) {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
        }
    }

    private String extractPublicIdFromUrl(String url) {
        try {
            // Cloudinary URL format: https://res.cloudinary.com/cloudname/image/upload/v1234567/public_id.jpg
            String[] parts = url.split("/upload/");
            if (parts.length > 1) {
                String path = parts[1];
                // Remove version if present
                if (path.startsWith("v")) {
                    int slashIndex = path.indexOf("/");
                    if (slashIndex != -1) {
                        path = path.substring(slashIndex + 1);
                    }
                }
                // Remove file extension
                int dotIndex = path.lastIndexOf(".");
                if (dotIndex != -1) {
                    path = path.substring(0, dotIndex);
                }
                return path;
            }
        } catch (Exception e) {
            // If we can't extract public ID, just return null
        }
        return null;
    }
}