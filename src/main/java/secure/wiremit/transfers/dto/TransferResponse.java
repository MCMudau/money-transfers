package secure.wiremit.transfers.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import secure.wiremit.transfers.models.Transfer;
import secure.wiremit.transfers.models.TransferStatus;

/**
 * What the API returns for a transfer. We return this instead of the
 * Transfer entity so the JSON shape is fixed and Jackson never tries
 * to load the lazy customer and recipient objects.
 */
public record TransferResponse(
        Long id,
        Long customerId,
        Long recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        TransferStatus status,
        OffsetDateTime createdAt) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getCustomer().getId(),
                transfer.getRecipient().getId(),
                transfer.getAmount(),
                transfer.getFee(),
                transfer.getTotal(),
                transfer.getStatus(),
                transfer.getCreatedAt());
    }
}
