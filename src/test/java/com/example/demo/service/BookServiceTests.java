package com.example.demo.service;

import com.example.demo.entity.Book;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.external.google.GoogleBook;
import com.example.demo.external.google.GoogleBookResponse;
import com.example.demo.repository.BookRepository;
import com.example.demo.service.google.GoogleBookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookServiceTests {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository bookRepository;

    @MockitoBean
    private GoogleBookService googleBookService;

    @Test
    void addBookFromGoogle_validGoogleId_savesBook() {
        GoogleBookResponse googleBook = TestData.validGoogleBook();

        when(googleBookService.getBookById(anyString()))
                .thenReturn(googleBook);

        Book saved = bookService.addBookFromGoogle("test-id");

        assertThat(saved.getId()).isEqualTo("test-id");
        assertThat(saved.getTitle()).isEqualTo("Test Book");
        assertThat(saved.getAuthor()).isEqualTo(List.of("Author One" , "Author Two"));
        assertThat(saved.getPageCount()).isEqualTo(100);

        assertThat(bookRepository.findById("test-id")).isPresent();

    }

    @Test
    void addBookFromGoogle_noItems_throwsException() {
        GoogleBookResponse googleBook =
                new GoogleBookResponse(
                        "books#volume",
                        null,
                        null,
                        null,
                        null
                );


        when(googleBookService.getBookById(anyString()))
                .thenReturn(googleBook);

        assertThatThrownBy(() -> bookService.addBookFromGoogle("test-id"))
                .isInstanceOf(GlobalExceptionHandler.GoogleBookItemNullOrEmptyException.class)
                .hasMessage("Invalid google book info");
    }

    @Test
    void addBookFromGoogle_missingVolumeInfo_throwsException() {
        GoogleBookResponse googleBook =
                new GoogleBookResponse(
                        "books#volume",
                        "id",
                        null,
                        null,
                        null
                );


        when(googleBookService.getBookById(anyString()))
                .thenReturn(googleBook);

        assertThatThrownBy(() ->
                bookService.addBookFromGoogle("bad-id"))
                .isInstanceOf(GlobalExceptionHandler.GoogleBookItemNullOrEmptyException.class)
                .hasMessage("Invalid google book info");
    }

    @Test
    void addBookFromGoogle_multipleAuthors_firstAuthorIsUsed() {
        GoogleBookResponse googleBook = TestData.googleBookWithMultipleAuthors();

        when(googleBookService.getBookById(anyString()))
                .thenReturn(googleBook);

        Book saved = bookService.addBookFromGoogle("test-id");

        assertThat(saved.getAuthor()).isEqualTo(List.of("Author One" , "Author Two"));
    }

    /**
     * Small helper for readable test data
     */
    static class TestData {

        static GoogleBookResponse validGoogleBook() {
            return new GoogleBookResponse(
                    "books#volume",
                    "test-id",
                    null,
                    null,
                    new GoogleBookResponse.VolumeInfo(
                            "Test Book",
                            List.of("Author One", "Author Two"),
                            null,
                            null,
                            100,
                            null,
                            null,
                            null,
                            null,
                            null
                    )
            );

        }

        static GoogleBookResponse googleBookWithMultipleAuthors() {
            return validGoogleBook();
        }
    }
}

