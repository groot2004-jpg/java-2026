package com.meetingroom.booking_system.room.repository;

import com.meetingroom.booking_system.booking.entity.Booking;
import com.meetingroom.booking_system.booking.entity.BookingStatus;
import com.meetingroom.booking_system.booking.repository.BookingRepository;
import com.meetingroom.booking_system.equipment.entity.Equipment;
import com.meetingroom.booking_system.equipment.repository.EquipmentRepository;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.user.entity.User;
import com.meetingroom.booking_system.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RoomRepositoryTest {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    private Room smallRoom;
    private Room mediumRoom;
    private Room largeRoom;
    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        roomRepository.deleteAll();
        equipmentRepository.deleteAll();
        userRepository.deleteAll();

        user1 = new User();
        user1.setUsername("testuser1");
        user1.setEmail("testuser1@example.com");
        user1.setPassword("password");
        user1.setRole("ROLE_USER");
        userRepository.save(user1);

        user2 = new User();
        user2.setUsername("testuser2");
        user2.setEmail("testuser2@example.com");
        user2.setPassword("password");
        user2.setRole("ROLE_USER");
        userRepository.save(user2);

        Equipment projector = new Equipment();
        projector.setName("Epson EB-X41");
        projector.setType("PROJECTOR");
        equipmentRepository.save(projector);

        Equipment whiteboard = new Equipment();
        whiteboard.setName("Magnetic Board");
        whiteboard.setType("WHITEBOARD");
        equipmentRepository.save(whiteboard);

        smallRoom = new Room();
        smallRoom.setName("Small Room");
        smallRoom.setCapacity(4);
        smallRoom.setDescription("A small meeting room");
        roomRepository.save(smallRoom);

        mediumRoom = new Room();
        mediumRoom.setName("Medium Room");
        mediumRoom.setCapacity(10);
        mediumRoom.setDescription("A medium meeting room");
        mediumRoom.getEquipmentList().add(projector);
        roomRepository.save(mediumRoom);

        largeRoom = new Room();
        largeRoom.setName("Large Room");
        largeRoom.setCapacity(20);
        largeRoom.setDescription("A large meeting room");
        largeRoom.getEquipmentList().add(projector);
        largeRoom.getEquipmentList().add(whiteboard);
        roomRepository.save(largeRoom);
    }

    @Test
    void findByCapacityGreaterThanEqual_returnsRoomsWithSufficientCapacity() {
        List<Room> result = roomRepository.findByCapacityGreaterThanEqual(10);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Room::getName)
                .containsExactlyInAnyOrder("Medium Room", "Large Room");
    }

    @Test
    void findByCapacityGreaterThanEqual_returnsAllRoomsWhenCapacityIsLow() {
        List<Room> result = roomRepository.findByCapacityGreaterThanEqual(1);

        assertThat(result).hasSize(3);
    }

    @Test
    void findByCapacityGreaterThanEqual_returnsEmptyWhenCapacityTooHigh() {
        List<Room> result = roomRepository.findByCapacityGreaterThanEqual(100);

        assertThat(result).isEmpty();
    }

    @Test
    void findByCapacityGreaterThanEqual_includesExactMatch() {
        List<Room> result = roomRepository.findByCapacityGreaterThanEqual(4);

        assertThat(result).hasSize(3);
        assertThat(result).extracting(Room::getCapacity)
                .allSatisfy(capacity -> assertThat(capacity).isGreaterThanOrEqualTo(4));
    }

    @Test
    void findByEquipmentType_returnsRoomsWithMatchingEquipmentType() {
        List<Room> result = roomRepository.findByEquipmentType("PROJECTOR");

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Room::getName)
                .containsExactlyInAnyOrder("Medium Room", "Large Room");
    }

    @Test
    void findByEquipmentType_returnsOnlyRoomsWithWhiteboard() {
        List<Room> result = roomRepository.findByEquipmentType("WHITEBOARD");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Large Room");
    }

    @Test
    void findByEquipmentType_returnsEmptyForNonExistentType() {
        List<Room> result = roomRepository.findByEquipmentType("TELEPORTER");

        assertThat(result).isEmpty();
    }

    @Test
    void findByEquipmentType_doesNotReturnDuplicates() {
        List<Room> result = roomRepository.findByEquipmentType("PROJECTOR");

        long distinctCount = result.stream().map(Room::getId).distinct().count();
        assertThat(distinctCount).isEqualTo(result.size());
    }

    @Test
    void findRoomsWithMaxActiveBookings_returnsSingleRoomWithMostActiveBookings() {
        LocalDateTime base = LocalDateTime.of(2025, 1, 10, 9, 0);

        Booking b1 = new Booking();
        b1.setRoom(mediumRoom);
        b1.setUser(user1);
        b1.setStartTime(base);
        b1.setEndTime(base.plusHours(1));
        b1.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(b1);

        Booking b2 = new Booking();
        b2.setRoom(mediumRoom);
        b2.setUser(user1);
        b2.setStartTime(base.plusDays(1));
        b2.setEndTime(base.plusDays(1).plusHours(1));
        b2.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(b2);

        Booking b3 = new Booking();
        b3.setRoom(largeRoom);
        b3.setUser(user2);
        b3.setStartTime(base.plusDays(2));
        b3.setEndTime(base.plusDays(2).plusHours(1));
        b3.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(b3);

        List<Room> result = roomRepository.findRoomsWithMaxActiveBookings();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(mediumRoom.getId());
    }

    @Test
    void findRoomsWithMaxActiveBookings_ignoresCancelledBookings() {
        LocalDateTime base = LocalDateTime.of(2025, 1, 10, 9, 0);

        Booking cancelled = new Booking();
        cancelled.setRoom(mediumRoom);
        cancelled.setUser(user1);
        cancelled.setStartTime(base);
        cancelled.setEndTime(base.plusHours(1));
        cancelled.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(cancelled);

        Booking active = new Booking();
        active.setRoom(largeRoom);
        active.setUser(user2);
        active.setStartTime(base.plusDays(1));
        active.setEndTime(base.plusDays(1).plusHours(1));
        active.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(active);

        List<Room> result = roomRepository.findRoomsWithMaxActiveBookings();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo(largeRoom.getId());
    }

    @Test
    void findRoomsWithMaxActiveBookings_returnsMultipleRoomsOnTie() {
        LocalDateTime base = LocalDateTime.of(2025, 1, 10, 9, 0);

        Booking b1 = new Booking();
        b1.setRoom(mediumRoom);
        b1.setUser(user1);
        b1.setStartTime(base);
        b1.setEndTime(base.plusHours(1));
        b1.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(b1);

        Booking b2 = new Booking();
        b2.setRoom(largeRoom);
        b2.setUser(user2);
        b2.setStartTime(base.plusDays(1));
        b2.setEndTime(base.plusDays(1).plusHours(1));
        b2.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(b2);

        List<Room> result = roomRepository.findRoomsWithMaxActiveBookings();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Room::getId)
                .containsExactlyInAnyOrder(mediumRoom.getId(), largeRoom.getId());
    }
}
