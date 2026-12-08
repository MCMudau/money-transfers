package secure.wiremit.transfers.models;

/**
 * The only statuses a transfer can have.
 * Matches the CHECK constraint on transfers.status in schema.sql.
 */
public enum TransferStatus {
    PENDING,
    PAID,
    FAILED,
    CANCELLED
}
