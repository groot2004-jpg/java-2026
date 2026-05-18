package com.booking.model;

// STUB — участник B реализует Spring Security UserDetails,
// хеширование пароля BCrypt, роли USER/ADMIN, регистрацию.

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    /** USER или ADMIN — участник B настроит через Spring Security. */
    @Column(nullable = false)
    private String role = "USER";
}
