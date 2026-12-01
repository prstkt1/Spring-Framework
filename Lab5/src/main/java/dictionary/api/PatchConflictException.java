package dictionary.api;


public class PatchConflictException extends RuntimeException {

    public PatchConflictException(String message) {
        super(message);
    }
}
