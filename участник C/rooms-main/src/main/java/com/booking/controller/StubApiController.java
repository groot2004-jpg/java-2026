package com.booking.controller;

import com.booking.dto.AvailabilityResponse;
import com.booking.dto.ReviewDto;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * STUB REST контроллер — заглушка для разработки C.
 * Участник A заменит /api/rooms/{id}/available реальной проверкой.
 * Участник B заменит /api/reviews реальным сервисом + логированием.
 * После интеграции этот класс удалить.
 */
@RestController
@RequestMapping("/api")
public class StubApiController {

    /**
     * STUB: участник A реализует через BookingService.isAvailable(roomId, start, end).
     * GET /api/rooms/{id}/available?start=2024-06-01T10:00&end=2024-06-01T12:00
     */
    @GetMapping("/rooms/{id}/available")
    public ResponseEntity<AvailabilityResponse> checkAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {

        // STUB: всегда возвращает "свободно" с одним занятым слотом для демонстрации flatpickr
        AvailabilityResponse response = new AvailabilityResponse(
                true,
                "Комната свободна в указанный период",
                List.of(
                        new AvailabilityResponse.OccupiedSlot(
                                LocalDateTime.now().plusDays(2).withHour(10).withMinute(0),
                                LocalDateTime.now().plusDays(2).withHour(12).withMinute(0)
                        )
                )
        );
        return ResponseEntity.ok(response);
    }

    /**
     * STUB: участник B реализует GET /api/reviews/room/{id} с SLF4J логированием.
     */
    @GetMapping("/reviews/room/{roomId}")
    public ResponseEntity<List<ReviewDto>> getReviewsByRoom(@PathVariable Long roomId) {
        ReviewDto r1 = new ReviewDto();
        r1.setId(1L); r1.setRoomId(roomId); r1.setUsername("Иван П.");
        r1.setRating(5); r1.setComment("Отличный зал, всё оборудование работает!");
        r1.setCreatedAt(LocalDateTime.now().minusDays(3));

        ReviewDto r2 = new ReviewDto();
        r2.setId(2L); r2.setRoomId(roomId); r2.setUsername("Мария К.");
        r2.setRating(4); r2.setComment("Хорошая комната, немного шумно снаружи.");
        r2.setCreatedAt(LocalDateTime.now().minusDays(1));

        return ResponseEntity.ok(List.of(r1, r2));
    }

    /**
     * STUB: участник B реализует POST /api/reviews с валидацией и логированием.
     */
    @PostMapping("/reviews")
    public ResponseEntity<ReviewDto> createReview(@RequestBody ReviewDto reviewDto) {
        // STUB: B сохранит в БД и вернёт сохранённый объект
        reviewDto.setId(99L);
        reviewDto.setUsername("Текущий пользователь");
        reviewDto.setCreatedAt(LocalDateTime.now());
        return ResponseEntity.ok(reviewDto);
    }
}
