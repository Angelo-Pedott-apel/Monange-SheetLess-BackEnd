package monange.budget.api.rest;

import monange.budget.api.dto.transaction.TransactionDtoMapper;
import monange.budget.api.dto.user.UserResponse;
import monange.budget.api.dto.transaction.CreateTransactionRequest;
import monange.budget.api.dto.transaction.TransactionResponse;
import monange.budget.application.usecase.transaction.*;
import monange.budget.domain.model.Transaction;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for Transaction operations.
 * Handles all HTTP requests related to transactions.
 */
@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transactions", description = "Transaction management endpoints")
public class TransactionController {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final CreateInstallmentTransactionUseCase createInstallmentUseCase;
    private final GetTransactionUseCase getTransactionUseCase;
    private final ListTransactionsUseCase listTransactionsUseCase;
    private final UpdateTransactionUseCase updateTransactionUseCase;
    private final DeleteTransactionUseCase deleteTransactionUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;
    private final ListTransactionsByPaymentMethodAndDateUseCase listTransactionsByPaymentMethodAndDateUseCase;
    private final ListTransactionsByPaymentMethodUseCase listTransactionsByPaymentMethodUseCase;

    private final TransactionDtoMapper mapper;

    /**
     * Create a new transaction
     * POST /api/v1/transactions
     */
    @PostMapping
    @Operation(summary = "Create a new transaction",
            description = "Creates a single transaction or multiple installment transactions")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transaction created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> createTransaction(
            @Valid @RequestBody CreateTransactionRequest request,
            @RequestHeader("X-Group-Id") UUID groupId,
            @RequestHeader("X-User-Id") UUID userId) {

        log.info("Creating transaction for group: {}, user: {}", groupId, userId);

        // Convert DTO to Domain
        Transaction transaction = mapper.toDomain(request, groupId, userId);

        // Check if installment transaction
        if (request.getInstallmentTotal() != null && request.getInstallmentTotal() > 1) {
            // Create installments
            List<Transaction> installments = createInstallmentUseCase.execute(
                    transaction,
                    request.getInstallmentTotal()
            );

            List<TransactionResponse> responses = mapper.toResponseList(installments);

            log.info("Created {} installments for transaction", installments.size());
            return ResponseEntity.status(HttpStatus.CREATED).body(responses);
        } else {
            // Create single transaction
            Transaction created = createTransactionUseCase.execute(
                    groupId,
                    request.getPaymentMethodId(),
                    userId,
                    request.getCategoryId(),
                    request.getAmount(),
                    request.getCurrency(),
                    request.getDate(),
                    request.getType(),
                    request.getStatus(),
                    request.getDescription(),
                    request.getInstallmentNumber(),
                    request.getInstallmentTotal(),
                    request.getParentTransactionId()
            );
            TransactionResponse response = mapper.toResponse(created);

            log.info("Created transaction with id: {}", created.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
    }

    /**
     * Get a transaction by ID
     * GET /api/v1/transactions/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID",
            description = "Retrieves a single transaction by its unique identifier")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transaction found"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<TransactionResponse> getTransaction(
            @Parameter(description = "Transaction ID")
            @PathVariable UUID id) {

        log.info("Fetching transaction with id: {}", id);

        Transaction transaction = getTransactionUseCase.execute(id);
        TransactionResponse response = mapper.toResponse(transaction);

        return ResponseEntity.ok(response);
    }

    /**
     * List all transactions for a group
     * GET /api/v1/transactions
     */
    @GetMapping
    @Operation(summary = "List transactions",
            description = "Lists all transactions for a group, optionally filtered by date range")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<TransactionResponse>> listTransactions(
            @RequestHeader("X-Group-Id") UUID groupId,
            @Parameter(description = "Start date (optional)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @Parameter(description = "End date (optional)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        log.info("Listing transactions for group: {}", groupId);

        List<Transaction> transactions;

        if (startDate != null && endDate != null) {
            // Filter by date range
            log.info("Filtering by date range: {} to {}", startDate, endDate);
            transactions = listTransactionsUseCase.execute(groupId, startDate, endDate);
        } else {
            // Get all transactions
            transactions = listTransactionsUseCase.execute(groupId);
        }

        List<TransactionResponse> responses = mapper.toResponseList(transactions);

        log.info("Found {} transactions", transactions.size());
        return ResponseEntity.ok(responses);
    }

    /**
     * Update a transaction
     * PUT /api/v1/transactions/{id}
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a transaction",
            description = "Updates an existing transaction. Only provided fields will be updated.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transaction updated successfully"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<TransactionResponse> updateTransaction(
            @Parameter(description = "Transaction ID")
            @PathVariable UUID id,
            @Valid @RequestBody UserResponse.UpdateTransactionRequest request,
            @RequestHeader("X-Group-Id") UUID groupId,
            @RequestHeader("X-User-Id") UUID userId) {

        log.info("Updating transaction: {} by user: {}", id, userId);

        // Get existing transaction
        Transaction existing = getTransactionUseCase.execute(id);

        // Apply updates from request
        Transaction updated = mapper.updateFromRequest(existing, request);


        // Execute update
        Transaction result = updateTransactionUseCase.execute(
                id,
                userId,
                updated.getAmount(),
                updated.getDate(),
                updated.getCurrency(),
                updated.getCategoryId(),
                updated.getPaymentMethodId(),
                updated.getDescription());


        TransactionResponse response = mapper.toResponse(result);

        log.info("Transaction {} updated successfully", id);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a transaction
     * DELETE /api/v1/transactions/{id}
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a transaction",
            description = "Permanently deletes a transaction")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Transaction deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<Void> deleteTransaction(
            @Parameter(description = "Transaction ID")
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID userId) {

        log.info("Deleting transaction: {} by user: {}", id, userId);

        deleteTransactionUseCase.execute(id);

        log.info("Transaction {} deleted successfully", id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get all installments for a parent transaction
     * GET /api/v1/transactions/{id}/installments
     */
    @GetMapping("/{id}/installments")
    @Operation(summary = "Get installments",
            description = "Retrieves all installments for a parent transaction")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Installments retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<TransactionResponse>> getInstallments(
            @Parameter(description = "Parent transaction ID")
            @PathVariable UUID id) {

        log.info("Fetching installments for parent transaction: {}", id);

        // This would need a new use case - ListInstallmentsUseCase
        // For now, we'll throw an exception
        throw new UnsupportedOperationException("Not implemented yet. Create ListInstallmentsUseCase");
    }


    @GetMapping("/list")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transaction found"),
            @ApiResponse(responseCode = "404", description = "Transaction not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<TransactionResponse>> listByCategory(
            @Parameter(description = "categoryId")
            @RequestParam(required = false)
            UUID categoryId) {


        List<Transaction> transactions = listTransactionsByCategoryUseCase.execute(categoryId);
        System.out.println(transactions);
        return ResponseEntity.ok(mapper.toResponseList(transactions));
    }

    /**
     * List all transactions for a payment method and a date
     * GET /api/v1/transactions
     */
    @GetMapping("/list-by-payment")
    @Operation(summary = "List transactions",
            description = "List all transactions for a payment method and a date")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<List<TransactionResponse>> listTransactionByPayment(
            @RequestParam("X-Payment-Method-Id") UUID paymentMethodId,
            @Parameter(description = "Start date (optional)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @Parameter(description = "End date (optional)")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        log.info("Listing transactions for payment method: {}", paymentMethodId);

        List<Transaction> transactions;

        if (startDate != null && endDate != null) {
            // Filter by date range
            log.info("Filtering by date range: {} to {}", startDate, endDate);
            transactions = listTransactionsByPaymentMethodAndDateUseCase.execute(paymentMethodId, startDate, endDate);
        } else {
            transactions = listTransactionsByPaymentMethodUseCase.execute(paymentMethodId);
        }

        List<TransactionResponse> responses = mapper.toResponseList(transactions);

        log.info("Found {} transactions", transactions.size());
        return ResponseEntity.ok(responses);
    }
}