package monange.budget.domain.exception.scheduled;

public class ScheduledTransactionNotFoundException extends RuntimeException {
    public ScheduledTransactionNotFoundException(String message) {
        super(message);
    }

    public ScheduledTransactionNotFoundException() {
        super("Scheduled transaction not found");
    }
}
