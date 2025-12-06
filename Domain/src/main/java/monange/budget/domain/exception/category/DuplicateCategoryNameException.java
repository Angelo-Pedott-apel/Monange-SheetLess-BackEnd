package monange.budget.domain.exception.category;

import java.util.UUID;

public class DuplicateCategoryNameException extends RuntimeException {
    public DuplicateCategoryNameException(String categoryName, UUID groupId) {
        super(String.format("Category with name '%s' already exists in group %s", categoryName, groupId));
    }
}