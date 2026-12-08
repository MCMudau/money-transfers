package secure.wiremit.transfers.exceptions;

/** The request clashes with the current state, e.g. cancelling a PAID transfer. Becomes HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
