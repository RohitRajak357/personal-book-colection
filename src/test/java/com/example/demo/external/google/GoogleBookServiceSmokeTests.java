package com.example.demo.external.google;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.demo.external.google.GoogleBook;
import com.example.demo.service.google.GoogleBookService;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Smoke test: Calls the real Google Books API. Intended for CI smoke, may be flaky without network.
 */
@SpringBootTest
@ActiveProfiles("test")
class GoogleBookServiceSmokeTests {

    static MockWebServer mockWebServer;

    @Autowired
    private GoogleBookService googleBookService;

    @BeforeAll
    static void startServer() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterAll
    static void stopServer() throws IOException {
        mockWebServer.shutdown();
    }

    @DynamicPropertySource
    static void overrideBaseUrl(DynamicPropertyRegistry registry) {
        registry.add("google.books.base-url",
                () -> mockWebServer.url("/").toString());
    }

    @Test
    @DisplayName("Search books: returns structured results for 'Effective Java'")
    void search_effectiveJava_returnsStructuredResults() throws Exception {
        enqueueFromFile("effectivejava.json");

        GoogleBook result =
                googleBookService.searchBooks("effective+java", 5, 0);

        assertThat(result).isNotNull();
        assertThat(result.kind()).isEqualTo("books#volumes");
        assertThat(result.items()).isNotEmpty();
    }

    @Test
    @DisplayName("Get book by ID: returns book details for valid Google book ID")
    void getBookById_returnsBookDetails() throws Exception {
        enqueueFromFile("effectivebookjava.json");

        GoogleBookResponse result = googleBookService.getBookById("test-id");

        assertThat(result).isNotNull();
        assertThat(result.volumeInfo().title())
                .isEqualTo("Effective Java");
    }


    @Test
    @DisplayName("Search books: throws exception when Google Books API returns server error")
    void search_throwsExceptionOnServerError() {
        mockWebServer.enqueue(new MockResponse().setResponseCode(500));

        assertThatThrownBy(() ->
                googleBookService.searchBooks("error", 5, 0)
        ).isInstanceOf(Exception.class);
    }

    // -------- HELPER --------

    private void enqueueFromFile(String fileName) throws Exception {
        String body = Files.readString(
                Path.of("src/test/resources", fileName)
        );

        mockWebServer.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody(body)
        );
    }
}
