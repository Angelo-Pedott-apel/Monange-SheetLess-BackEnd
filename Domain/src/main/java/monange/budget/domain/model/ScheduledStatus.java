package monange.budget.domain.model;

/**
 * Scheduled transaction status
 */
public enum ScheduledStatus {
    PENDING,    // Waiting to be generated
    GENERATED,  // Transaction created
    SKIPPED     // User chose to skip this occurrence
}
