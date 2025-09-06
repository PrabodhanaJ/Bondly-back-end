package com.Bondly.profile.dto;


import com.Bondly.user.model.User;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ProfileDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate dateOfBirth;
    private String profilePictureUrl;
    private String coverPhotoUrl;
    private LocalDateTime createdAt;
    private int postCount;
    private int friendCount;
    private boolean isOwnProfile;
    private boolean areFriends;

    public ProfileDto(User user, int postCount, int friendCount, boolean isOwnProfile, boolean areFriends) {
        this.id = user.getId();
        this.firstName = user.getFirstName();
        this.lastName = user.getLastName();
        this.email = isOwnProfile ? user.getEmail() : null; // Only show email for own profile
        this.dateOfBirth = isOwnProfile ? user.getDateOfBirth() : null; // Only show DOB for own profile
        this.profilePictureUrl = user.getProfilePictureUrl();
        this.coverPhotoUrl = user.getCoverPhotoUrl();
        this.createdAt = user.getCreatedAt();
        this.postCount = postCount;
        this.friendCount = friendCount;
        this.isOwnProfile = isOwnProfile;
        this.areFriends = areFriends;
    }
}