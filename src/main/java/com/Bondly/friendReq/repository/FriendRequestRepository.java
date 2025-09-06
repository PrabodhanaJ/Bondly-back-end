package com.Bondly.friendReq.repository;

import com.Bondly.friendReq.model.FriendRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {
    Optional<FriendRequest> findBySenderIdAndReceiverId(Long senderId, Long receiverId);

    Page<FriendRequest> findByReceiverIdAndStatus(Long receiverId, FriendRequest.Status status, Pageable pageable);

    Page<FriendRequest> findBySenderIdAndStatus(Long senderId, FriendRequest.Status status, Pageable pageable);

    List<FriendRequest> findBySenderIdOrReceiverId(Long userId1, Long userId2);

    boolean existsBySenderIdAndReceiverIdAndStatus(Long senderId, Long receiverId, FriendRequest.Status status);

    @Query("SELECT COUNT(fr) FROM FriendRequest fr WHERE fr.receiver.id = :userId AND fr.status = 'PENDING'")
    Long countPendingRequests(@Param("userId") Long userId);
}