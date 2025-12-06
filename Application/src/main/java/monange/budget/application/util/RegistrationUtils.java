package monange.budget.application.util;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import monange.budget.application.usecase.category.CreateCategoryUseCase;
import monange.budget.application.usecase.group.CreateGroupUseCase;
import monange.budget.application.usecase.paymentMethod.CreatePaymentMethodUseCase;
import monange.budget.domain.model.Group;
import monange.budget.domain.model.PaymentMethodType;
import monange.budget.domain.model.User;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegistrationUtils {

    private final CreateGroupUseCase createGroupUseCase;
    private final CreateCategoryUseCase createCategoryUseCase;
    private final CreatePaymentMethodUseCase createPaymentMethodUseCase;

    @Transactional
    public void setupNewUser(User user,
                             boolean generateDefaultCategories,
                             boolean generateDefaultPaymentMethods) {

        // 1. Create DEFAULT GROUP
        Group defaultGroup = createGroupUseCase.execute("My Budget", user.getId());

        UUID groupId = defaultGroup.getId();
        UUID userId = user.getId();

        // 2. Create DEFAULT CATEGORIES
        if (generateDefaultCategories) {
            createDefaultCategories(groupId, userId);
        }

        // 3. Create DEFAULT PAYMENT METHODS
        if (generateDefaultPaymentMethods) {
            createDefaultPaymentMethods(groupId, userId);
        }
    }

    private void createDefaultCategories(UUID groupId, UUID userId) {
        createCategoryUseCase.execute(groupId, "Food", "Food & groceries", userId);
        createCategoryUseCase.execute(groupId, "Transport", "Public transport, fuel, etc.", userId);
        createCategoryUseCase.execute(groupId, "Utilities", "Electricity, Water, Internet", userId);
    }

    private void createDefaultPaymentMethods(UUID groupId, UUID userId) {
        createPaymentMethodUseCase.execute(
                groupId,
                PaymentMethodType.CASH,
                "Cash",
                "EUR",
                null,
                null,
                userId
        );

        createPaymentMethodUseCase.execute(
                groupId,
                PaymentMethodType.CREDIT_CARD,
                "Default Credit Card",
                "EUR",
                25,
                5,
                userId
        );
    }
}
