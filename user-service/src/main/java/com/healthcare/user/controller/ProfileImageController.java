package com.healthcare.user.controller;

import com.healthcare.user.service.ProfileImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileImageController {
    private final ProfileImageService profileImageService;

    @PostMapping("/upload-image")
    public ResponseEntity<Map<String, Object>> upload(
            @RequestHeader("X-User-Email") String email,
            @RequestParam("profilePicture") MultipartFile file) throws IOException {
        String imageUrl = profileImageService.upload(email, file);
        return ResponseEntity.ok(Map.of("success", true,
                "message", "Profile picture uploaded successfully", "imageUrl", imageUrl));
    }

    @DeleteMapping("/delete-image")
    public ResponseEntity<Map<String, Object>> delete(
            @RequestHeader("X-User-Email") String email) throws IOException {
        profileImageService.delete(email);
        return ResponseEntity.ok(Map.of("success", true, "message", "Profile picture deleted successfully"));
    }
}
