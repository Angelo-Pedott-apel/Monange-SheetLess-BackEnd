package monange.budget.domain.exception.paymentMethod;

import java.util.UUID;

public class PaymentMethodNotFoundException extends RuntimeException {
    public PaymentMethodNotFoundException(UUID id) {
        super("Payment method not found: " + id);
    }
}
