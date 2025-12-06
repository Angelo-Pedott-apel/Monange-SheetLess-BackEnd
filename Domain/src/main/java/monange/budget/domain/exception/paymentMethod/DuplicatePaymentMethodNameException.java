package monange.budget.domain.exception.paymentMethod;

import java.util.UUID;

public class DuplicatePaymentMethodNameException extends RuntimeException {

    public DuplicatePaymentMethodNameException(String name, UUID groupId) {
        super("A payment method named '" + name + "' already exists in group " + groupId);
    }
}
