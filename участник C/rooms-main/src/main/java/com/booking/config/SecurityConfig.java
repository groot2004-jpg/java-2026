package com.booking.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * STUB конфигурация безопасности.
 * Участник B заменит на полноценную реализацию:
 * - BCryptPasswordEncoder
 * - UserDetailsService
 * - Роли USER / ADMIN
 * - Защита /rooms/new, /rooms/*/edit, /rooms/*/delete — только ADMIN
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // STUB: разрешаем всё для разработки C, B настроит ограничения
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                // STUB: отключаем CSRF только в stub-режиме; B включит обратно
                .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
