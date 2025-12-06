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
public class ListTransactionsByPaymentMethodAndDateUseCase {

    private final TransactionRepository repository;

    public List<Transaction> execute(UUID paymentMethodId, LocalDate start, LocalDate end){
        return repository.findByPaymentMethodAndDateBetween(paymentMethodId,start,end);
    };
}
