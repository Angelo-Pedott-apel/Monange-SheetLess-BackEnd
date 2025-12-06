package monange.budget.domain.repository;

import monange.budget.domain.model.ExpenseClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseClassificationRepository extends JpaRepository<ExpenseClassification,Long>{

}
