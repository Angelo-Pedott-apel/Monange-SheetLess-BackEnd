package monange.budget.application.usecase.transaction;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetTransactionUseCase {

    private final TransactionRepository repository;

    public Transaction execute(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }
}
