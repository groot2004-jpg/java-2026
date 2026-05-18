package com.example.testbookingsystem.service;

import com.example.testbookingsystem.entity.Review;
import com.example.testbookingsystem.entity.Room;
import com.example.testbookingsystem.entity.User;
import com.example.testbookingsystem.repository.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewService.class);
    private final ReviewRepository reviewRepository;

    public ReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<Review> getReviewsByRoom(Long roomId) {
        log.info("Запрос отзывов для комнаты {}", roomId);
        return reviewRepository.findByRoomId(roomId);
    }

    public List<Review> getReviewsByUser(Long userId) {
        log.info("Запрос отзывов пользователя {}", userId);
        return reviewRepository.findByUserId(userId);
    }

    public Review createReview(String text, int rating, User user, Room room) {
        log.info("Создание отзыва: user={}, room={}, rating={}",
                user.getUsername(), room.getId(), rating);

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Рейтинг должен быть от 1 до 5");
        }

        Review review = new Review();
        review.setText(text);
        review.setRating(rating);
        review.setUser(user);
        review.setRoom(room);

        return reviewRepository.save(review);
    }
}
