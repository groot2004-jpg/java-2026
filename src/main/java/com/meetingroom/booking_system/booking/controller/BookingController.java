package com.meetingroom.booking_system.booking.controller;

import com.meetingroom.booking_system.booking.dto.BookingFormDto;
import com.meetingroom.booking_system.booking.entity.Booking;
import com.meetingroom.booking_system.booking.service.BookingService;
import com.meetingroom.booking_system.equipment.repository.EquipmentRepository;
import com.meetingroom.booking_system.exception.BookingConflictException;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import com.meetingroom.booking_system.room.service.RoomService;
import com.meetingroom.booking_system.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    private final BookingService bookingService;
    private final RoomService roomService;
    private final RoomRepository roomRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserService userService;

    public BookingController(BookingService bookingService, RoomService roomService,
                             RoomRepository roomRepository, EquipmentRepository equipmentRepository,
                             UserService userService) {
        this.bookingService = bookingService;
        this.roomService = roomService;
        this.roomRepository = roomRepository;
        this.equipmentRepository = equipmentRepository;
        this.userService = userService;
    }

    @GetMapping("/new")
    public String newBookingForm(@RequestParam(required = false) Long roomId, Model model) {
        log.debug("GET /bookings/new?roomId={}", roomId);
        BookingFormDto form = new BookingFormDto();
        form.setRoomId(roomId);
        model.addAttribute("bookingForm", form);
        if (roomId != null) {
            try {
                model.addAttribute("room", roomService.findById(roomId));
            } catch (Exception e) {
                log.warn("Room not found for id={}", roomId);
            }
        }
        model.addAttribute("allRooms", roomRepository.findAll());
        model.addAttribute("allEquipment", equipmentRepository.findAll());
        return "bookings/create";
    }

    @PostMapping
    public String createBooking(@ModelAttribute("bookingForm") BookingFormDto form,
                                Model model,
                                RedirectAttributes redirectAttributes,
                                @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Received booking request for roomId={}, startTime={}, endTime={}",
                form.getRoomId(), form.getStartTime(), form.getEndTime());
        try {
            Long userId = userService.findByUsername(userDetails.getUsername()).getId();
            LocalDateTime start = LocalDateTime.parse(form.getStartTime());
            LocalDateTime end = LocalDateTime.parse(form.getEndTime());
            Booking booking = bookingService.createBooking(form.getRoomId(), userId, start, end);
            if (form.getNote() != null && !form.getNote().isBlank()) {
                booking.setNote(form.getNote());
            }
            log.info("Booking created with id={}", booking.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Бронирование успешно создано!");
            return "redirect:/bookings/my";
        } catch (BookingConflictException | IllegalArgumentException ex) {
            log.warn("Failed to create booking for roomId={}: {}", form.getRoomId(), ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            if (form.getRoomId() != null) {
                return "redirect:/rooms/" + form.getRoomId();
            }
            return "redirect:/rooms";
        }
    }

    @GetMapping("/my")
    public String myBookings(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             Model model,
                             @AuthenticationPrincipal UserDetails userDetails) {
        log.debug("Fetching bookings page={}, size={}", page, size);
        Long userId = userService.findByUsername(userDetails.getUsername()).getId();
        Pageable pageable = PageRequest.of(page, size, Sort.by("startTime").descending());
        Page<Booking> bookingsPage = bookingService.getMyBookings(userId, pageable);
        model.addAttribute("bookingsPage", bookingsPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookingsPage.getTotalPages());
        return "bookings/list";
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id,
                                RedirectAttributes redirectAttributes,
                                @AuthenticationPrincipal UserDetails userDetails) {
        log.info("Received cancel request for bookingId={}", id);
        try {
            Long userId = userService.findByUsername(userDetails.getUsername()).getId();
            bookingService.cancelBooking(id, userId);
            log.info("Booking id={} cancelled", id);
            redirectAttributes.addFlashAttribute("successMessage", "Бронирование отменено.");
        } catch (IllegalStateException ex) {
            log.warn("Failed to cancel booking id={}: {}", id, ex.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/bookings/my";
    }
}
