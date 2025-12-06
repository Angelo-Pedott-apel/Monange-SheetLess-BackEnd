package monange.budget.api.dto.transaction;

import monange.budget.api.dto.user.UserResponse;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.model.TransactionStatus;
import monange.budget.domain.model.TransactionType;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Mapper class to convert between Transaction DTOs and Domain models.
 *
 * This is a dedicated mapper class for clean separation of concerns.
 * It handles the conversion logic between the API layer (DTOs) and Domain layer (entities).
 */
@Component
public class TransactionDtoMapper {

    /**
     * Convert CreateTransactionRequest DTO to Domain Transaction model
     *
     * @param request The incoming request DTO
     * @param groupId The group ID from authenticated user context
     * @param userId The user ID from authenticated user
     * @return Domain Transaction object ready for business logic
     */
    public Transaction toDomain(CreateTransactionRequest request, UUID groupId, UUID userId) {
        return Transaction.builder()
                .id(UUID.randomUUID()) // Generate new ID
                .groupId(groupId)
                .paymentMethodId(request.getPaymentMethodId())
                .createdBy(userId)
                .categoryId(request.getCategoryId())
                .amount(request.getAmount())
                .currency(request.getCurrency().toUpperCase())
                .date(request.getDate())
                .type(request.getType())
                .status(TransactionStatus.REALIZED) // Default to REALIZED
                .description(request.getDescription())
                .installmentNumber(request.getInstallmentNumber()) // Will be set by use case if installments requested
                .installmentTotal(request.getInstallmentTotal())
                .parentTransactionId(null)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    /**
     * Update existing Domain Transaction with data from UpdateTransactionRequest
     *
     * @param existing The existing domain transaction
     * @param request The update request DTO
     * @return Updated domain transaction
     */
    public Transaction updateFromRequest(Transaction existing, UserResponse.UpdateTransactionRequest request) {
        // Use builder pattern with toBuilder() from Lombok
        var builder = existing.toBuilder()
                .updatedAt(Instant.now());

        // Only update fields that are present in the request (not null)
        if (request.getAmount() != null) {
            builder.amount(request.getAmount());
        }
        if (request.getDate() != null) {
            builder.date(request.getDate());
        }
        if (request.getCategoryId() != null) {
            builder.categoryId(request.getCategoryId());
        }
        if (request.getPaymentMethodId() != null) {
            builder.paymentMethodId(request.getPaymentMethodId());
        }
        if (request.getCurrency() != null) {
            builder.currency(request.getCurrency().toUpperCase());
        }
        if (request.getType() != null) {
            builder.type(TransactionType.valueOf(request.getType().toUpperCase()));
        }
        if (request.getDescription() != null) {
            builder.description(request.getDescription());
        }

        return builder.build();
    }

    /**
     * Convert Domain Transaction to Response DTO
     *
     * @param transaction Domain transaction
     * @return Response DTO for API clients
     */
    public TransactionResponse toResponse(Transaction transaction) {
        if (transaction == null) {
            return null;
        }

        return TransactionResponse.builder()
                .id(transaction.getId())
                .groupId(transaction.getGroupId())
                .categoryId(transaction.getCategoryId())
                .paymentMethodId(transaction.getPaymentMethodId())
                .createdBy(transaction.getCreatedBy())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .date(transaction.getDate())
                .type(transaction.getType().name())
                .status(transaction.getStatus().name())
                .description(transaction.getDescription())
                .installmentNumber(transaction.getInstallmentNumber())
                .installmentTotal(transaction.getInstallmentTotal())
                .parentTransactionId(transaction.getParentTransactionId())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }

    /**
     * Convert a list of Domain Transactions to Response DTOs
     * Useful for list endpoints
     */
    public java.util.List<TransactionResponse> toResponseList(java.util.List<Transaction> transactions) {
        if (transactions == null) {
            return java.util.Collections.emptyList();
        }

        return transactions.stream()
                .map(this::toResponse)
                .toList();
    }
}