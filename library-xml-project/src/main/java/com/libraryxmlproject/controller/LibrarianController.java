package com.libraryxmlproject.controller;


import com.libraryxmlproject.model.*;
import com.libraryxmlproject.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/librarian")
@RequiredArgsConstructor
public class LibrarianController {

    private final XmlBookService xmlService;
    private final UserService userService;

    @GetMapping("/books")
    public String listBooks(Model model) throws Exception {
        model.addAttribute("books", xmlService.getAllBooks());
        return "librarian_books";
    }

    @PostMapping("/addBook")
    public String addBook(@ModelAttribute Book book) throws Exception {
        xmlService.addBook(book);
        return "redirect:/librarian/books";
    }

    @PostMapping("/updatePrice")
    public String updatePrice(@RequestParam Integer id, @RequestParam double price) throws Exception {
        xmlService.updatePrice(id, price);
        return "redirect:/librarian/books";
    }

    // Эмуляция выдачи
    @PostMapping("/issue")
    public String issueBook(@RequestParam Integer bookId, @RequestParam String username) {
        try {
            // 1. Уменьшаем количество в XML
            Book book = xmlService.decreaseStock(bookId);
            // 2. Пишем в БД пользователю
            userService.addBorrowedBook(username, book.getTitle() + " (ID: " + book.getId() + ")");
        } catch (Exception e) {
            e.printStackTrace(); // В реальном проекте - вывод ошибки на форму
        }
        return "redirect:/librarian/users";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "librarian_users";
    }
}