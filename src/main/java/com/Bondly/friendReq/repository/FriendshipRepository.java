package com.Bondly.friendReq.repository;

import com.Bondly.friendReq.dto.FriendDto;
import com.Bondly.friendReq.model.Friendship;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    Optional<Friendship> findByUserIdAndFriendId(Long userId, Long friendId);

    Page<Friendship> findByUserId(Long userId, Pageable pageable);

    Page<Friendship> findByFriendId(Long friendId, Pageable pageable);

    @Query("SELECT f FROM Friendship f WHERE f.user.id = :userId OR f.friend.id = :userId")
    Page<Friendship> findAllFriends(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT f.friend.id FROM Friendship f WHERE f.user.id = :userId " +
            "UNION SELECT f.user.id FROM Friendship f WHERE f.friend.id = :userId")
    List<Long> findFriendIdsByUserId(@Param("userId") Long userId);

    boolean existsByUserIdAndFriendId(Long userId, Long friendId);

    void deleteByUserIdAndFriendId(Long userId, Long friendId);

    @Query("SELECT new com.Bondly.friendReq.dto.FriendDto(" + // Update this package path
            "CASE WHEN f.user.id = :userId THEN f.friend.id ELSE f.user.id END, " +
            "CASE WHEN f.user.id = :userId THEN f.friend.firstName ELSE f.user.firstName END, " +
            "CASE WHEN f.user.id = :userId THEN f.friend.lastName ELSE f.user.lastName END, " +
            "CASE WHEN f.user.id = :userId THEN f.friend.email ELSE f.user.email END, " +
            "CASE WHEN f.user.id = :userId THEN f.friend.profilePictureUrl ELSE f.user.profilePictureUrl END, " +
            "f.createdAt) " +
            "FROM Friendship f " +
            "WHERE f.user.id = :userId OR f.friend.id = :userId")
    Page<FriendDto> findFriendsByUserId(@Param("userId") Long userId, Pageable pageable);

//    @Query("SELECT f FROM Friendship f WHERE f.user.id = :userId OR f.friend.id = :userId")
//    Page<Friendship> findFriendsByUserId(@Param("userId") Long userId, Pageable pageable);

}