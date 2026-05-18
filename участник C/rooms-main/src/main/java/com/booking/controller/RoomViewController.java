package com.booking.controller;

import com.booking.dto.RoomFilterDto;
import com.booking.model.Equipment;
import com.booking.model.Room;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Контроллер представлений для комнат.
 * STUB-реализация — участник A заменит заглушки на вызовы RoomService.
 * C создал шаблоны, которые этот контроллер рендерит.
 */
@Controller
@RequestMapping("/rooms")
public class RoomViewController {

    // ---- участник A подключит RoomService ----

    @GetMapping
    public String list(@ModelAttribute RoomFilterDto filter, Model model) {
        // STUB: A заменит на roomService.findByFilter(filter, pageable)
        model.addAttribute("rooms", stubRooms());
        model.addAttribute("filter", filter);
        return "rooms/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        // STUB: A заменит на roomService.findById(id)
        model.addAttribute("room", stubRoom(id));
        model.addAttribute("equipment", stubEquipment());
        return "rooms/detail";
    }

    // ---- Ниже — CRUD для ADMIN, реализует A ----

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("room", new Room());
        model.addAttribute("allEquipment", stubEquipment());
        model.addAttribute("isEdit", false);
        return "rooms/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("room", stubRoom(id));
        model.addAttribute("allEquipment", stubEquipment());
        model.addAttribute("isEdit", true);
        return "rooms/form";
    }

    @PostMapping
    public String create(@ModelAttribute Room room) {
        // STUB: A реализует roomService.save(room)
        return "redirect:/rooms";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Room room) {
        // STUB: A реализует roomService.update(id, room)
        return "redirect:/rooms/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        // STUB: A реализует roomService.delete(id)
        return "redirect:/rooms";
    }

    // ---- STUB данные ----

    private List<Room> stubRooms() {
        Room r1 = new Room(); r1.setId(1L); r1.setName("Конференц-зал Alpha");
        r1.setCapacity(10); r1.setHasProjector(true); r1.setPricePerHour(new BigDecimal("1500"));
        r1.setDescription("Просторный зал с проектором.");
        r1.setImageUrl("https://images.unsplash.com/photo-1497366216548-37526070297c?w=400");

        Room r2 = new Room(); r2.setId(2L); r2.setName("Переговорная Beta");
        r2.setCapacity(6); r2.setHasProjector(false); r2.setPricePerHour(new BigDecimal("800"));
        r2.setDescription("Уютная комната для небольших встреч.");
        r2.setImageUrl("https://images.unsplash.com/photo-1497366811353-6870744d04b2?w=400");

        return List.of(r1, r2);
    }

    private Room stubRoom(Long id) {
        Room r = new Room(); r.setId(id); r.setName("Конференц-зал #" + id);
        r.setCapacity(10); r.setHasProjector(true); r.setPricePerHour(new BigDecimal("1500"));
        r.setDescription("Описание комнаты. Участник A подключит из БД.");
        r.setImageUrl("https://images.unsplash.com/photo-1497366216548-37526070297c?w=400");
        r.setEquipment(stubEquipment());
        return r;
    }

    private List<Equipment> stubEquipment() {
        Equipment e1 = new Equipment(); e1.setId(1L); e1.setName("Проектор"); e1.setDescription("HDMI, 4K");
        Equipment e2 = new Equipment(); e2.setId(2L); e2.setName("Флипчарт"); e2.setDescription("С маркерами");
        Equipment e3 = new Equipment(); e3.setId(3L); e3.setName("Видеокамера"); e3.setDescription("Full HD");
        Equipment e4 = new Equipment(); e4.setId(4L); e4.setName("Конференц-система"); e4.setDescription("Bluetooth");
        return List.of(e1, e2, e3, e4);
    }
}
