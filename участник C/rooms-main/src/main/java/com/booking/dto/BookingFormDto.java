package com.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** DTO формы создания бронирования — C передаёт в контроллер A. */
@Data
public class BookingFormDto {

    @NotNull(message = "Выберите комнату")
    private Long roomId;

    @NotNull(message = "Укажите время начала")
    @Future(message = "Время начала должно быть в будущем")
    private LocalDateTime startTime;

    @NotNull(message = "Укажите время окончания")
    @Future(message = "Время окончания должно быть в будущем")
    private LocalDateTime endTime;

    private String note;

    /** ID оборудования, добавленного пользователем динамически через JS. */
    private List<Long> equipmentIds;
}
