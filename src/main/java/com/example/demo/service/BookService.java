package com.example.demo.service;

import com.example.demo.entity.Book;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.external.google.GoogleBook;
import com.example.demo.external.google.GoogleBookMapper;
import com.example.demo.external.google.GoogleBookResponse;
import com.example.demo.repository.BookRepository;
import com.example.demo.service.google.GoogleBookService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final GoogleBookService googleBookService;
    private final GoogleBookMapper googleBookMapper;

    public BookService(BookRepository bookRepository,
                       GoogleBookService googleBookService,
                       GoogleBookMapper googleBookMapper) {
        this.bookRepository = bookRepository;
        this.googleBookService = googleBookService;
        this.googleBookMapper = googleBookMapper;
    }

    public Book addBookFromGoogle(String googleId) {
        GoogleBookResponse googleBook = googleBookService.getBookById(googleId);

        validateGoogleBook(googleBook); // validating google Book
        Book book = googleBookMapper.toBook(googleBook);
        return bookRepository.save(book);
    }

    private void validateGoogleBook(GoogleBookResponse googleBook) {
        if (googleBook == null){
            throw new GlobalExceptionHandler.InvalidGoogleIdException("Google Book does not exist");
        }
        if (googleBook.volumeInfo() == null){
            throw new GlobalExceptionHandler.GoogleBookItemNullOrEmptyException("Invalid google book info");
        }
        if (googleBook.volumeInfo().authors() == null) {
            throw new IllegalArgumentException("Missing author info");
        }
    }
}
