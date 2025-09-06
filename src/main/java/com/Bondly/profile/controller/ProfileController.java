package com.Bondly.profile.controller;


import com.Bondly.profile.dto.ProfileDto;
import com.Bondly.profile.dto.UpdateProfileRequest;
import com.Bondly.profile.service.ProfileService;
import com.Bondly.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final UserRepository userRepository;

    @GetMapping("/me")
    public ResponseEntity<ProfileDto> getCurrentUserProfile() {
        ProfileDto profile = profileService.getCurrentUserProfile();
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ProfileDto> getUserProfile(@PathVariable Long userId) {
        ProfileDto profile = profileService.getProfile(userId);
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<ProfileDto> getUserProfileByUsername(@PathVariable String username) {
        ProfileDto profile = profileService.getProfileByUsername(username);
        return ResponseEntity.ok(profile);
    }

    @PutMapping
    public ResponseEntity<ProfileDto> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        ProfileDto updatedProfile = profileService.updateProfile(request);
        return ResponseEntity.ok(updatedProfile);
    }

    @GetMapping("/check-username/{username}")
    public ResponseEntity<Boolean> checkUsernameAvailability(@PathVariable String username) {
        boolean isAvailable = !userRepository.existsByEmail(username);
        return ResponseEntity.ok(isAvailable);
    }

    @PostMapping(value = "/picture", consumes = {"multipart/form-data"})
    public ResponseEntity<ProfileDto> updateProfilePicture(
            @RequestPart("file") MultipartFile file) throws IOException {
        ProfileDto updatedProfile = profileService.updateProfilePicture(file);
        return ResponseEntity.ok(updatedProfile);
    }

    @PostMapping(value = "/cover", consumes = {"multipart/form-data"})
    public ResponseEntity<ProfileDto> updateCoverPhoto(
            @RequestPart("file") MultipartFile file) throws IOException {
        ProfileDto updatedProfile = profileService.updateCoverPhoto(file);
        return ResponseEntity.ok(updatedProfile);
    }
}