
package org.example;

import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.urlshortener.Main;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        classes = Main.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class UrlConcurrencyTest {

    private static final Logger log =
            LoggerFactory.getLogger(UrlConcurrencyTest.class);

    private static final int REQUEST_COUNT = 20;

    private static final String USERNAME = "k6tester";
    private static final String PASSWORD = "TestPass123!";

    @LocalServerPort
    private int port;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final HttpClient httpClient = HttpClient.newHttpClient();


    @Test
    void shouldReturnSameShortenedUrlForConcurrentRequestsFromSameUser()
            throws Exception {

        // 1. Register a new user
   //     registerUser();

        // 2. Login and obtain JWT
        String token = loginAndGetToken();

        // 3. Same URL for every request
        String originalUrl = "https://example.com/concurrency-test/" + UUID.randomUUID();
        String requestBody = objectMapper.writeValueAsString(
                Map.of("url", originalUrl)
        );

        // 4. Create synchronization mechanisms
        CountDownLatch ready = new CountDownLatch(REQUEST_COUNT);
        CountDownLatch start = new CountDownLatch(1);

        // 5. Create a dedicated thread pool
        ExecutorService executor =
                Executors.newFixedThreadPool(REQUEST_COUNT);

        List<CompletableFuture<HttpResponse<String>>> futures =
                new ArrayList<>();

        try {

            // 6. Submit all concurrent requests
            for (int i = 0; i < REQUEST_COUNT; i++) {

                final int requestId = i;

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:" + port + "/s"))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + token)
                        .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                        .build();

                CompletableFuture<HttpResponse<String>> future =
                        CompletableFuture.supplyAsync(() -> {

                            try {

                                // Signal that this worker is ready
                                ready.countDown();

                                log.info("Worker {} is ready", requestId);

                                // Wait until all workers are ready
                                start.await();

                                log.info("Worker {} sending request", requestId);

                                return httpClient.send(
                                        request,
                                        HttpResponse.BodyHandlers.ofString()
                                );

                            } catch (Exception e) {
                                throw new RuntimeException(
                                        "Request failed for worker " + requestId,
                                        e
                                );
                            }

                        }, executor);

                futures.add(future);
            }

            // 7. Wait until all workers are ready
            boolean allReady = ready.await(10, TimeUnit.SECONDS);

            // Release all workers
            start.countDown();

            assertTrue(allReady,
                    "Not all workers became ready within 10 seconds");

            log.info("All workers released. Sending {} requests.", REQUEST_COUNT);

            // 8. Collect all responses
            List<HttpResponse<String>> responses = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            // 9. Validate HTTP responses
            List<String> shortenedUrls = new ArrayList<>();

            for (int i = 0; i < responses.size(); i++) {

                HttpResponse<String> response = responses.get(i);

                log.info(
                        "Request {} completed with status {} and body {}",
                        i,
                        response.statusCode(),
                        response.body()
                );

                assertEquals(
                        200,
                        response.statusCode(),
                        "Request " + i + " should return HTTP 200"
                );

                JsonNode json = objectMapper.readTree(response.body());

                assertNotNull(
                        json.get("shortenedUrl"),
                        "Response should contain shortenedUrl"
                );

                shortenedUrls.add(
                        json.get("shortenedUrl").asText()
                );
            }

            // 10. Verify that all requests returned the same short URL
            String expectedShortenedUrl = shortenedUrls.get(0);

            assertTrue(
                    shortenedUrls.stream()
                            .allMatch(expectedShortenedUrl::equals),
                    "All concurrent requests should return the same shortened URL"
            );

            log.info(
                    "Concurrency test passed. All {} requests returned: {}",
                    REQUEST_COUNT,
                    expectedShortenedUrl
            );

        } finally {

            // Ensure workers are not left waiting
            start.countDown();

            // Shut down the executor
            executor.shutdownNow();

            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                log.warn("Executor did not terminate within 10 seconds");
            }
        }
    }


    // Register user before login
    private void registerUser() throws Exception {

        String registerBody = objectMapper.writeValueAsString(
                Map.of(
                        "userName", USERNAME,
                        "password", PASSWORD
                )
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/auth/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(registerBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        log.info(
                "Registration response: status={}, body={}",
                response.statusCode(),
                response.body()
        );

        assertEquals(
                201,
                response.statusCode(),
                "User registration should succeed"
        );
    }


    // Login and obtain JWT
    private String loginAndGetToken() throws Exception {

        String loginBody = objectMapper.writeValueAsString(
                Map.of(
                        "userName", USERNAME,
                        "password", PASSWORD
                )
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(
                200,
                response.statusCode(),
                "Login should succeed"
        );

        return objectMapper.readTree(response.body())
                .get("token")
                .asText();
    }
}
