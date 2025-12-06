package monange.budget.api.rest;


import lombok.RequiredArgsConstructor;
import monange.budget.api.dto.transaction.TransactionResponse;
import monange.budget.application.usecase.transaction.CreateTransactionUseCase;
import monange.budget.application.usecase.installments.GetInstallmentsUseCase;
import monange.budget.application.usecase.installments.UpdateInstallmentUseCase;
import monange.budget.application.usecase.installments.DeleteInstallmentsUseCase;
import monange.budget.domain.model.Transaction;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class InstallmentController {

    private final CreateTransactionUseCase createTx;
    private final GetInstallmentsUseCase getInstallments;
    private final UpdateInstallmentUseCase updateInstallment;
    private final DeleteInstallmentsUseCase deleteInstallments;

    // Helper method to extract user id (you said CustomUserPrincipal exists)
    private UUID extractUserId(Authentication auth) {
        var principal = (CustomUserPrincipal) auth.getPrincipal(); // adjust import/package
        return principal.getUserId();
    }

    @PutMapping("/{id}/installment")
    public ResponseEntity<TransactionResponse> updateInstallment(
            @PathVariable UUID id,
            @RequestParam(required = false, defaultValue = "SINGLE") String scope,
            @RequestParam(required = false, defaultValue = "RECALCULATE_PROPORTIONAL") String editingStrategy,
            @RequestBody UpdateInstallmentRequest req,
            Authentication authentication
    ) {
        UUID userId = extractUserId(authentication);
        Transaction updated = updateInstallment.execute(
                id, userId,
                req.amount(),
                req.date(),
                scope,
                editingStrategy
        );
        return ResponseEntity.ok(mapToResponse(updated));
    }

    @DeleteMapping("/{parentId}/installments")
    public ResponseEntity<Void> deleteInstallments(@PathVariable UUID parentId,
                                                   @RequestParam(required = false) String fromDate, // yyyy-MM-dd optional for deleting only future
                                                   Authentication authentication) {
        UUID userId = extractUserId(authentication);
        java.time.LocalDate from = fromDate == null ? null : java.time.LocalDate.parse(fromDate);
        deleteInstallments.execute(parentId, userId, from);
        return ResponseEntity.noContent().build();
    }

    private TransactionResponse mapToResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getGroupId(),
                t.getPaymentMethodId(),
                t.getCreatedBy(),
                t.getCategoryId(),
                t.getAmount(),
                t.getCurrency(),
                t.getDate(),
                t.getType().name(),
                t.getStatus().name(),
                t.getDescription(),
                t.getInstallmentNumber(),
                t.getInstallmentTotal(),
                t.getParentTransactionId(),
                t.getCreatedAt(),
                t.getUpdatedAt()
        );
    }

    private TransactionResponseWithInstallments mapToResponseWithInstallments(Transaction root, List<Transaction> series) {
        var rootResp = mapToResponse(root);
        var installments = series.stream().map(this::mapToResponse).collect(Collectors.toList());
        return new TransactionResponseWithInstallments(rootResp, installments);
    }

    // DTOs used only for controller mapping
    public static record UpdateInstallmentRequest(
            java.math.BigDecimal amount,
            java.time.LocalDate date
    ) {}

    public static record TransactionResponseWithInstallments(
            TransactionResponse root,
            List<TransactionResponse> installments
    ) {}
}

