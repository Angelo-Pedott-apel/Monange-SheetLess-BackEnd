package monange.budget.api.rest;

import lombok.RequiredArgsConstructor;
import monange.budget.api.dto.scheduled.*;
import monange.budget.application.usecase.recurrence.GetRecurrenceRuleByIdUseCase;
import monange.budget.application.usecase.scheduled.*;
import monange.budget.domain.model.ScheduledTransaction;
import monange.budget.domain.model.RecurrenceRule;
import monange.budget.infrastructure.security.CustomUserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/scheduled-transactions")
@RequiredArgsConstructor
public class ScheduledTransactionController {

    private final PreviewScheduledTransactionsUseCase previewUseCase;
    private final GenerateScheduledTransactionsUseCase generateUseCase;
    private final RealizeScheduledTransactionUseCase realizeUseCase;
    private final SkipScheduledTransactionUseCase skipUseCase;
    private final GetRecurrenceRuleByIdUseCase getRecurrenceRuleByIdUseCase;

    @GetMapping("/preview/{ruleId}")
    public ResponseEntity<ScheduledTransactionListResponse> preview(
            @PathVariable UUID ruleId,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        RecurrenceRule rule = getRecurrenceRuleByIdUseCase.execute(ruleId,userId);

        List<ScheduledTransaction> preview = previewUseCase.execute(rule, userId);

        return ResponseEntity.ok(ScheduledTransactionListResponse.fromDomain(preview));
    }

    @PostMapping("/generate/{ruleId}")
    public ResponseEntity<ScheduledTransactionListResponse> generate(
            @PathVariable UUID ruleId,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        RecurrenceRule rule = getRecurrenceRuleByIdUseCase.execute(ruleId,userId);

        List<ScheduledTransaction> generated = generateUseCase.execute(rule, userId);

        return ResponseEntity.ok(ScheduledTransactionListResponse.fromDomain(generated));
    }

    @PostMapping("/{id}/realize")
    public ResponseEntity<ScheduledTransactionResponse> realize(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        ScheduledTransaction realized = realizeUseCase.execute(id, userId);

        return ResponseEntity.ok(ScheduledTransactionResponse.fromDomain(realized));
    }

    @PostMapping("/{id}/skip")
    public ResponseEntity<ScheduledTransactionResponse> skip(
            @PathVariable UUID id,
            Authentication authentication) {

        UUID userId = extractUserId(authentication);

        ScheduledTransaction skipped = skipUseCase.execute(id, userId);

        return ResponseEntity.ok(ScheduledTransactionResponse.fromDomain(skipped));
    }

    private UUID extractUserId(Authentication authentication) {
        CustomUserPrincipal principal = (CustomUserPrincipal) authentication.getPrincipal();
        return principal.getUserId();
    }
}
