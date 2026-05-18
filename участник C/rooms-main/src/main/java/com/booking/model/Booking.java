package com.booking.model;

// STUB — участник A реализует бизнес-логику проверки пересечений,
// добавит репозиторий, сервис, CRUD контроллер и пагинацию.

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bookings")
@Data
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Участник A свяжет @ManyToOne с Room
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    // Участник B свяжет @ManyToOne с User
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    /** Дополнительная заметка от пользователя. */
    @Column(columnDefinition = "TEXT")
    private String note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    // Участник A добавит @ManyToMany с Equipment
    @Transient
    private List<Equipment> equipment = new ArrayList<>();

    public enum BookingStatus {
        PENDING, CONFIRMED, CANCELLED
    }
}
