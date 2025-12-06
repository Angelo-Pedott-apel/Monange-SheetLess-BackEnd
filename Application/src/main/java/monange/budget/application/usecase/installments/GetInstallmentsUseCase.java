package monange.budget.application.usecase.installments;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetInstallmentsUseCase {
    private final TransactionRepository repository;

    public List<Transaction> execute(UUID parentTransactionId) {
        return repository.findByParentTransactionId(parentTransactionId);
    }
}
