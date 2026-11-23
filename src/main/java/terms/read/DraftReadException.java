package terms.read;

/** A folder that cannot be read as one agreement. The message is plain enough to print as it is. */
public class DraftReadException extends RuntimeException {

    public DraftReadException(String message) {
        super(message);
    }
}
