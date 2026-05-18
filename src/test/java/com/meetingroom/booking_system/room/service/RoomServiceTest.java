package com.meetingroom.booking_system.room.service;

import com.meetingroom.booking_system.booking.repository.BookingRepository;
import com.meetingroom.booking_system.room.dto.RoomFilter;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@Import(RoomService.class)
class RoomServiceTest {

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        roomRepository.deleteAll();
    }

    private Room buildRoom(String name, int capacity) {
        Room room = new Room();
        room.setName(name);
        room.setCapacity(capacity);
        return room;
    }

    // 1. save_persistsRoom
    @Test
    void save_persistsRoom() {
        Room room = buildRoom("Conference A", 10);

        Room saved = roomService.save(room);

        assertThat(saved.getId()).isNotNull();
        Room found = roomService.findById(saved.getId());
        assertThat(found.getName()).isEqualTo("Conference A");
        assertThat(found.getCapacity()).isEqualTo(10);
    }

    // 2. findById_throwsWhenNotFound
    @Test
    void findById_throwsWhenNotFound() {
        assertThrows(EntityNotFoundException.class, () -> roomService.findById(999L));
    }

    // 3. delete_removesRoom
    @Test
    void delete_removesRoom() {
        Room room = buildRoom("Board Room", 20);
        Room saved = roomService.save(room);
        Long id = saved.getId();

        roomService.delete(id);

        assertThrows(EntityNotFoundException.class, () -> roomService.findById(id));
    }

    // 4. delete_throwsWhenNotFound
    @Test
    void delete_throwsWhenNotFound() {
        assertThrows(EntityNotFoundException.class, () -> roomService.delete(999L));
    }

    // 5. findAll_withNameFilter_returnsMatchingRooms
    @Test
    void findAll_withNameFilter_returnsMatchingRooms() {
        roomService.save(buildRoom("Alpha Room", 5));
        roomService.save(buildRoom("Beta Hall", 15));

        RoomFilter filter = new RoomFilter("alpha", null, null, null);
        List<Room> result = roomService.findAll(filter);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Alpha Room");
    }
}
