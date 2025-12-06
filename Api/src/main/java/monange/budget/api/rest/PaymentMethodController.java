package monange.budget.api.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import monange.budget.api.dto.paymentMethod.CreatePaymentMethodRequest;
import monange.budget.api.dto.paymentMethod.PaymentMethodListResponse;
import monange.budget.api.dto.paymentMethod.PaymentMethodResponse;
import monange.budget.api.dto.paymentMethod.UpdatePaymentMethodRequest;
import monange.budget.application.usecase.paymentMethod.*;
import monange.budget.domain.model.PaymentMethod;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payment-methods")
@RequiredArgsConstructor
public class PaymentMethodController {

    private final CreatePaymentMethodUseCase createPaymentMethodUseCase;
    private final GetPaymentMethodByIdUseCase getPaymentMethodByIdUseCase;
    private final ListPaymentMethodsByGroupUseCase listPaymentMethodsByGroupUseCase;
    private final UpdatePaymentMethodUseCase updatePaymentMethodUseCase;
    private final DeletePaymentMethodUseCase deletePaymentMethodUseCase;

    @PostMapping
    public ResponseEntity<PaymentMethodResponse> createPaymentMethod(
            @Valid @RequestBody CreatePaymentMethodRequest request,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        PaymentMethod paymentMethod = createPaymentMethodUseCase.execute(
                request.getGroupId(),
                request.getType(),
                request.getName(),
                request.getCurrency(),
                request.getClosingDay(),
                request.getDueDay(),
                userId
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(PaymentMethodResponse.fromDomain(paymentMethod));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentMethodResponse> getPaymentMethodById(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        PaymentMethod paymentMethod = getPaymentMethodByIdUseCase.execute(id, userId);

        return ResponseEntity.ok(PaymentMethodResponse.fromDomain(paymentMethod));
    }

    @GetMapping
    public ResponseEntity<PaymentMethodListResponse> listPaymentMethodsByGroup(
            @RequestParam UUID groupId,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        List<PaymentMethod> paymentMethods = listPaymentMethodsByGroupUseCase.execute(groupId, userId);

        return ResponseEntity.ok(PaymentMethodListResponse.fromDomain(paymentMethods));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentMethodResponse> updatePaymentMethod(
            @PathVariable UUID id,
            @Valid @RequestBody UpdatePaymentMethodRequest request,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        PaymentMethod paymentMethod = updatePaymentMethodUseCase.execute(
                id,
                userId,
                request.getType(),
                request.getName(),
                request.getCurrency(),
                request.getClosingDay(),
                request.getDueDay()
        );

        return ResponseEntity.ok(PaymentMethodResponse.fromDomain(paymentMethod));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaymentMethod(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        deletePaymentMethodUseCase.execute(id, userId);

        return ResponseEntity.noContent().build();
    }

    private UUID extractUserId(Authentication authentication) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        return principal.getUserId();
    }
}