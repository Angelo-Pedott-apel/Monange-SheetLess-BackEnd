package monange.budget.domain.exception.paymentMethod;

import java.util.UUID;

public class PaymentMethodHasTransactionsException extends RuntimeException {
    public PaymentMethodHasTransactionsException(UUID id) {
        super("Cannot delete payment method with id " + id + " because it has associated transactions");
    }
}