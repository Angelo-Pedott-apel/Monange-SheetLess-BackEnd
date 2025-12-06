package monange.budget.domain.exception.category;

import java.util.UUID;

public class CategoryHasTransactionsException extends RuntimeException {
    public CategoryHasTransactionsException(UUID categoryId) {
        super("Cannot delete category " + categoryId + " because it has associated transactions");
    }
}