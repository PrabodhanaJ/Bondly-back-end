package com.Bondly.userSearch.service;

import com.Bondly.pagination.dto.PagedResponse;
import com.Bondly.profile.dto.ProfileDto;
import com.Bondly.profile.service.ProfileService;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserSearchService {

    private final UserRepository userRepository;
    private final ProfileService profileService;

    public PagedResponse<ProfileDto> searchUsers(String query, Pageable pageable) {
        Page<User> users = userRepository.searchUsers(query, pageable);
        return new PagedResponse<>(users.map(user -> {
            int postCount = 0; // We can optimize this later if needed
            int friendCount = 0;
            boolean isOwnProfile = false;
            boolean areFriends = false;

            return new ProfileDto(user, postCount, friendCount, isOwnProfile, areFriends);
        }));
    }
}