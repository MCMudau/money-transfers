package secure.wiremit.transfers.exceptions;

/** The thing asked for in the URL does not exist. Becomes HTTP 404. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
