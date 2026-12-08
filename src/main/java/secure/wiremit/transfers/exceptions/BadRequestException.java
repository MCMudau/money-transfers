package secure.wiremit.transfers.exceptions;

/** Invalid input from the client. Becomes HTTP 400. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
