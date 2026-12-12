package exceptions;

/** Checked exception: thrown when an item ID already exists. */
public class DuplicateItemException extends Exception {
    public DuplicateItemException(String message) {
        super(message);
    }
}
