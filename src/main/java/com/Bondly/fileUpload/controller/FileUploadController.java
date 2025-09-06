package com.Bondly.fileUpload.controller;

import com.Bondly.fileUpload.services.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileService fileService;

    @PostMapping
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String fileUrl = fileService.uploadFile(file);
            Map<String, String> response = new HashMap<>();
            response.put("message", "File uploaded successfully");
            response.put("fileUrl", fileUrl);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Validation error", "message", e.getMessage())
            );
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(
                    Map.of("error", "File upload failed", "message", e.getMessage())
            );
        }
    }

    @DeleteMapping
    public ResponseEntity<?> deleteFile(@RequestParam String fileUrl) {
        try {
            fileService.deleteFile(fileUrl);
            return ResponseEntity.ok(Map.of("message", "File deleted successfully"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(
                    Map.of("error", "File deletion failed", "message", e.getMessage())
            );
        }
    }
}