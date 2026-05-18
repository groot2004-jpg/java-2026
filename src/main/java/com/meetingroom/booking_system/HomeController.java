package com.meetingroom.booking_system;

import com.meetingroom.booking_system.room.dto.RoomFilter;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import com.meetingroom.booking_system.room.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/** Главная страница приложения. */
@Controller
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    private final RoomService roomService;
    private final RoomRepository roomRepository;

    public HomeController(RoomService roomService, RoomRepository roomRepository) {
        this.roomService = roomService;
        this.roomRepository = roomRepository;
    }

    @GetMapping("/")
    public String index(Model model) {
        log.debug("GET /");
        try {
            // Комнаты с наибольшим числом бронирований (сложный SQL с подзапросом)
            List<Room> popular = roomRepository.findRoomsWithMaxActiveBookings();
            if (popular.isEmpty()) {
                // Если бронирований ещё нет — показываем первые 3 комнаты
                List<Room> all = roomService.findAll(new RoomFilter());
                popular = all.subList(0, Math.min(3, all.size()));
            }
            model.addAttribute("featuredRooms", popular.subList(0, Math.min(3, popular.size())));
        } catch (Exception e) {
            log.warn("Could not load featured rooms: {}", e.getMessage());
            model.addAttribute("featuredRooms", List.of());
        }
        return "index";
    }
}
