package com.booking.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * Параметры фильтрации комнат из формы поиска.
 * Участник A реализует CriteriaBuilder запрос по этим полям.
 */
@Data
public class RoomFilterDto {

    private Integer minCapacity;

    private Boolean hasProjector;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime startTime;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime endTime;
}
