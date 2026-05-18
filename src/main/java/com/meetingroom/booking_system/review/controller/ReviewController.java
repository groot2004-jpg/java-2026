package com.meetingroom.booking_system.review.controller;

import com.meetingroom.booking_system.review.entity.Review;
import com.meetingroom.booking_system.review.service.ReviewService;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import com.meetingroom.booking_system.user.entity.User;
import com.meetingroom.booking_system.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private static final Logger log = LoggerFactory.getLogger(ReviewController.class);

    private final ReviewService reviewService;
    private final UserService userService;
    private final RoomRepository roomRepository;

    public ReviewController(ReviewService reviewService, UserService userService,
                            RoomRepository roomRepository) {
        this.reviewService = reviewService;
        this.userService = userService;
        this.roomRepository = roomRepository;
    }

    @GetMapping("/room/{roomId}")
    public List<Review> getReviewsByRoom(@PathVariable Long roomId) {
        log.info("GET /api/reviews/room/{} — запрос отзывов", roomId);
        List<Review> reviews = reviewService.getReviewsByRoom(roomId);
        log.debug("Найдено {} отзывов для комнаты {}", reviews.size(), roomId);
        return reviews;
    }

    @PostMapping
    public ResponseEntity<?> createReview(@RequestBody Map<String, Object> body,
                                          @AuthenticationPrincipal UserDetails userDetails) {
        log.info("POST /api/reviews — создание отзыва пользователем {}", userDetails.getUsername());

        try {
            String text = (String) body.get("text");
            int rating = (int) body.get("rating");
            Long roomId = Long.valueOf(body.get("roomId").toString());

            User user = userService.findByUsername(userDetails.getUsername());
            Room room = roomRepository.findById(roomId)
                    .orElseThrow(() -> new IllegalArgumentException("Комната не найдена: " + roomId));

            Review review = reviewService.createReview(text, rating, user, room);
            log.info("Отзыв успешно создан: id={}", review.getId());

            return ResponseEntity.ok(review);

        } catch (Exception e) {
            log.error("Ошибка создания отзыва: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
