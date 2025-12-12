package com.libraryxmlproject.controller;

import com.libraryxmlproject.model.*;
import com.libraryxmlproject.service.*;


import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reader")
@RequiredArgsConstructor
public class ReaderController {

    private final XmlBookService xmlService;
    private final UserService userService;

    @GetMapping("/books")
    public String books(Model model, @RequestParam(required = false) String searchType,
                        @RequestParam(required = false) String query) throws Exception {
        if (searchType != null && query != null && !query.isEmpty()) {
            // Поиск через XPath
            model.addAttribute("books", xmlService.searchBooks(searchType, query));
        } else {
            model.addAttribute("books", xmlService.getAllBooks());
        }
        return "reader_books";
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        User user = userService.findByUsername(auth.getName());
        model.addAttribute("user", user);
        return "reader_profile";
    }
}