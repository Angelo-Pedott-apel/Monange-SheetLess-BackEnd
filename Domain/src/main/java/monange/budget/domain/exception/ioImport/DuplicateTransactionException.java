package monange.budget.domain.exception.ioImport;

public class DuplicateTransactionException extends ImportException {
    public DuplicateTransactionException(String message) { super(message); }
}
