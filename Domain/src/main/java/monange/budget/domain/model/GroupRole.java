package monange.budget.domain.model;

/**
 * User role within a group
 */
public enum GroupRole {
    OWNER,   // Full control, can delete group
    ADMIN,   // Can manage members and settings
    EDITOR,  // Can create and edit transactions
    VIEWER   // Read-only access
}
