package com.booking.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO для REST API отзывов.
 * Участник B реализует /api/reviews и /api/reviews/room/{id}.
 * C использует этот DTO в JS fetch-запросах.
 */
@Data
public class ReviewDto {

    private Long id;

    @NotNull(message = "Укажите комнату")
    private Long roomId;

    private String username;

    @NotNull(message = "Укажите оценку")
    @Min(value = 1, message = "Минимальная оценка — 1")
    @Max(value = 5, message = "Максимальная оценка — 5")
    private Integer rating;

    @NotBlank(message = "Напишите отзыв")
    @Size(max = 1000, message = "Отзыв не может быть длиннее 1000 символов")
    private String comment;

    private LocalDateTime createdAt;
}
