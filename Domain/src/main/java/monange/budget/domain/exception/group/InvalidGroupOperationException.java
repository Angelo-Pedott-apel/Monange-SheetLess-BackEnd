package monange.budget.domain.exception.group;

public class InvalidGroupOperationException extends RuntimeException {
    public InvalidGroupOperationException(String message) {
        super(message);
    }
}