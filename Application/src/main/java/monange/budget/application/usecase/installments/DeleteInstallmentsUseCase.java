package monange.budget.application.usecase.installments;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.model.TransactionStatus;
import monange.budget.domain.repository.TransactionRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeleteInstallmentsUseCase {

    private final TransactionRepository repository;
    private final GroupPermissionService permissionService;

    @Transactional
    public void execute(UUID parentId, UUID requesterId, LocalDate fromDateInclusive) {
        // if parentId is a child we resolve root parent
        Transaction parent = repository.findById(parentId).orElse(null);
        UUID root = parent != null && parent.getParentTransactionId() != null ? parent.getParentTransactionId() : parentId;
        // permission check using root's group (if root present)
        if (parent != null) permissionService.validateCanEdit(parent.getGroupId(), requesterId);

        List<Transaction> series = repository.findByParentTransactionId(root);
        // rule: delete entire series except paid/processed
        List<Transaction> toDelete = series.stream()
                .filter(t -> (fromDateInclusive == null || !t.getDate().isBefore(fromDateInclusive)))
                .filter(t -> !(t.getStatus() == TransactionStatus.REALIZED))
                .toList();

        repository.deleteAll(toDelete);
    }
}
