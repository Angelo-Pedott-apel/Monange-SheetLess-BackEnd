package monange.budget.application.util;

import monange.budget.domain.model.RecurrenceInterval;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class InstallmentCalculator {

    public static final int SCALE = 2;
    public static List<BigDecimal> splitAmountEqual(BigDecimal total, int count) {
        BigDecimal base = total.divide(BigDecimal.valueOf(count), SCALE, RoundingMode.DOWN);
        List<BigDecimal> parts = new ArrayList<>();
        BigDecimal sum = BigDecimal.ZERO;
        for (int i = 0; i < count; i++) {
            parts.add(base);
            sum = sum.add(base);
        }
        BigDecimal remainder = total.subtract(sum).setScale(SCALE, RoundingMode.HALF_UP);
        // remainder should be >= 0 and < count * 0.01
        for (int i = 0; remainder.compareTo(BigDecimal.ZERO) > 0 && i < count; i++) {
            parts.set(i, parts.get(i).add(BigDecimal.valueOf(0.01)));
            remainder = remainder.subtract(BigDecimal.valueOf(0.01));
        }
        return parts;
    }

    public static LocalDate resolveDateForInstallment(LocalDate startDate, int installmentIndex, Integer dayOfMonth, RecurrenceInterval interval) {
        // installmentIndex: 0-based
        LocalDate candidate;
        switch (interval) {
            case DAILY:
                candidate = startDate.plusDays(installmentIndex);
                break;
            case WEEKLY:
                candidate = startDate.plusWeeks(installmentIndex);
                break;
            case MONTHLY:
                LocalDate base = startDate.plusMonths(installmentIndex);
                if (dayOfMonth != null) {
                    int day = Math.min(dayOfMonth, base.lengthOfMonth());
                    candidate = base.withDayOfMonth(day);
                } else {
                    // keep same day or fallback to last day
                    int day = Math.min(startDate.getDayOfMonth(), base.lengthOfMonth());
                    candidate = base.withDayOfMonth(day);
                }
                break;
            case YEARLY:
                candidate = startDate.plusYears(installmentIndex);
                if (dayOfMonth != null) {
                    int day = Math.min(dayOfMonth, candidate.lengthOfMonth());
                    candidate = candidate.withDayOfMonth(day);
                }
                break;
            default:
                candidate = startDate.plusMonths(installmentIndex);
        }
        return candidate;
    }
}

