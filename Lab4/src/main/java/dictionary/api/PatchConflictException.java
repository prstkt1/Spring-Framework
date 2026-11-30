package dictionary.api;

/** JSON Patch неможливо застосувати до поточного стану ресурсу (HTTP 409). */
public class PatchConflictException extends RuntimeException {

    public PatchConflictException(String message) {
        super(message);
    }
}
