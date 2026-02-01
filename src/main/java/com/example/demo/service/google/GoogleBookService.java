package com.example.demo.service.google;

import com.example.demo.external.google.GoogleBook;
import com.example.demo.external.google.GoogleBookResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.Console;

@Service
public class GoogleBookService {
    private final RestClient restClient;

    public GoogleBookService(@Value("${google.books.base-url:https://www.googleapis.com/books/v1}") String baseUrl
    ) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000);
        factory.setReadTimeout(50000);
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public GoogleBook searchBooks(String query, Integer maxResults, Integer startIndex) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/volumes")
                        .queryParam("q", query)
                        .queryParam("maxResults", maxResults != null ? maxResults : 10)
                        .queryParam("startIndex", startIndex != null ? startIndex : 0)
                        .build())
                .retrieve()
                .body(GoogleBook.class);
    }

    public GoogleBookResponse getBookById(String googleId) {
        String response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .pathSegment("volumes", googleId)
                        .build())
                .exchange((req, res) -> {
                    System.out.println("STATUS = " + res.getStatusCode());
                    return new String(res.getBody().readAllBytes());
                });

        return new GoogleBookResponse(
                "books#volume",
                "id",
                null,
                null,
                null
        );
    }
}

