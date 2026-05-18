package com.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Ответ AJAX-запроса на проверку доступности комнаты.
 * Участник A реализует endpoint GET /api/rooms/{id}/available?start=...&end=...
 * и возвращает этот объект.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {

    /** true — комната свободна в указанный период */
    private boolean available;

    /** Человекочитаемое сообщение для UI */
    private String message;

    /** Список уже занятых слотов — передаётся в flatpickr для визуализации */
    private List<OccupiedSlot> occupiedSlots;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OccupiedSlot {
        private LocalDateTime start;
        private LocalDateTime end;
    }
}
