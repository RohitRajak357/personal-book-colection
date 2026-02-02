package com.example.demo.controller;

import com.example.demo.entity.Book;
import com.example.demo.repository.BookRepository;
import com.example.demo.service.BookService;
import com.example.demo.service.google.GoogleBookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @MockitoBean
    private BookRepository bookRepository;

    @MockitoBean
    private GoogleBookService googleBookService;

    @Test
    @DisplayName("Add book: returns 201 Created when book is successfully added using valid Google ID")
    void addBook_fromGoogle_returns201() throws Exception {
        Book saved = new Book(
                "test-id",
                "Test Book",
                List.of("Test Author"),
                100
        );

        when(bookService.addBookFromGoogle(anyString()))
                .thenReturn(saved);

        mockMvc.perform(post("/books/test-id")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("test-id"))
                .andExpect(jsonPath("$.title").value("Test Book"))
                .andExpect(jsonPath("$.author").value("Test Author"))
                .andExpect(jsonPath("$.pageCount").value(100));
    }

    @Test
    @DisplayName("Add book: returns 400 Bad Request when invalid Google ID is provided")
    void addBook_invalidGoogleId_returns400() throws Exception {
        when(bookService.addBookFromGoogle(anyString()))
                .thenThrow(new IllegalArgumentException("Invalid Google book data"));

        mockMvc.perform(post("/books/invalid"))
                .andExpect(status().isBadRequest());
    }
}
