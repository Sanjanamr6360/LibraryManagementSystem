package exceptions;

/** Checked exception: thrown when no library item has the requested ID. */
public class ItemNotFoundException extends Exception {
    public ItemNotFoundException(String message) {
        super(message);
    }
}
