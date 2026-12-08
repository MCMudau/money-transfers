package secure.wiremit.transfers.dto;

import java.math.BigDecimal;

/**
 * The JSON body of POST /transfers:
 * { "customerId": 1, "recipientId": 2, "amount": 100.00 }
 */
public record CreateTransferRequest(Long customerId, Long recipientId, BigDecimal amount) {
}
