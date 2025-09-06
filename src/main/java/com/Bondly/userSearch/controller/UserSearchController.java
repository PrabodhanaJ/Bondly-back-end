package com.Bondly.userSearch.controller;


import com.Bondly.pagination.dto.PagedResponse;
import com.Bondly.profile.dto.ProfileDto;
import com.Bondly.userSearch.service.UserSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserSearchController {

    private final UserSearchService userSearchService;

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<ProfileDto>> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("firstName", "lastName"));
        PagedResponse<ProfileDto> results = userSearchService.searchUsers(query, pageable);
        return ResponseEntity.ok(results);
    }
}