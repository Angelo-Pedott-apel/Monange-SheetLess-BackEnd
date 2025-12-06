package monange.budget.domain.exception.installments;

public class InstallmentLimitExceededException extends RuntimeException {
    public InstallmentLimitExceededException(String msg) { super(msg); }
}