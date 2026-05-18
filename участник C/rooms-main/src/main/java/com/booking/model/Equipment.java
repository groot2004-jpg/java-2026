package com.booking.model;

// STUB — участник A добавит @ManyToMany связи с Room и Booking.

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "equipment")
@Data
@NoArgsConstructor
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** Описание оборудования (для отображения в форме бронирования). */
    private String description;
}
