package com.libraryxmlproject.model;


import jakarta.persistence.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username;
    private String password;
    private String role; // "ROLE_LIBRARIAN" или "ROLE_READER"

    // Список выданных книг (храним просто названия или ID и названия)
    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> borrowedBooks = new ArrayList<>();
}