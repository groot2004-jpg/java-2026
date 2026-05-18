package com.booking.controller;

import com.booking.model.Room;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

/** Главная страница. */
@Controller
public class HomeController {

    // STUB: участник A подключит RoomService и заменит тестовые данные
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("featuredRooms", stubRooms());
        return "index";
    }

    // Временные данные до интеграции с A
    private List<Room> stubRooms() {
        Room r1 = new Room();
        r1.setId(1L); r1.setName("Конференц-зал Alpha");
        r1.setCapacity(10); r1.setHasProjector(true);
        r1.setPricePerHour(new BigDecimal("1500"));
        r1.setDescription("Просторный зал с проектором и маркерной доской.");
        r1.setImageUrl("https://images.unsplash.com/photo-1497366216548-37526070297c?w=400");

        Room r2 = new Room();
        r2.setId(2L); r2.setName("Переговорная Beta");
        r2.setCapacity(6); r2.setHasProjector(false);
        r2.setPricePerHour(new BigDecimal("800"));
        r2.setDescription("Уютная комната для небольших встреч.");
        r2.setImageUrl("https://images.unsplash.com/photo-1497366811353-6870744d04b2?w=400");

        Room r3 = new Room();
        r3.setId(3L); r3.setName("Зал для переговоров Gamma");
        r3.setCapacity(20); r3.setHasProjector(true);
        r3.setPricePerHour(new BigDecimal("2500"));
        r3.setDescription("Большой зал для презентаций и обучения.");
        r3.setImageUrl("https://images.unsplash.com/photo-1556761175-4b46a572b786?w=400");

        return List.of(r1, r2, r3);
    }
}
