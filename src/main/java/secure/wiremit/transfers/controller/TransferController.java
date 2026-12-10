package secure.wiremit.transfers.controller;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import secure.wiremit.transfers.dto.CreateTransferRequest;
import secure.wiremit.transfers.dto.CustomerResponse;
import secure.wiremit.transfers.dto.RecipientResponse;
import secure.wiremit.transfers.dto.TransferResponse;
import secure.wiremit.transfers.models.TransferStatus;
import secure.wiremit.transfers.services.TransferService;

/**
 * All API endpoints. Each method only maps HTTP to the service;
 * errors are turned into 400/404/409 by GlobalExceptionHandler.
 */
@RestController
public class TransferController {

    private final TransferService transferService;
    private final DataSource dataSource;

    public TransferController(TransferService transferService, DataSource dataSource) {
        this.transferService = transferService;
        this.dataSource = dataSource;
    }

    /**
     * GET /health: {"status": "ok"} if the database answers,
     * otherwise 503 with {"status": "error"}.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        // try-with-resources returns the connection to the pool afterwards.
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(2)) { // wait at most 2 seconds
                return ResponseEntity.ok(Map.of("status", "ok"));
            }
        } catch (Exception e) {
            // fall through to the error response below
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("status", "error", "error", "Database is unreachable"));
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse createTransfer(@RequestBody CreateTransferRequest request) {
        return transferService.createTransfer(request);
    }

    @GetMapping("/transfers")
    public List<TransferResponse> getAllTransfers() {
        return transferService.getAllTransfers();
    }

    @GetMapping("/transfers/{id}")
    public TransferResponse getTransfer(@PathVariable Long id) {
        return transferService.getTransfer(id);
    }

    @PatchMapping("/transfers/{id}/cancel")
    public TransferResponse cancelTransfer(@PathVariable Long id) {
        return transferService.cancelTransfer(id);
    }

    @GetMapping("/customers")
    public List<CustomerResponse> getCustomers() {
        return transferService.getCustomers();
    }

    @GetMapping("/customers/{id}/recipients")
    public List<RecipientResponse> getCustomerRecipients(@PathVariable Long id) {
        return transferService.getCustomerRecipients(id);
    }

    // ?status= is optional. Spring converts "PAID" to TransferStatus.PAID;
    // an unknown value becomes a 400 in GlobalExceptionHandler.
    @GetMapping("/customers/{id}/transfers")
    public List<TransferResponse> getCustomerTransfers(
            @PathVariable Long id,
            @RequestParam(required = false) TransferStatus status) {
        return transferService.getCustomerTransfers(id, status);
    }
}
