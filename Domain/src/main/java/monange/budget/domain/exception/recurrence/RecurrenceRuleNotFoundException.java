package monange.budget.domain.exception.recurrence;

public class RecurrenceRuleNotFoundException extends RuntimeException {
    public RecurrenceRuleNotFoundException(String message) {
        super(message);
    }

    public RecurrenceRuleNotFoundException() {
        super("Recurrence rule not found");
    }
}
