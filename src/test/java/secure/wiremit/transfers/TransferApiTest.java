package secure.wiremit.transfers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;

// Starts the whole app on a random free port, connected to the real database
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "/test-data.sql", executionPhase = ExecutionPhase.BEFORE_TEST_CLASS)
class TransferApiTest {

    // Spring puts the random port it picked here
    @Value("${local.server.port}")
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void createTransferWithAmountBelowMinimumReturns400() throws Exception {
        // Arrange: amount 5 is below the minimum of 10
        String body = """
                {"customerId": 1, "recipientId": 1, "amount": 5}
                """;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url("/transfers")))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        // Act
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Assert
        assertEquals(400, response.statusCode());
    }

    @Test
    void getExistingTransferReturns200AndTheTransfer() throws Exception {
        // Arrange: transfer 1 exists in the sample data
        HttpRequest request = HttpRequest.newBuilder(URI.create(url("/transfers/1")))
                .GET()
                .build();

        // Act
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Assert
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"id\":1"), "Body should contain transfer id 1");
    }
}