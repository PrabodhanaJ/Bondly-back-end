package com.Bondly.profile.service;

import com.Bondly.exception.ResourceNotFoundException;
import com.Bondly.fileUpload.services.FileService;
import com.Bondly.friendReq.repository.FriendshipRepository;
import com.Bondly.friendReq.service.FriendService;
import com.Bondly.post.repository.PostRepository;
import com.Bondly.profile.dto.ProfileDto;
import com.Bondly.profile.dto.UpdateProfileRequest;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final FriendshipRepository friendshipRepository;
    private final FriendService friendService;
    private final FileService fileService ;

    public ProfileDto getProfile(Long userId) {
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        User profileUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Use the correct method name - findByUserId instead of findPostsByUserId
        int postCount = postRepository.findByUserId(userId).size();
        int friendCount = friendshipRepository.findFriendIdsByUserId(userId).size();

        boolean isOwnProfile = currentUser.getId().equals(userId);
        boolean areFriends = isOwnProfile || friendService.areFriends(currentUser.getId(), userId);

        return new ProfileDto(profileUser, postCount, friendCount, isOwnProfile, areFriends);
    }

    public ProfileDto getCurrentUserProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        int postCount = postRepository.findByUserId(currentUser.getId()).size();
        int friendCount = friendshipRepository.findFriendIdsByUserId(currentUser.getId()).size();

        return new ProfileDto(currentUser, postCount, friendCount, true, true);
    }

    @Transactional
    public ProfileDto updateProfile(UpdateProfileRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.updateProfile(request);
        User updatedUser = userRepository.save(user);

        int postCount = postRepository.findByUserId(user.getId()).size();
        int friendCount = friendshipRepository.findFriendIdsByUserId(user.getId()).size();

        return new ProfileDto(updatedUser, postCount, friendCount, true, true);
    }

    public ProfileDto getProfileByUsername(String username) {
        String currentUserEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        User profileUser = userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        int postCount = postRepository.findByUserId(profileUser.getId()).size();
        int friendCount = friendshipRepository.findFriendIdsByUserId(profileUser.getId()).size();

        boolean isOwnProfile = currentUser.getId().equals(profileUser.getId());
        boolean areFriends = isOwnProfile || friendService.areFriends(currentUser.getId(), profileUser.getId());

        return new ProfileDto(profileUser, postCount, friendCount, isOwnProfile, areFriends);
    }

    @Transactional
    public ProfileDto updateProfilePicture(MultipartFile file) throws IOException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String fileUrl = fileService.uploadFile(file);
        user.setProfilePictureUrl(fileUrl);
        User updatedUser = userRepository.save(user);

        return buildProfileDto(updatedUser);
    }

    @Transactional
    public ProfileDto updateCoverPhoto(MultipartFile file) throws IOException {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String fileUrl = fileService.uploadFile(file);
        user.setCoverPhotoUrl(fileUrl);
        User updatedUser = userRepository.save(user);

        return buildProfileDto(updatedUser);
    }

    private ProfileDto buildProfileDto(User user) {
        int postCount = postRepository.findByUserId(user.getId()).size();
        int friendCount = friendshipRepository.findFriendIdsByUserId(user.getId()).size();
        return new ProfileDto(user, postCount, friendCount, true, true);
    }
}
