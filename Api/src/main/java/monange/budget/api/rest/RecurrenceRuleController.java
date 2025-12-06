package monange.budget.api.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import monange.budget.api.dto.recurrence.*;
import monange.budget.application.usecase.recurrence.*;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recurrence-rules")
@RequiredArgsConstructor
public class RecurrenceRuleController {

    private final CreateRecurrenceRuleUseCase createRecurrenceRuleUseCase;
    private final GetRecurrenceRuleByIdUseCase getRecurrenceRuleByIdUseCase;
    private final ListRecurrenceRulesByGroupUseCase listRecurrenceRulesByGroupUseCase;
    private final UpdateRecurrenceRuleUseCase updateRecurrenceRuleUseCase;
    private final DeactivateRecurrenceRuleUseCase deactivateRecurrenceRuleUseCase;

    @PostMapping
    public ResponseEntity<RecurrenceRuleResponse> create(
            @Valid @RequestBody CreateRecurrenceRuleRequest request,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        RecurrenceRule rule = createRecurrenceRuleUseCase.execute(
                request.getGroupId(),
                userId,
                request.getCategoryId(),
                request.getPaymentMethodId(),
                request.getAmount(),
                request.getCurrency(),
                request.getInterval(),
                request.getDayOfMonth(),
                request.getStartDate(),
                request.getEndDate(),
                request.isActive()

        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(RecurrenceRuleResponse.fromDomain(rule));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecurrenceRuleResponse> getById(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        RecurrenceRule rule = getRecurrenceRuleByIdUseCase.execute(id, userId);

        return ResponseEntity.ok(RecurrenceRuleResponse.fromDomain(rule));
    }

    @GetMapping
    public ResponseEntity<RecurrenceRuleListResponse> listByGroup(
            @RequestParam UUID groupId,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        List<RecurrenceRule> rules = listRecurrenceRulesByGroupUseCase.execute(groupId, userId);

        return ResponseEntity.ok(RecurrenceRuleListResponse.fromDomain(rules));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecurrenceRuleResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateRecurrenceRuleRequest request,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        RecurrenceRule updated = updateRecurrenceRuleUseCase.execute(
                id,
                userId,
                request.getCategoryId(),
                request.getPaymentMethodId(),
                request.getAmount(),
                request.getCurrency(),
                request.getInterval(),
                request.getDayOfMonth(),
                request.getStartDate(),
                request.getEndDate(),
                request.isActive()
        );

        return ResponseEntity.ok(RecurrenceRuleResponse.fromDomain(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        deactivateRecurrenceRuleUseCase.execute(id, userId);

        return ResponseEntity.noContent().build();
    }

    private UUID extractUserId(Authentication authentication) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        return principal.getUserId();
    }
}
