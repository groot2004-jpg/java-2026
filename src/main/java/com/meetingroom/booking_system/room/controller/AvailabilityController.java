package com.meetingroom.booking_system.room.controller;

import com.meetingroom.booking_system.booking.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class AvailabilityController {

    private static final Logger log = LoggerFactory.getLogger(AvailabilityController.class);

    private final BookingService bookingService;

    public AvailabilityController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/{id}/available")
    public Map<String, Object> isAvailable(@PathVariable Long id,
                                           @RequestParam(name = "startTime", required = false) String startTimeParam,
                                           @RequestParam(name = "start", required = false) String startParam,
                                           @RequestParam(name = "endTime", required = false) String endTimeParam,
                                           @RequestParam(name = "end", required = false) String endParam) {
        String startStr = startTimeParam != null ? startTimeParam : startParam;
        String endStr = endTimeParam != null ? endTimeParam : endParam;
        log.debug("GET /api/rooms/{}/available?start={}&end={}", id, startStr, endStr);
        if (startStr == null || endStr == null) {
            return Map.of("available", false, "message", "Missing start or end parameter");
        }
        LocalDateTime start = LocalDateTime.parse(startStr);
        LocalDateTime end = LocalDateTime.parse(endStr);
        boolean available = bookingService.isAvailable(id, start, end);
        return Map.of("available", available, "occupiedSlots", List.of());
    }
}
