package monange.budget.domain.repository;

import monange.budget.domain.model.ExpenseSubClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseSubClassificationRepository extends JpaRepository<ExpenseSubClassification,Long>{
}
