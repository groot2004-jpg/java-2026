package com.booking.controller;

import com.booking.dto.BookingFormDto;
import com.booking.model.Booking;
import com.booking.model.Equipment;
import com.booking.model.Room;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Контроллер бронирования — зона ответственности C (view layer).
 * Бизнес-логику (проверку пересечений, сохранение) реализует участник A.
 */
@Controller
@RequestMapping("/bookings")
public class BookingViewController {

    // ---- участник A подключит BookingService ----

    /** GET /bookings/new?roomId=1 — форма создания бронирования */
    @GetMapping("/new")
    public String newBookingForm(@RequestParam(required = false) Long roomId, Model model) {
        BookingFormDto form = new BookingFormDto();
        form.setRoomId(roomId);
        model.addAttribute("bookingForm", form);

        // STUB: A заменит на roomService.findById(roomId) и equipmentService.findAll()
        if (roomId != null) {
            model.addAttribute("room", stubRoom(roomId));
        }
        model.addAttribute("allRooms", stubRooms());
        model.addAttribute("allEquipment", stubEquipment());
        return "bookings/create";
    }

    /**
     * POST /bookings — создание бронирования.
     * PRG-паттерн: после успеха редирект, а не рендер напрямую.
     */
    @PostMapping
    public String createBooking(@Valid @ModelAttribute("bookingForm") BookingFormDto form,
                                BindingResult result,
                                Model model,
                                RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            model.addAttribute("allRooms", stubRooms());
            model.addAttribute("allEquipment", stubEquipment());
            if (form.getRoomId() != null) {
                model.addAttribute("room", stubRoom(form.getRoomId()));
            }
            return "bookings/create";
        }

        // STUB: A реализует bookingService.create(form, currentUser)
        // и выбросит исключение если время занято

        redirectAttrs.addFlashAttribute("successMessage", "Бронирование успешно создано!");
        return "redirect:/bookings/my";
    }

    /**
     * GET /bookings/my — список бронирований текущего пользователя с пагинацией.
     * Участник A реализует bookingService.findByUser(user, pageable).
     */
    @GetMapping("/my")
    public String myBookings(@PageableDefault(size = 5, sort = "startTime") Pageable pageable,
                             Model model) {
        // STUB: A заменит на реальный вызов сервиса
        Page<Booking> bookings = stubBookingPage(pageable);
        model.addAttribute("bookingsPage", bookings);
        return "bookings/list";
    }

    /**
     * POST /bookings/{id}/cancel — отмена бронирования.
     * Участник A реализует bookingService.cancel(id, currentUser).
     */
    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        // STUB: A реализует бизнес-правило (можно ли отменить)
        redirectAttrs.addFlashAttribute("successMessage", "Бронирование отменено.");
        return "redirect:/bookings/my";
    }

    // ---- STUB данные ----

    private List<Room> stubRooms() {
        Room r1 = new Room(); r1.setId(1L); r1.setName("Конференц-зал Alpha");
        r1.setCapacity(10); r1.setHasProjector(true); r1.setPricePerHour(new BigDecimal("1500"));

        Room r2 = new Room(); r2.setId(2L); r2.setName("Переговорная Beta");
        r2.setCapacity(6); r2.setHasProjector(false); r2.setPricePerHour(new BigDecimal("800"));

        return List.of(r1, r2);
    }

    private Room stubRoom(Long id) {
        Room r = new Room(); r.setId(id); r.setName("Конференц-зал #" + id);
        r.setCapacity(10); r.setHasProjector(true); r.setPricePerHour(new BigDecimal("1500"));
        return r;
    }

    private List<Equipment> stubEquipment() {
        Equipment e1 = new Equipment(); e1.setId(1L); e1.setName("Проектор");
        Equipment e2 = new Equipment(); e2.setId(2L); e2.setName("Флипчарт");
        Equipment e3 = new Equipment(); e3.setId(3L); e3.setName("Видеокамера");
        Equipment e4 = new Equipment(); e4.setId(4L); e4.setName("Конференц-система");
        return List.of(e1, e2, e3, e4);
    }

    private Page<Booking> stubBookingPage(Pageable pageable) {
        Room room = stubRoom(1L);

        Booking b1 = new Booking(); b1.setId(1L); b1.setRoom(room);
        b1.setStartTime(LocalDateTime.now().plusDays(1));
        b1.setEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        b1.setStatus(Booking.BookingStatus.CONFIRMED);

        Booking b2 = new Booking(); b2.setId(2L); b2.setRoom(room);
        b2.setStartTime(LocalDateTime.now().plusDays(3));
        b2.setEndTime(LocalDateTime.now().plusDays(3).plusHours(3));
        b2.setStatus(Booking.BookingStatus.PENDING);

        Booking b3 = new Booking(); b3.setId(3L); b3.setRoom(stubRoom(2L));
        b3.setStartTime(LocalDateTime.now().minusDays(2));
        b3.setEndTime(LocalDateTime.now().minusDays(2).plusHours(1));
        b3.setStatus(Booking.BookingStatus.CANCELLED);

        return new PageImpl<>(List.of(b1, b2, b3), pageable, 3);
    }
}
