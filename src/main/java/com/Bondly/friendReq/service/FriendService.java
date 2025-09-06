package com.Bondly.friendReq.service;


import com.Bondly.exception.DuplicateResourceException;
import com.Bondly.exception.ResourceNotFoundException;
import com.Bondly.friendReq.dto.FriendDto;
import com.Bondly.friendReq.dto.FriendRequestDto;
import com.Bondly.friendReq.dto.SendFriendRequestRequest;
import com.Bondly.friendReq.model.FriendRequest;
import com.Bondly.friendReq.model.Friendship;
import com.Bondly.friendReq.repository.FriendRequestRepository;
import com.Bondly.friendReq.repository.FriendshipRepository;
import com.Bondly.user.model.User;
import com.Bondly.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class FriendService {

    private final FriendRequestRepository friendRequestRepository;
    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(FriendService.class);

    @Transactional
    public FriendRequestDto sendFriendRequest(SendFriendRequestRequest sendRequest) { // Renamed parameter
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User sender = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User receiver = userRepository.findById(sendRequest.getReceiverId()) // Use sendRequest here
                .orElseThrow(() -> new ResourceNotFoundException("Receiver user not found"));

        // Check if users are the same
        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("Cannot send friend request to yourself");
        }

        // Check if friendship already exists
        if (friendshipRepository.existsByUserIdAndFriendId(sender.getId(), receiver.getId())) {
            throw new DuplicateResourceException("Users are already friends");
        }

        // Check if pending request already exists
        Optional<FriendRequest> existingRequest = friendRequestRepository
                .findBySenderIdAndReceiverId(sender.getId(), receiver.getId());

        if (existingRequest.isPresent()) {
            FriendRequest friendRequest = existingRequest.get(); // Renamed variable here
            if (friendRequest.getStatus() == FriendRequest.Status.PENDING) {
                throw new DuplicateResourceException("Friend request already sent");
            } else {
                // Reactivate declined/cancelled request
                friendRequest.setStatus(FriendRequest.Status.PENDING);
                FriendRequest updatedRequest = friendRequestRepository.save(friendRequest);
                return new FriendRequestDto(updatedRequest);
            }
        }

        // Check if reverse request exists
        Optional<FriendRequest> reverseRequest = friendRequestRepository
                .findBySenderIdAndReceiverId(receiver.getId(), sender.getId());

        if (reverseRequest.isPresent() && reverseRequest.get().getStatus() == FriendRequest.Status.PENDING) {
            // Auto-accept if reverse request exists
            return acceptFriendRequest(reverseRequest.get().getId());
        }

        // Create new friend request
        FriendRequest newFriendRequest = new FriendRequest(); // Renamed variable for clarity
        newFriendRequest.setSender(sender);
        newFriendRequest.setReceiver(receiver);
        newFriendRequest.setStatus(FriendRequest.Status.PENDING);

        FriendRequest savedRequest = friendRequestRepository.save(newFriendRequest);
        return new FriendRequestDto(savedRequest);
    }

    @Transactional
    public FriendRequestDto acceptFriendRequest(Long requestId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        FriendRequest friendRequest = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        // Check if current user is the receiver
        if (!friendRequest.getReceiver().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only accept requests sent to you");
        }

        if (friendRequest.getStatus() != FriendRequest.Status.PENDING) {
            throw new RuntimeException("Friend request is not pending");
        }

        // Update request status
        friendRequest.setStatus(FriendRequest.Status.ACCEPTED);
        FriendRequest updatedRequest = friendRequestRepository.save(friendRequest);

        // Create friendship in both directions
        createFriendship(friendRequest.getSender(), friendRequest.getReceiver());
        createFriendship(friendRequest.getReceiver(), friendRequest.getSender());

        return new FriendRequestDto(updatedRequest);
    }

    private void createFriendship(User user1, User user2) {
        Friendship friendship = new Friendship();
        friendship.setUser(user1);
        friendship.setFriend(user2);
        friendshipRepository.save(friendship);
    }

    @Transactional
    public FriendRequestDto declineFriendRequest(Long requestId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        FriendRequest friendRequest = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        if (!friendRequest.getReceiver().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only decline requests sent to you");
        }

        friendRequest.setStatus(FriendRequest.Status.DECLINED);
        FriendRequest updatedRequest = friendRequestRepository.save(friendRequest);
        return new FriendRequestDto(updatedRequest);
    }

    @Transactional
    public void cancelFriendRequest(Long requestId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        FriendRequest friendRequest = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Friend request not found"));

        if (!friendRequest.getSender().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only cancel your own requests");
        }

        friendRequestRepository.delete(friendRequest);
    }

    public Page<FriendRequestDto> getPendingRequests(Pageable pageable) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return friendRequestRepository
                .findByReceiverIdAndStatus(currentUser.getId(), FriendRequest.Status.PENDING, pageable)
                .map(FriendRequestDto::new);
    }

    public Page<FriendRequestDto> getSentRequests(Pageable pageable) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return friendRequestRepository
                .findBySenderIdAndStatus(currentUser.getId(), FriendRequest.Status.PENDING, pageable)
                .map(FriendRequestDto::new);
    }

    public Page<FriendDto> getFriends(Pageable pageable) {

        log.info("Fetching friends with pageable: {}", pageable);

        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("Current user email: {}", email);

        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("User not found with email: {}", email);
                    return new ResourceNotFoundException("User not found");
                });

        log.info("Fetching friends for user ID: {}", currentUser.getId());

        try {
            Page<FriendDto> result = friendshipRepository.findFriendsByUserId(currentUser.getId(), pageable);
//            Page<FriendDto> result = friendshipRepository.findDistinctFriendsByUserId(currentUser.getId(), pageable);
            log.info("Found {} friends", result.getNumberOfElements());
            return result;
        } catch (Exception e) {
            log.error("Error in findFriendsByUserId: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    public void removeFriend(Long friendId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new ResourceNotFoundException("Friend not found"));

        // Remove friendship in both directions
        friendshipRepository.deleteByUserIdAndFriendId(currentUser.getId(), friendId);
        friendshipRepository.deleteByUserIdAndFriendId(friendId, currentUser.getId());

        // Update any related friend requests
        Optional<FriendRequest> request1 = friendRequestRepository
                .findBySenderIdAndReceiverId(currentUser.getId(), friendId);
        Optional<FriendRequest> request2 = friendRequestRepository
                .findBySenderIdAndReceiverId(friendId, currentUser.getId());

        request1.ifPresent(friendRequestRepository::delete);
        request2.ifPresent(friendRequestRepository::delete);
    }

    public Long getPendingRequestCount() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return friendRequestRepository.countPendingRequests(currentUser.getId());
    }

    public boolean areFriends(Long userId1, Long userId2) {
        return friendshipRepository.existsByUserIdAndFriendId(userId1, userId2) ||
                friendshipRepository.existsByUserIdAndFriendId(userId2, userId1);
    }
}