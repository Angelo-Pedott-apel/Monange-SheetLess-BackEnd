package monange.budget.api.rest;

import monange.budget.application.usecase.dashboard.GetAnalyticsByCategoryUseCase;
import monange.budget.application.usecase.dashboard.GetAnalyticsByPaymentMethodUseCase;
import monange.budget.application.usecase.dashboard.GetTrendsUseCase;
import monange.budget.application.usecase.dashboard.GetDashboardUseCase;
import monange.budget.domain.model.CategoryAggregation;
import monange.budget.domain.model.PaymentMethodAggregation;
import monange.budget.domain.model.TrendPoint;
import monange.budget.domain.service.GroupPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DashboardController {

    private final GetDashboardUseCase getDashboardUseCase;
    private final GetAnalyticsByCategoryUseCase byCategoryUseCase;
    private final GetAnalyticsByPaymentMethodUseCase byPaymentMethodUseCase;
    private final GetTrendsUseCase trendsUseCase;
    private final GroupPermissionService permissionService;

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> dashboard(
            @RequestParam UUID groupId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Authentication auth) {

        UUID userId = ((monange.budget.infrastructure.security.CustomUserPrincipal) auth.getPrincipal()).getUserId();

        permissionService.validateMembership(groupId, userId);

        GetDashboardUseCase.DashboardResult result = getDashboardUseCase.execute(groupId, from, to);

        DashboardResponse resp = new DashboardResponse(
                result.getBalance(),
                result.getTopCategories().stream().map(this::mapCategory).collect(Collectors.toList()),
                result.getTrends().stream().map(this::mapTrend).collect(Collectors.toList())
        );

        return ResponseEntity.ok(resp);
    }

    @GetMapping("/analytics/by-category")
    public ResponseEntity<List<CategoryResponse>> byCategory(
            @RequestParam UUID groupId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false, defaultValue = "10") int limit,
            Authentication auth) {

        UUID userId = ((monange.budget.infrastructure.security.CustomUserPrincipal) auth.getPrincipal()).getUserId();
        permissionService.validateMembership(groupId, userId);

        List<CategoryAggregation> rows = byCategoryUseCase.execute(groupId, from, to, limit);
        List<CategoryResponse> resp = rows.stream().map(this::mapCategory).collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/analytics/by-payment-method")
    public ResponseEntity<List<PaymentMethodResponse>> byPaymentMethod(
            @RequestParam UUID groupId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false, defaultValue = "10") int limit,
            Authentication auth) {

        UUID userId = ((monange.budget.infrastructure.security.CustomUserPrincipal) auth.getPrincipal()).getUserId();
        permissionService.validateMembership(groupId, userId);

        List<PaymentMethodAggregation> rows = byPaymentMethodUseCase.execute(groupId, from, to, limit);
        List<PaymentMethodResponse> resp = rows.stream().map(this::mapPayment).collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/analytics/trends")
    public ResponseEntity<List<TrendResponse>> trends(
            @RequestParam UUID groupId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false, defaultValue = "monthly") String granularity,
            Authentication auth) {

        UUID userId = ((monange.budget.infrastructure.security.CustomUserPrincipal) auth.getPrincipal()).getUserId();
        permissionService.validateMembership(groupId, userId);

        List<TrendPoint> rows = trendsUseCase.execute(groupId, from, to, granularity);
        List<TrendResponse> resp = rows.stream().map(this::mapTrend).collect(Collectors.toList());
        return ResponseEntity.ok(resp);
    }

    private CategoryResponse mapCategory(CategoryAggregation a) {
        return new CategoryResponse(a.getCategoryId(), a.getCategoryName(), a.getTotal(), a.getCount());
    }

    private PaymentMethodResponse mapPayment(PaymentMethodAggregation p) {
        return new PaymentMethodResponse(p.getPaymentMethodId(), p.getPaymentMethodName(), p.getTotal(), p.getCount());
    }

    private TrendResponse mapTrend(TrendPoint t) {
        return new TrendResponse(t.getPeriod(), t.getIncome(), t.getExpense());
    }

    // DTO classes (could be top-level classes/files)
    public record DashboardResponse(java.math.BigDecimal balance, List<CategoryResponse> topCategories, List<TrendResponse> trends) {}
    public record CategoryResponse(UUID id, String name, java.math.BigDecimal total, long count) {}
    public record PaymentMethodResponse(UUID id, String name, java.math.BigDecimal total, long count) {}
    public record TrendResponse(LocalDate period, java.math.BigDecimal income, java.math.BigDecimal expense) {}
}

