package com.example.demo.controller;

import com.example.demo.entity.Book;
import com.example.demo.external.google.GoogleBook;
import com.example.demo.repository.BookRepository;
import com.example.demo.service.BookService;
import com.example.demo.service.google.GoogleBookService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BookController {

    private final BookRepository bookRepository;
    private final GoogleBookService googleBookService;
    private final BookService bookService;

    public BookController(BookRepository bookRepository,
                          GoogleBookService googleBookService,
                          BookService bookService) {
        this.bookRepository = bookRepository;
        this.googleBookService = googleBookService;
        this.bookService = bookService;
    }

    @GetMapping("/books")
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @GetMapping("/google")
    public GoogleBook searchGoogleBooks(@RequestParam("q") String query,
                                        @RequestParam(required = false) Integer maxResults,
                                        @RequestParam(required = false) Integer startIndex) {
        return googleBookService.searchBooks(query, maxResults, startIndex);
    }

    @PostMapping("/books/{googleId}")
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@PathVariable String googleId) {
        return bookService.addBookFromGoogle(googleId);
    }
}

