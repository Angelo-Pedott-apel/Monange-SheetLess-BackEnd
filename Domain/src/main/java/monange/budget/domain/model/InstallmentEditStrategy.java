package monange.budget.domain.model;

/**
 * Strategy for editing installments
 */
public enum InstallmentEditStrategy {
    RECONFIGURE,              // Change future installments
    RECALCULATE_PROPORTIONAL, // Adjust all proportionally
    ABORT                     // Cancel operation
}
