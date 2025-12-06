package monange.budget.domain.exception.paymentMethod;

public class InvalidPaymentMethodOperationException extends RuntimeException {

    public InvalidPaymentMethodOperationException(String message) {
        super(message);
    }
}
