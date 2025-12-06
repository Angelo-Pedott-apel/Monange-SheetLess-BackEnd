package monange.budget.application.usecase.installments;

import lombok.RequiredArgsConstructor;
import monange.budget.domain.exception.installments.InvalidInstallmentConfigurationException;
import monange.budget.domain.exception.transaction.TransactionNotFoundException;
import monange.budget.domain.model.Transaction;
import monange.budget.domain.repository.TransactionRepository;
import monange.budget.domain.service.GroupPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UpdateInstallmentUseCase {

    private final TransactionRepository repository;
    private final GroupPermissionService permissionService;

    @Transactional
    public Transaction execute(
            UUID installmentId,
            UUID userId,
            BigDecimal newAmount, // nullable if not changing
            LocalDate newDate, // nullable if not changing
            String scope, // "SINGLE"|"FUTURE"|"SERIES"
            String editingStrategy // "RECALCULATE_PROPORTIONAL" etc.
    ) {
        Transaction target = repository.findById(installmentId)
                .orElseThrow(() -> new TransactionNotFoundException(installmentId));

        permissionService.validateCanEdit(target.getGroupId(), userId);

        UUID parentId = target.getParentTransactionId() == null ? target.getId() : target.getParentTransactionId();

        if ("SINGLE".equalsIgnoreCase(scope)) {
            Transaction modified = target.toBuilder()
                    .amount(newAmount != null ? newAmount.setScale(2, RoundingMode.HALF_UP) : target.getAmount())
                    .date(newDate != null ? newDate : target.getDate())
                    .build();
            modified.validate();
            return repository.save(modified);
        }

        // FUTURE or SERIES
        List<Transaction> series = repository.findByParentTransactionId(parentId);
        series = series.stream().sorted(Comparator.comparing(Transaction::getInstallmentNumber)).toList();

        // determine affected subset
        List<Transaction> affected;
        if ("FUTURE".equalsIgnoreCase(scope)) {
            affected = series.stream().filter(t -> !t.getDate().isBefore(target.getDate())).toList();
        } else { // SERIES
            affected = series;
        }

        if (newAmount != null && "RECALCULATE_PROPORTIONAL".equalsIgnoreCase(editingStrategy)) {
            // proportionally resize affected installments
            BigDecimal oldSum = affected.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal diff = newAmount.subtract(target.getAmount()); // change for target installment only
            BigDecimal newTotalForAffected = oldSum.add(diff);
            if (newTotalForAffected.compareTo(BigDecimal.ZERO) <= 0) {
                throw new InvalidInstallmentConfigurationException("resulting amounts invalid");
            }

            // compute ratio and reassign amounts proportionally
            List<Transaction> recalculated = new java.util.ArrayList<>(affected.stream().map(t -> {
                BigDecimal proportion = t.getAmount().divide(oldSum, 10, RoundingMode.HALF_UP);
                BigDecimal newAmt = newTotalForAffected.multiply(proportion).setScale(2, RoundingMode.DOWN);
                return t.toBuilder().amount(newAmt).build();
            }).toList());

            // handle rounding remainder: distribute to earliest
            BigDecimal sumRecalculated = recalculated.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal remainder = newTotalForAffected.subtract(sumRecalculated).setScale(2, RoundingMode.HALF_UP);
            int i = 0;
            while (remainder.compareTo(BigDecimal.ZERO) > 0 && i < recalculated.size()) {
                recalculated.set(i, recalculated.get(i).toBuilder().amount(recalculated.get(i).getAmount().add(BigDecimal.valueOf(0.01))).build());
                remainder = remainder.subtract(BigDecimal.valueOf(0.01));
                i++;
            }

            // merge recalculated back into series
            List<Transaction> toSave = series.stream().map(t -> {
                Transaction maybe = recalculated.stream().filter(r -> r.getId().equals(t.getId())).findFirst().orElse(t);
                if (t.getId().equals(target.getId()) && newDate != null) {
                    maybe = maybe.toBuilder().date(newDate).build();
                }
                return maybe;
            }).toList();

            repository.saveAll(toSave);
            return repository.findById(target.getId()).orElseThrow();
        }

        // other strategies: RECONFIGURE (keep amounts) or ABORT
        if ("ABORT".equalsIgnoreCase(editingStrategy) && newAmount != null) {
            throw new InvalidInstallmentConfigurationException("Changing amounts aborted by strategy");
        }

        // RECONFIGURE or simple date change
        // apply date/amount only to the scope target(s)
        List<Transaction> toSave = series.stream().map(t -> {
            if (affected.stream().anyMatch(a -> a.getId().equals(t.getId()))) {
                BigDecimal amt = (t.getId().equals(target.getId()) && newAmount != null) ? newAmount.setScale(2, RoundingMode.HALF_UP) : t.getAmount();
                LocalDate date = (t.getId().equals(target.getId()) && newDate != null) ? newDate : t.getDate();
                return t.toBuilder().amount(amt).date(date).build();
            }
            return t;
        }).toList();

        repository.saveAll(toSave);
        return repository.findById(target.getId()).orElseThrow();
    }
}
