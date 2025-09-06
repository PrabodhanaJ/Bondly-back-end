package com.Bondly.friendReq.controller;

import com.Bondly.exception.ResourceNotFoundException;
import com.Bondly.friendReq.dto.FriendDto;
import com.Bondly.friendReq.dto.FriendRequestDto;
import com.Bondly.friendReq.dto.SendFriendRequestRequest;
import com.Bondly.friendReq.service.FriendService;
import com.Bondly.pagination.dto.PagedResponse;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendController {

    private final FriendService friendService;
    private final UserRepository userRepository;

    @PostMapping("/requests")
    public ResponseEntity<FriendRequestDto> sendFriendRequest(
            @Valid @RequestBody SendFriendRequestRequest request) {

        FriendRequestDto friendRequestDto = friendService.sendFriendRequest(request);
        return ResponseEntity.ok(friendRequestDto);
    }

    @PostMapping("/requests/{requestId}/accept")
    public ResponseEntity<FriendRequestDto> acceptFriendRequest(@PathVariable Long requestId) {
        FriendRequestDto friendRequestDto = friendService.acceptFriendRequest(requestId);
        return ResponseEntity.ok(friendRequestDto);
    }

    @PostMapping("/requests/{requestId}/decline")
    public ResponseEntity<FriendRequestDto> declineFriendRequest(@PathVariable Long requestId) {
        FriendRequestDto friendRequestDto = friendService.declineFriendRequest(requestId);
        return ResponseEntity.ok(friendRequestDto);
    }

    @DeleteMapping("/requests/{requestId}")
    public ResponseEntity<Void> cancelFriendRequest(@PathVariable Long requestId) {
        friendService.cancelFriendRequest(requestId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/requests/pending")
    public ResponseEntity<PagedResponse<FriendRequestDto>> getPendingRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<FriendRequestDto> requests = friendService.getPendingRequests(pageable);
        return ResponseEntity.ok(new PagedResponse<>(requests));
    }

    @GetMapping("/requests/sent")
    public ResponseEntity<PagedResponse<FriendRequestDto>> getSentRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<FriendRequestDto> requests = friendService.getSentRequests(pageable);
        return ResponseEntity.ok(new PagedResponse<>(requests));
    }

//    @GetMapping
//    public ResponseEntity<PagedResponse<FriendDto>> getFriends(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "20") int size) {
//
//        Pageable pageable = PageRequest.of(page, size, Sort.by("friendshipCreatedAt").descending());
//        Page<FriendDto> friends = friendService.getFriends(pageable);
//        return ResponseEntity.ok(new PagedResponse<>(friends));
//    }
    @GetMapping
    public ResponseEntity<PagedResponse<FriendDto>> getFriends(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        // Change "friendshipCreatedAt" to "createdAt" - the actual field name
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<FriendDto> friends = friendService.getFriends(pageable);
        return ResponseEntity.ok(new PagedResponse<>(friends));
    }

    @DeleteMapping("/{friendId}")
    public ResponseEntity<Void> removeFriend(@PathVariable Long friendId) {
        friendService.removeFriend(friendId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/requests/count")
    public ResponseEntity<Long> getPendingRequestCount() {
        Long count = friendService.getPendingRequestCount();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/check/{friendId}")
    public ResponseEntity<Boolean> checkFriendship(@PathVariable Long friendId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean areFriends = friendService.areFriends(currentUser.getId(), friendId);
        return ResponseEntity.ok(areFriends);
    }
}