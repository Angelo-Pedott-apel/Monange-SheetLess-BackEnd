package monange.budget.application.usecase.transaction;

import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.TransactionRepository;
import monange.budget.domain.service.TransactionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Use case for creating an installment transaction.
 * Generates multiple transactions based on installment count.
 */
@Service
@RequiredArgsConstructor
public class CreateInstallmentTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final TransactionDomainService domainService;

    /**
     * Execute the creation of installment transactions
     *
     * @param baseTransaction The base transaction template
     * @param installmentCount Number of installments to generate
     * @return List of created installment transactions
     */
    @Transactional
    public List<Transaction> execute(Transaction baseTransaction, int installmentCount) {

        if (installmentCount < 2) {
            throw new IllegalArgumentException("Installment count must be at least 2");
        }

        if (installmentCount > 120) {
            throw new IllegalArgumentException("Maximum 120 installments allowed");
        }

        // 2. Generate installments using domain service
        List<Transaction> installments = domainService.generateInstallments(
                baseTransaction,
                installmentCount
        );

        // 3. Set parent transaction ID (first installment becomes the parent)
        Transaction parent = installments.get(0);
        for (Transaction installment : installments) {
            installment = installment.toBuilder()
                    .parentTransactionId(parent.getId())
                    .build();
        }

        // 4. Save all installments
        return transactionRepository.saveAll(installments);
    }
}
