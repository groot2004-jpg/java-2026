package com.meetingroom.booking_system.review.repository;

import com.meetingroom.booking_system.review.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByRoomId(Long roomId);
    List<Review> findByUserId(Long userId);
}
