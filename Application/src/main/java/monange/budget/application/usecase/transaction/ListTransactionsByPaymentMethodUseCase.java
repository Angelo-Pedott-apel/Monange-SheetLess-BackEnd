package monange.budget.application.usecase.transaction;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class ListTransactionsByPaymentMethodUseCase {

    private final TransactionRepository repository;


    public List<Transaction> execute(UUID paymentMethodId) {return repository.findByPaymentMethod(paymentMethodId);}
}
