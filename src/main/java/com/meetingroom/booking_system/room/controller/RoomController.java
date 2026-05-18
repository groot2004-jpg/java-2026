package com.meetingroom.booking_system.room.controller;

import com.meetingroom.booking_system.currency.service.CurrencyService;
import com.meetingroom.booking_system.equipment.repository.EquipmentRepository;
import com.meetingroom.booking_system.room.dto.RoomFilter;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.service.RoomService;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/rooms")
public class RoomController {

    private static final Logger log = LoggerFactory.getLogger(RoomController.class);

    private final RoomService roomService;
    private final EquipmentRepository equipmentRepository;
    private final CurrencyService currencyService;

    public RoomController(RoomService roomService, EquipmentRepository equipmentRepository,
                          CurrencyService currencyService) {
        this.roomService = roomService;
        this.equipmentRepository = equipmentRepository;
        this.currencyService = currencyService;
    }

    @GetMapping
    public String list(@ModelAttribute("filter") RoomFilter filter, Model model) {
        log.debug("GET /rooms with filter={}", filter);
        model.addAttribute("rooms", roomService.findAll(filter));
        model.addAttribute("equipmentList", equipmentRepository.findAll());
        model.addAttribute("allEquipment", equipmentRepository.findAll());
        return "rooms/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        log.debug("GET /rooms/{}", id);
        Room room = roomService.findById(id);
        model.addAttribute("room", room);
        if (room.getPricePerHour() != null) {
            double usdRate = currencyService.getUsdRate();
            double priceUsd = Math.round(room.getPricePerHour().doubleValue() / usdRate * 100.0) / 100.0;
            model.addAttribute("priceUsd", priceUsd);
        }
        return "rooms/detail";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        log.debug("GET /rooms/new");
        model.addAttribute("room", new Room());
        model.addAttribute("equipmentList", equipmentRepository.findAll());
        model.addAttribute("allEquipment", equipmentRepository.findAll());
        model.addAttribute("isEdit", false);
        return "rooms/form";
    }

    @PostMapping
    public String create(@ModelAttribute("room") Room room, RedirectAttributes redirectAttributes) {
        log.info("POST /rooms - creating room: {}", room.getName());
        try {
            Room saved = roomService.save(room);
            redirectAttributes.addFlashAttribute("success", "Room created successfully");
            return "redirect:/rooms/" + saved.getId();
        } catch (Exception e) {
            log.error("Failed to create room", e);
            redirectAttributes.addFlashAttribute("error", "Failed to create room: " + e.getMessage());
            return "redirect:/rooms/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        log.debug("GET /rooms/{}/edit", id);
        model.addAttribute("room", roomService.findById(id));
        model.addAttribute("equipmentList", equipmentRepository.findAll());
        model.addAttribute("allEquipment", equipmentRepository.findAll());
        model.addAttribute("isEdit", true);
        return "rooms/form";
    }

    @PutMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("room") Room room,
                         RedirectAttributes redirectAttributes) {
        log.info("PUT /rooms/{} - updating room", id);
        try {
            room.setId(id);
            roomService.save(room);
            redirectAttributes.addFlashAttribute("success", "Room updated successfully");
            return "redirect:/rooms/" + id;
        } catch (Exception e) {
            log.error("Failed to update room id={}", id, e);
            redirectAttributes.addFlashAttribute("error", "Failed to update room: " + e.getMessage());
            return "redirect:/rooms/" + id + "/edit";
        }
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        log.info("DELETE /rooms/{}", id);
        try {
            roomService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Room deleted successfully");
        } catch (EntityNotFoundException e) {
            log.warn("Cannot delete room: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            log.error("Failed to delete room id={}", id, e);
            redirectAttributes.addFlashAttribute("error", "Failed to delete room: " + e.getMessage());
        }
        return "redirect:/rooms";
    }
}
