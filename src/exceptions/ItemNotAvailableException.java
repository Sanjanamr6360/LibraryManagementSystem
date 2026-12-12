package exceptions;

/** Checked exception: thrown for an invalid issue/return operation. */
public class ItemNotAvailableException extends Exception {
    public ItemNotAvailableException(String message) {
        super(message);
    }
}
