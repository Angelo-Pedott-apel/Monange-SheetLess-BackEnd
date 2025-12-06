package monange.budget.domain.service;

import monange.budget.domain.model.Transaction;
import org.hibernate.validator.constraints.UUID;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Domain service for Transaction-related business logic.
 * This encapsulates complex business rules that don't belong to a single entity.
 */
@Service
public class TransactionDomainService {

    /**
     * Calculate installment amounts, distributing the total as evenly as possible.
     * If the total doesn't divide evenly, the difference is added to the last installment.
     *
     * @param total The total amount to be divided
     * @param numberOfInstallments Number of installments
     * @return Array of installment amounts
     */
    public BigDecimal[] calculateInstallmentAmounts(BigDecimal total, int numberOfInstallments) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total must be positive");
        }
        if (numberOfInstallments <= 0) {
            throw new IllegalArgumentException("Number of installments must be positive");
        }

        BigDecimal[] amounts = new BigDecimal[numberOfInstallments];

        // Calculate base amount per installment (rounded down to 2 decimals)
        BigDecimal baseAmount = total.divide(
                BigDecimal.valueOf(numberOfInstallments),
                2,
                RoundingMode.DOWN
        );

        // Fill all installments with base amount
        for (int i = 0; i < numberOfInstallments; i++) {
            amounts[i] = baseAmount;
        }

        // Calculate remainder and add to last installment
        BigDecimal sum = baseAmount.multiply(BigDecimal.valueOf(numberOfInstallments));
        BigDecimal remainder = total.subtract(sum);
        amounts[numberOfInstallments - 1] = amounts[numberOfInstallments - 1].add(remainder);

        return amounts;
    }

    /**
     * Generate installment transactions from a base transaction.
     *
     * @param baseTransaction The template transaction
     * @param numberOfInstallments Number of installments to create
     * @return List of installment transactions
     */
    public List<Transaction> generateInstallments(
            Transaction baseTransaction,
            int numberOfInstallments) {

        if (numberOfInstallments <= 0) {
            throw new IllegalArgumentException("Number of installments must be positive");
        }

        BigDecimal[] amounts = calculateInstallmentAmounts(
                baseTransaction.getAmount(),
                numberOfInstallments
        );

        List<Transaction> installments = new ArrayList<Transaction>();

        for (int i = 0; i < numberOfInstallments; i++) {
            LocalDate installmentDate = baseTransaction.getDate().plusMonths(i);

            Transaction installment = baseTransaction.toBuilder()
                    .date(installmentDate)
                    .amount(amounts[i])
                    .installmentNumber(i + 1)
                    .installmentTotal(numberOfInstallments)
                    .build();

            installments.add(installment);
        }

        return installments;
    }

    /**
     * Recalculate installment amounts proportionally when the total changes.
     *
     * @param originalAmounts Original installment amounts
     * @param newTotal New total amount
     * @return New installment amounts
     */
    public BigDecimal[] recalculateProportionally(BigDecimal[] originalAmounts,
                                                  BigDecimal newTotal) {
        if (originalAmounts == null || originalAmounts.length == 0) {
            throw new IllegalArgumentException("Original amounts cannot be empty");
        }

        // Calculate original total
        BigDecimal originalTotal = BigDecimal.ZERO;
        for (BigDecimal amount : originalAmounts) {
            originalTotal = originalTotal.add(amount);
        }

        if (originalTotal.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Original total cannot be zero");
        }

        // Calculate proportion factor
        BigDecimal factor = newTotal.divide(originalTotal, 10, RoundingMode.HALF_UP);

        BigDecimal[] newAmounts = new BigDecimal[originalAmounts.length];
        BigDecimal sum = BigDecimal.ZERO;

        // Apply proportion to all but last installment
        for (int i = 0; i < originalAmounts.length - 1; i++) {
            newAmounts[i] = originalAmounts[i]
                    .multiply(factor)
                    .setScale(2, RoundingMode.DOWN);
            sum = sum.add(newAmounts[i]);
        }

        // Last installment gets the remainder to ensure exact total
        newAmounts[originalAmounts.length - 1] = newTotal.subtract(sum);

        return newAmounts;
    }

    /**
     * Adjust date for business day rules (e.g., when day doesn't exist in month)
     *
     * @param desiredDay Day of month (1-31)
     * @param month Month to adjust to
     * @return Adjusted date
     */
    public LocalDate adjustToBusinessDay(int desiredDay, LocalDate month) {
        int maxDayInMonth = month.lengthOfMonth();

        // If desired day doesn't exist in this month, use last day
        int actualDay = Math.min(desiredDay, maxDayInMonth);

        return LocalDate.of(month.getYear(), month.getMonth(), actualDay);
    }

    /**
     * Calculate the next occurrence date for a recurring transaction
     *
     * @param lastOccurrence Last occurrence date
     * @param dayOfMonth Desired day of month
     * @return Next occurrence date
     */
    public LocalDate calculateNextOccurrence(LocalDate lastOccurrence, int dayOfMonth) {
        LocalDate nextMonth = lastOccurrence.plusMonths(1);
        return adjustToBusinessDay(dayOfMonth, nextMonth);
    }

    /**
     * Validate if a user can edit a transaction based on business rules
     *
     * @param transaction Transaction to validate
     * @param userId User attempting the edit
     * @param creatorId Original creator ID
     * @return true if edit is allowed
     */
    public boolean canEditTransaction(Transaction transaction, UUID userId, UUID creatorId) {
        // Creator can always edit their own transactions
        if (creatorId.equals(userId)) {
            return true;
        }

        // Realized transactions older than 30 days require special permission
        if (transaction.isRealized() &&
                transaction.getDate().isBefore(LocalDate.now().minusDays(30))) {
            return false;
        }

        return true;
    }
}
