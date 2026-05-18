package com.example.testbookingsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Доступ без авторизации
                        .requestMatchers("/h2-console/**", "/css/**", "/js/**").permitAll()
                        .requestMatchers("/login", "/register").permitAll()
                        // Всё остальное — только для авторизованных
                        .anyRequest().authenticated()
                )
                // Настройка формы логина
                .formLogin(form -> form
                        .loginPage("/login")                    // кастомная страница логина
                        .defaultSuccessUrl("/rooms", true)      // куда идти после успешного входа
                        .permitAll()
                )
                // Настройка выхода
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                // Для H2-консоли
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.disable())
                )
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}