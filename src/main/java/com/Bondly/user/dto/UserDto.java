package com.Bondly.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDateTime dateOfBirth;
    private String profilePictureUrl;
    private String coverPhotoUrl;
    private LocalDateTime createdAt;
    private Boolean isActive;
}