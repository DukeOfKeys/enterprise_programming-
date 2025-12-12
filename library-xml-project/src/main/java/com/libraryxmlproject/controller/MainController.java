package com.libraryxmlproject.controller;

import com.libraryxmlproject.service.UserService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final UserService userService;

    @PostConstruct
    public void init() {
        // Создаем пользователей, если их нет
        if(userService.findByUsername("admin") == null)
            userService.registerUser("admin", "admin", "ROLE_LIBRARIAN");
        if(userService.findByUsername("user") == null)
            userService.registerUser("user", "user", "ROLE_READER");
    }

    // Просто возвращаем шаблон login.html
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password, @RequestParam String role) {
        userService.registerUser(username, password, role);
        return "redirect:/login";
    }
}