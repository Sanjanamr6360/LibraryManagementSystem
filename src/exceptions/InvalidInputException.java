package exceptions;

/** Unchecked exception: thrown when a field value is invalid. */
public class InvalidInputException extends IllegalArgumentException {
    public InvalidInputException(String message) {
        super(message);
    }
}
