package com.meetingroom.booking_system.booking.service;

import com.meetingroom.booking_system.booking.entity.Booking;
import com.meetingroom.booking_system.booking.entity.BookingStatus;
import com.meetingroom.booking_system.booking.repository.BookingRepository;
import com.meetingroom.booking_system.exception.BookingConflictException;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import com.meetingroom.booking_system.room.service.RoomService;
import com.meetingroom.booking_system.user.entity.User;
import com.meetingroom.booking_system.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
@Import({BookingService.class, RoomService.class})
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    private Room room;
    private User user1;
    private User user2;

    private static final LocalDateTime BASE = LocalDateTime.now().plusHours(1);

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        roomRepository.deleteAll();
        userRepository.deleteAll();

        user1 = new User();
        user1.setUsername("testuser1");
        user1.setEmail("testuser1@test.com");
        user1.setPassword("pass");
        user1.setRole("ROLE_USER");
        userRepository.save(user1);

        user2 = new User();
        user2.setUsername("testuser2");
        user2.setEmail("testuser2@test.com");
        user2.setPassword("pass");
        user2.setRole("ROLE_USER");
        userRepository.save(user2);

        room = new Room();
        room.setName("Test Room");
        room.setCapacity(10);
        room = roomRepository.save(room);
    }

    @Test
    void createBooking_success() {
        LocalDateTime start = BASE;
        LocalDateTime end = BASE.plusHours(1);

        Booking booking = bookingService.createBooking(room.getId(), user1.getId(), start, end);

        assertThat(booking.getId()).isNotNull();
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(booking.getUser().getId()).isEqualTo(user1.getId());
        assertThat(booking.getRoom().getId()).isEqualTo(room.getId());
        assertThat(booking.getStartTime()).isEqualTo(start);
        assertThat(booking.getEndTime()).isEqualTo(end);
    }

    @Test
    void createBooking_throwsWhenEndBeforeStart() {
        LocalDateTime start = BASE.plusHours(2);
        LocalDateTime end = BASE.plusHours(1);

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(room.getId(), user1.getId(), start, end));
    }

    @Test
    void createBooking_throwsWhenRoomNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> bookingService.createBooking(999L, user1.getId(), BASE, BASE.plusHours(1)));
    }

    @Test
    void createBooking_throwsOnConflict() {
        LocalDateTime start = BASE;
        LocalDateTime end = BASE.plusHours(2);

        bookingService.createBooking(room.getId(), user1.getId(), start, end);

        assertThrows(BookingConflictException.class,
                () -> bookingService.createBooking(room.getId(), user2.getId(), start.plusMinutes(30), end.minusMinutes(30)));
    }

    @Test
    void createBooking_adjacentTimesDoNotConflict() {
        LocalDateTime start1 = BASE;
        LocalDateTime end1 = BASE.plusHours(1);
        LocalDateTime start2 = end1;
        LocalDateTime end2 = start2.plusHours(1);

        bookingService.createBooking(room.getId(), user1.getId(), start1, end1);

        Booking second = bookingService.createBooking(room.getId(), user2.getId(), start2, end2);
        assertThat(second.getId()).isNotNull();
        assertThat(second.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void cancelBooking_success() {
        Booking booking = bookingService.createBooking(room.getId(), user1.getId(), BASE, BASE.plusHours(1));

        bookingService.cancelBooking(booking.getId(), user1.getId());

        Booking updated = bookingRepository.findById(booking.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void cancelBooking_throwsWhenWrongUser() {
        Booking booking = bookingService.createBooking(room.getId(), user1.getId(), BASE, BASE.plusHours(1));

        assertThrows(IllegalStateException.class,
                () -> bookingService.cancelBooking(booking.getId(), user2.getId()));
    }

    @Test
    void cancelBooking_throwsWhenAlreadyCancelled() {
        Booking booking = bookingService.createBooking(room.getId(), user1.getId(), BASE, BASE.plusHours(1));
        bookingService.cancelBooking(booking.getId(), user1.getId());

        assertThrows(IllegalStateException.class,
                () -> bookingService.cancelBooking(booking.getId(), user1.getId()));
    }

    @Test
    void isAvailable_returnsTrueWhenNoBookings() {
        boolean available = bookingService.isAvailable(room.getId(), BASE, BASE.plusHours(2));

        assertThat(available).isTrue();
    }

    @Test
    void isAvailable_returnsFalseWhenBooked() {
        bookingService.createBooking(room.getId(), user1.getId(), BASE, BASE.plusHours(2));

        boolean available = bookingService.isAvailable(room.getId(), BASE.plusMinutes(30), BASE.plusHours(1));

        assertThat(available).isFalse();
    }

    @Test
    void getMyBookings_returnsPaginatedResults() {
        for (int i = 0; i < 3; i++) {
            LocalDateTime start = BASE.plusHours(i * 2L);
            LocalDateTime end = start.plusHours(1);
            bookingService.createBooking(room.getId(), user1.getId(), start, end);
        }

        Page<Booking> firstPage = bookingService.getMyBookings(user1.getId(), PageRequest.of(0, 2));

        assertThat(firstPage.getTotalElements()).isEqualTo(3);
        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(firstPage.getTotalPages()).isEqualTo(2);
        assertThat(firstPage.getContent()).extracting(b -> b.getUser().getId()).containsOnly(user1.getId());
    }
}
