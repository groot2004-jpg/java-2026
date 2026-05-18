package com.example.testbookingsystem.controller;

import com.example.testbookingsystem.entity.Review;
import com.example.testbookingsystem.entity.Room;
import com.example.testbookingsystem.entity.User;
import com.example.testbookingsystem.service.ReviewService;
import com.example.testbookingsystem.service.UserService;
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

    public ReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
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
        log.info("POST /api/reviews — создание отзыва пользователем {}",
                userDetails.getUsername());
        log.debug("Тело запроса: {}", body);

        try {
            String text = (String) body.get("text");
            int rating = (int) body.get("rating");
            Long roomId = Long.valueOf(body.get("roomId").toString());

            log.debug("Параметры: text='{}', rating={}, roomId={}", text, rating, roomId);

            User user = userService.findByUsername(userDetails.getUsername());

            Room room = new Room();
            room.setId(roomId);
            room.setName("Комната " + roomId);

            Review review = reviewService.createReview(text, rating, user, room);
            log.info("Отзыв успешно создан: id={}", review.getId());

            return ResponseEntity.ok(review);

        } catch (Exception e) {
            log.error("Ошибка создания отзыва: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
