package com.example.demo.external.google;

import com.example.demo.external.google.GoogleBook;
import com.example.demo.service.google.GoogleBookService;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test using a mock server to simulate Google Books API.
 * Serves the JSON from src/test/resources/effectivejava.json.
 */
@SpringBootTest
@ActiveProfiles("test")
class GoogleBookServiceMockServerTests {

    static MockWebServer server;

    @Autowired
    private GoogleBookService googleBookService;

    @BeforeAll
    static void startServer() throws IOException {
        server = new MockWebServer();
        server.start();
    }

    @AfterAll
    static void stopServer() throws IOException {
        server.shutdown();
    }

    @DynamicPropertySource
    static void overrideBaseUrl(DynamicPropertyRegistry registry) {
        registry.add("google.books.base-url", () -> server.url("/").toString());
    }

    @BeforeEach
    void clearQueue() {
        server.getDispatcher();
    }

    @Test
    @DisplayName("Search books: returns Effective Java when Google Books API responds successfully")
    void search_mocked_returnsEffectiveJava() throws Exception {
        enqueueFromFile("effectivejava.json");

        GoogleBook result = googleBookService.searchBooks("effective+java", 5, 0);

        assertThat(result).isNotNull();
        assertThat(result.kind()).isEqualTo("books#volumes");
        assertThat(result.items()).isNotEmpty();
        assertThat(result.items().get(0).volumeInfo().title())
                .isEqualTo("Effective Java");
    }

    @Test
    @DisplayName("Search books: returns multiple items when API responds with more than one result")
    void search_returnsMultipleItems() {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "kind": "books#volumes",
                          "totalItems": 2,
                          "items": [
                            { "id": "1", "volumeInfo": { "title": "Book One" } },
                            { "id": "2", "volumeInfo": { "title": "Book Two" } }
                          ]
                        }
                        """));

        GoogleBook result = googleBookService.searchBooks("books", 2, 0);

        assertThat(result.items()).hasSize(2);
        assertThat(result.items().get(0).volumeInfo().title()).isEqualTo("Book One");
        assertThat(result.items().get(1).volumeInfo().title()).isEqualTo("Book Two");
    }

    @Test
    @DisplayName("Search books: returns empty items list when no books are found")
    void search_returnsEmptyItemsList() {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "kind": "books#volumes",
                          "totalItems": 0,
                          "items": []
                        }
                        """));

        GoogleBook result = googleBookService.searchBooks("unknown", 5, 0);

        assertThat(result.items()).isEmpty();
    }

    @Test
    @DisplayName("Search books: handles item without volumeInfo gracefully")
    void search_returnsItemWithoutVolumeInfo() {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "kind": "books#volumes",
                          "totalItems": 1,
                          "items": [
                            { "id": "x1" }
                          ]
                        }
                        """));

        GoogleBook result = googleBookService.searchBooks("broken", 5, 0);

        assertThat(result.items()).hasSize(1);
        assertThat(result.items().get(0).volumeInfo()).isNull();
    }

    @Test
    @DisplayName("Search books: supports multiple authors in volume information")
    void search_returnsMultipleAuthors() {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""
                        {
                          "kind": "books#volumes",
                          "totalItems": 1,
                          "items": [
                            {
                              "id": "auth1",
                              "volumeInfo": {
                                "title": "Multi Author Book",
                                "authors": ["A1", "A2", "A3"]
                              }
                            }
                          ]
                        }
                        """));

        GoogleBook result = googleBookService.searchBooks("authors", 5, 0);

        assertThat(result.items().get(0).volumeInfo().authors())
                .containsExactly("A1", "A2", "A3");
    }

    @Test
    @DisplayName("Search books: throws exception when Google Books API returns 500 error")
    void search_throwsExceptionOnServerError() {
        server.enqueue(new MockResponse().setResponseCode(500));

        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                googleBookService.searchBooks("error", 5, 0)
        ).isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Get book by ID: returns book details when valid Google book ID is provided")
    void getBookById_returnsBook() {
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("""
                {
                  "kind": "books#volume",
                  "id": "gid123",
                  "volumeInfo": {
                    "title": "Effective Java",
                    "authors": ["Joshua Bloch"],
                    "pageCount": 416
                  }
                }
                """));


        GoogleBookResponse result = googleBookService.getBookById("gid123");

        assertThat(result).isNotNull();
        assertThat(result.volumeInfo().title())
                .isEqualTo("Effective Java");
    }

    // ---------- HELPERS ----------

    private void enqueueFromFile(String fileName) throws Exception {
        String body = Files.readString(Path.of("src/test/resources", fileName));
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody(body));
    }
}
