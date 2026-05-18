package com.booking.model;

// STUB — участник A заменит полноценной JPA @Entity с аннотациями,
// связями O2M/M2M, репозиторием и бизнес-логикой.

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rooms")
@Data
@NoArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Integer capacity;

    @Column(nullable = false)
    private Boolean hasProjector = false;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private BigDecimal pricePerHour;

    /** URL изображения комнаты (для карточки на фронте). */
    private String imageUrl;

    // Участник A добавит: @OneToMany(mappedBy = "room") private List<Booking> bookings;
    // Участник A добавит: @ManyToMany private List<Equipment> equipment;
    // Участник B добавит: @OneToMany(mappedBy = "room") private List<Review> reviews;

    @Transient
    private List<Equipment> equipment = new ArrayList<>();
}
