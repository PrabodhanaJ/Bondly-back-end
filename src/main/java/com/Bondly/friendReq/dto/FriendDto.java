package com.Bondly.friendReq.dto;

import com.Bondly.user.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
//@AllArgsConstructor
public class FriendDto {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String profilePicture;
    private LocalDateTime friendshipCreatedAt;

    // Constructor for the repository query
    public FriendDto(Long id, String firstName, String lastName, String email,
                     String profilePicture, LocalDateTime friendshipCreatedAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.profilePicture = profilePicture;
        this.friendshipCreatedAt = friendshipCreatedAt;
    }
}