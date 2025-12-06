package monange.budget.application.usecase.transaction;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListTransactionsUseCase {

    private final TransactionRepository repository;

    public List<Transaction> execute(UUID groupId) {
        return repository.findByGroupId(groupId);
    }

    public List<Transaction> execute(UUID groupId, LocalDate start, LocalDate end) {
        if (start == null || end == null)
            throw new IllegalArgumentException("Start and end date required");

        return repository.findByGroupIdAndDateBetween(groupId, start, end);
    }
}
