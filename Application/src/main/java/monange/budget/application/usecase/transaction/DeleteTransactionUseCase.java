package monange.budget.application.usecase.transaction;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeleteTransactionUseCase {

    private final TransactionRepository repository;

    @Transactional
    public void execute(UUID id) {
        repository.deleteById(id);
    }
}
