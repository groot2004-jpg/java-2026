package com.meetingroom.booking_system.booking.service;

import com.meetingroom.booking_system.booking.entity.Booking;
import com.meetingroom.booking_system.booking.entity.BookingStatus;
import com.meetingroom.booking_system.booking.repository.BookingRepository;
import com.meetingroom.booking_system.exception.BookingConflictException;
import com.meetingroom.booking_system.room.entity.Room;
import com.meetingroom.booking_system.room.repository.RoomRepository;
import com.meetingroom.booking_system.user.entity.User;
import com.meetingroom.booking_system.user.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    public Booking createBooking(Long roomId, Long userId, LocalDateTime start, LocalDateTime end) {
        log.info("Creating booking for room id: {}, user id: {}, from {} to {}", roomId, userId, start, end);

        if (!end.isAfter(start)) {
            log.warn("Invalid booking time range: start={}, end={}", start, end);
            throw new IllegalArgumentException("End time must be after start time");
        }

        Room room = roomRepository.findByIdForUpdate(roomId)
                .orElseThrow(() -> {
                    log.warn("Room not found with id: {}", roomId);
                    return new EntityNotFoundException("Room not found with id: " + roomId);
                });

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found with id: {}", userId);
                    return new EntityNotFoundException("User not found with id: " + userId);
                });

        List<Booking> overlapping = bookingRepository.findOverlappingBookings(roomId, start, end);
        if (!overlapping.isEmpty()) {
            log.warn("Booking conflict detected for room id: {} from {} to {}", roomId, start, end);
            throw new BookingConflictException("Room is already booked for the requested time");
        }

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setUser(user);
        booking.setStartTime(start);
        booking.setEndTime(end);
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created successfully with id: {}", saved.getId());
        return saved;
    }

    public void cancelBooking(Long bookingId, Long userId) {
        log.info("Cancelling booking id: {} by user id: {}", bookingId, userId);

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> {
                    log.warn("Booking not found with id: {}", bookingId);
                    return new EntityNotFoundException("Booking not found with id: " + bookingId);
                });

        if (!booking.getUser().getId().equals(userId)) {
            log.warn("User id: {} attempted to cancel booking id: {} owned by user id: {}",
                    userId, bookingId, booking.getUser().getId());
            throw new IllegalStateException("You can only cancel your own bookings");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            log.warn("Booking id: {} is already cancelled", bookingId);
            throw new IllegalStateException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        log.info("Booking id: {} cancelled successfully", bookingId);
    }

    @Transactional(readOnly = true)
    public Page<Booking> getMyBookings(Long userId, Pageable pageable) {
        log.debug("Fetching bookings for user id: {}", userId);
        return bookingRepository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public boolean isAvailable(Long roomId, LocalDateTime start, LocalDateTime end) {
        log.debug("Checking availability for roomId={} from {} to {}", roomId, start, end);
        return bookingRepository.findOverlappingBookings(roomId, start, end).isEmpty();
    }

    @Transactional(readOnly = true)
    public Booking findById(Long id) {
        log.debug("Finding booking by id: {}", id);
        return bookingRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Booking not found with id: {}", id);
                    return new EntityNotFoundException("Booking not found with id: " + id);
                });
    }
}
