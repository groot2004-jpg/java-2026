package com.meetingroom.booking_system.user.controller;

import com.meetingroom.booking_system.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        log.debug("Запрошена страница входа");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        log.debug("Запрошена страница регистрации");
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@RequestParam String username,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam String confirmPassword,
                               Model model) {
        log.info("Попытка регистрации пользователя: {}", username);

        if (!password.equals(confirmPassword)) {
            log.warn("Регистрация не удалась: пароли не совпадают для {}", username);
            model.addAttribute("error", "Пароли не совпадают");
            return "auth/register";
        }

        if (password.length() < 4) {
            log.warn("Регистрация не удалась: пароль слишком короткий для {}", username);
            model.addAttribute("error", "Пароль должен быть не менее 4 символов");
            return "auth/register";
        }

        try {
            userService.registerUser(username, email, password);
            log.info("Пользователь {} успешно зарегистрирован", username);
            return "redirect:/login?registered";
        } catch (RuntimeException e) {
            log.error("Ошибка регистрации пользователя {}: {}", username, e.getMessage());
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }
}
