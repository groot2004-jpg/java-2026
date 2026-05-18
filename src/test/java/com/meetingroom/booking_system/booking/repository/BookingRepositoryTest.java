package com.meetingroom.booking_system.booking.repository;

import com.meetingroom.booking_system.booking.entity.Booking;
import com.meetingroom.booking_system.booking.entity.BookingStatus;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import com.meetingroom.booking_system.user.entity.User;
import com.meetingroom.booking_system.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BookingRepositoryTest {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private UserRepository userRepository;

    private Room room;
    private Room otherRoom;
    private User user1;
    private User user2;
    private User user3;

    private static final LocalDateTime BASE = LocalDateTime.of(2025, 6, 1, 10, 0);
    private static final LocalDateTime BASE_END = BASE.plusHours(2);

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

        user3 = new User();
        user3.setUsername("testuser3");
        user3.setEmail("testuser3@test.com");
        user3.setPassword("pass");
        user3.setRole("ROLE_USER");
        userRepository.save(user3);

        room = new Room();
        room.setName("Main Room");
        room.setCapacity(10);
        roomRepository.save(room);

        otherRoom = new Room();
        otherRoom.setName("Other Room");
        otherRoom.setCapacity(5);
        roomRepository.save(otherRoom);

        Booking existing = new Booking();
        existing.setRoom(room);
        existing.setUser(user1);
        existing.setStartTime(BASE);
        existing.setEndTime(BASE_END);
        existing.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(existing);
    }

    private Booking buildBooking(Room r, User user, LocalDateTime start, LocalDateTime end, BookingStatus status) {
        Booking b = new Booking();
        b.setRoom(r);
        b.setUser(user);
        b.setStartTime(start);
        b.setEndTime(end);
        b.setStatus(status);
        return b;
    }

    @Test
    void findOverlappingBookings_detectsStartInsideExistingBooking() {
        LocalDateTime start = BASE.plusHours(1);
        LocalDateTime end = BASE_END.plusHours(1);

        List<Booking> result = bookingRepository.findOverlappingBookings(room.getId(), start, end);

        assertThat(result).hasSize(1);
    }

    @Test
    void findOverlappingBookings_detectsEndInsideExistingBooking() {
        LocalDateTime start = BASE.minusHours(1);
        LocalDateTime end = BASE.plusHours(1);

        List<Booking> result = bookingRepository.findOverlappingBookings(room.getId(), start, end);

        assertThat(result).hasSize(1);
    }

    @Test
    void findOverlappingBookings_detectsFullOverlap() {
        LocalDateTime start = BASE.minusHours(1);
        LocalDateTime end = BASE_END.plusHours(1);

        List<Booking> result = bookingRepository.findOverlappingBookings(room.getId(), start, end);

        assertThat(result).hasSize(1);
    }

    @Test
    void findOverlappingBookings_detectsExactSameTimeSlot() {
        List<Booking> result = bookingRepository.findOverlappingBookings(room.getId(), BASE, BASE_END);

        assertThat(result).hasSize(1);
    }

    @Test
    void findOverlappingBookings_returnsEmptyWhenNewBookingStartsAfterExisting() {
        LocalDateTime start = BASE_END;
        LocalDateTime end = BASE_END.plusHours(1);

        List<Booking> result = bookingRepository.findOverlappingBookings(room.getId(), start, end);

        assertThat(result).isEmpty();
    }

    @Test
    void findOverlappingBookings_returnsEmptyWhenNewBookingEndsBeforeExisting() {
        LocalDateTime start = BASE.minusHours(2);
        LocalDateTime end = BASE;

        List<Booking> result = bookingRepository.findOverlappingBookings(room.getId(), start, end);

        assertThat(result).isEmpty();
    }

    @Test
    void findOverlappingBookings_doesNotCountCancelledBookings() {
        bookingRepository.deleteAll();

        Booking cancelled = buildBooking(room, user1, BASE, BASE_END, BookingStatus.CANCELLED);
        bookingRepository.save(cancelled);

        LocalDateTime start = BASE.plusHours(1);
        LocalDateTime end = BASE_END.plusHours(1);

        List<Booking> result = bookingRepository.findOverlappingBookings(room.getId(), start, end);

        assertThat(result).isEmpty();
    }

    @Test
    void findOverlappingBookings_onlyConsidersSpecifiedRoom() {
        LocalDateTime start = BASE.plusHours(1);
        LocalDateTime end = BASE_END.plusHours(1);

        List<Booking> result = bookingRepository.findOverlappingBookings(otherRoom.getId(), start, end);

        assertThat(result).isEmpty();
    }

    @Test
    void findOverlappingBookings_returnsEmptyWhenNoBookingsExistForRoom() {
        List<Booking> result = bookingRepository.findOverlappingBookings(otherRoom.getId(), BASE, BASE_END);

        assertThat(result).isEmpty();
    }

    @Test
    void findByUserId_returnsPagedBookingsForUser() {
        bookingRepository.save(buildBooking(room, user2, BASE.plusDays(1), BASE.plusDays(1).plusHours(1), BookingStatus.CONFIRMED));
        bookingRepository.save(buildBooking(room, user2, BASE.plusDays(2), BASE.plusDays(2).plusHours(1), BookingStatus.CONFIRMED));
        bookingRepository.save(buildBooking(room, user2, BASE.plusDays(3), BASE.plusDays(3).plusHours(1), BookingStatus.CANCELLED));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Booking> result = bookingRepository.findByUserId(user2.getId(), pageable);

        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getContent()).extracting(b -> b.getUser().getId()).containsOnly(user2.getId());
    }

    @Test
    void findByUserId_respectsPageSizeLimit() {
        for (int i = 0; i < 5; i++) {
            bookingRepository.save(buildBooking(
                    room, user3,
                    BASE.plusDays(i + 10),
                    BASE.plusDays(i + 10).plusHours(1),
                    BookingStatus.CONFIRMED));
        }

        Pageable pageable = PageRequest.of(0, 2);
        Page<Booking> firstPage = bookingRepository.findByUserId(user3.getId(), pageable);

        assertThat(firstPage.getTotalElements()).isEqualTo(5);
        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(firstPage.getTotalPages()).isEqualTo(3);
    }

    @Test
    void findByUserId_returnsSecondPage() {
        for (int i = 0; i < 4; i++) {
            bookingRepository.save(buildBooking(
                    room, user3,
                    BASE.plusDays(i + 20),
                    BASE.plusDays(i + 20).plusHours(1),
                    BookingStatus.CONFIRMED));
        }

        Pageable pageable = PageRequest.of(1, 2, Sort.by("startTime"));
        Page<Booking> secondPage = bookingRepository.findByUserId(user3.getId(), pageable);

        assertThat(secondPage.getContent()).hasSize(2);
        assertThat(secondPage.getNumber()).isEqualTo(1);
    }

    @Test
    void findByUserId_returnsEmptyPageForUnknownUser() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Booking> result = bookingRepository.findByUserId(999L, pageable);

        assertThat(result.getTotalElements()).isEqualTo(0);
        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findByUserId_doesNotReturnBookingsOfOtherUsers() {
        bookingRepository.save(buildBooking(room, user2, BASE.plusDays(5), BASE.plusDays(5).plusHours(1), BookingStatus.CONFIRMED));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Booking> result = bookingRepository.findByUserId(user1.getId(), pageable);

        assertThat(result.getContent()).extracting(b -> b.getUser().getId()).containsOnly(user1.getId());
    }

    @Test
    void findActiveBookingsByRoomId_returnsOnlyActiveBookings() {
        bookingRepository.save(buildBooking(room, user1, BASE.plusDays(1), BASE.plusDays(1).plusHours(1), BookingStatus.CONFIRMED));
        bookingRepository.save(buildBooking(room, user1, BASE.plusDays(2), BASE.plusDays(2).plusHours(1), BookingStatus.CANCELLED));

        List<Booking> result = bookingRepository.findActiveBookingsByRoomId(room.getId());

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Booking::getStatus).containsOnly(BookingStatus.CONFIRMED);
    }

    @Test
    void findActiveBookingsByRoomId_returnsEmptyWhenAllBookingsCancelled() {
        bookingRepository.deleteAll();

        bookingRepository.save(buildBooking(room, user1, BASE, BASE_END, BookingStatus.CANCELLED));

        List<Booking> result = bookingRepository.findActiveBookingsByRoomId(room.getId());

        assertThat(result).isEmpty();
    }

    @Test
    void findActiveBookingsByRoomId_doesNotReturnBookingsOfOtherRoom() {
        bookingRepository.save(buildBooking(otherRoom, user1, BASE.plusDays(1), BASE.plusDays(1).plusHours(1), BookingStatus.CONFIRMED));

        List<Booking> result = bookingRepository.findActiveBookingsByRoomId(room.getId());

        assertThat(result).extracting(b -> b.getRoom().getId()).containsOnly(room.getId());
    }

    @Test
    void findActiveBookingsByRoomId_returnsEmptyForRoomWithNoBookings() {
        List<Booking> result = bookingRepository.findActiveBookingsByRoomId(otherRoom.getId());

        assertThat(result).isEmpty();
    }
}
