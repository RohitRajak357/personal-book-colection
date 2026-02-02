package com.example.demo.repository;

import com.example.demo.entity.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookRepositoryTests {

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("Save books and retrieve all records successfully")
    void testSaveAndFindAll() {
        Book book1 = new Book("one", "Title One", List.of("Author A"));
        Book book2 = new Book("two", "Title Two", List.of("Author B"));

        bookRepository.save(book1);
        bookRepository.save(book2);

        List<Book> books = bookRepository.findAll();

        assertThat(books).hasSize(2);
        assertThat(books)
                .extracting(Book::getTitle)
                .containsExactlyInAnyOrder("Title One", "Title Two");
    }

    @Test
    @DisplayName("Save book with page count and verify it is persisted")
    void testSaveWithPageCount() {
        Book book = new Book("three", "Clean Code", List.of("Robert Martin"), 464);

        bookRepository.save(book);

        List<Book> books = bookRepository.findAll();

        assertThat(books).hasSize(1);
        assertThat(books.get(0).getPageCount()).isEqualTo(464);
    }

    @Test
    @DisplayName("Find all returns empty list when database has no records")
    void testFindAllWhenDatabaseIsEmpty() {
        List<Book> books = bookRepository.findAll();
        assertThat(books).isEmpty();
    }

    @Test
    @DisplayName("Saving a book with an existing ID overrides the previous record")
    void testSaveWithSameIdOverridesExistingRecord() {
        Book first = new Book("dup", "Old Title", List.of("Old Author"));
        Book updated = new Book("dup", "New Title", List.of("New Author"), 300);

        bookRepository.save(first);
        bookRepository.save(updated);

        List<Book> books = bookRepository.findAll();

        assertThat(books).hasSize(1);
        assertThat(books.get(0).getTitle()).isEqualTo("New Title");
        assertThat(books.get(0).getPageCount()).isEqualTo(300);
    }


    @Test
    @DisplayName("Save book with null page count without errors")
    void testSaveWhenPageCountIsNull() {
        Book book = new Book("nullPage", "No Page Count", List.of("Unknown"), null);

        bookRepository.save(book);

        Optional<Book> saved = bookRepository.findById("nullPage");

        assertThat(saved).isPresent();
        assertThat(saved.get().getPageCount()).isNull();
    }

    @Test
    @DisplayName("Save book with long title and author values")
    void testSaveWithLongTitleAndAuthor() {
        String longTitle = "T".repeat(200);
        List<String> longAuthor = List.of("A".repeat(200));

        Book book = new Book("longFields", longTitle, longAuthor, 123);

        bookRepository.save(book);

        Optional<Book> saved = bookRepository.findById("longFields");

        assertThat(saved).isPresent();
        assertThat(saved.get().getTitle()).isEqualTo(longTitle);
        assertThat(saved.get().getAuthor()).isEqualTo(longAuthor);
    }

    @Test
    @DisplayName("Find by ID returns empty result when book does not exist")
    void testFindByIdReturnsEmptyForUnknownId() {
        Optional<Book> result = bookRepository.findById("does-not-exist");
        assertThat(result).isEmpty();
    }
}
