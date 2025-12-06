package monange.budget.infrastructure.persistence.jpa;

import monange.budget.infrastructure.persistence.entity.TransactionEntity;
import monange.budget.infrastructure.repository.projection.CategoryAggProjection;
import monange.budget.infrastructure.repository.projection.PaymentMethodAggProjection;
import monange.budget.infrastructure.repository.projection.TrendAggProjection;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface JpaTransactionAnalyticsSpringRepository extends Repository<TransactionEntity, UUID> {
    // Aggregate by category (expenses or both depending on your WHERE)
    @Query(value = """
        SELECT t.category_id as categoryId,
               SUM(t.amount) as total,
               COUNT(*) as count
        FROM transactions t
        WHERE t.group_id = :groupId
          AND t.date BETWEEN :fromDate AND :toDate
          AND t.status = 'REALIZED'
          AND (:type IS NULL OR t.type = :type)
        GROUP BY t.category_id
        ORDER BY total DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<CategoryAggProjection> aggregateByCategory(
            @Param("groupId") UUID groupId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("type") String type,
            @Param("limit") int limit);

    @Query(value = """
        SELECT t.payment_method_id as paymentMethodId,
               SUM(t.amount) as total,
               COUNT(*) as count
        FROM transactions t
        WHERE t.group_id = :groupId
          AND t.date BETWEEN :fromDate AND :toDate
          AND t.status = 'REALIZED'
          AND (:type IS NULL OR t.type = :type)
        GROUP BY t.payment_method_id
        ORDER BY total DESC
        LIMIT :limit
        """, nativeQuery = true)
    List<PaymentMethodAggProjection> aggregateByPaymentMethod(
            @Param("groupId") UUID groupId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("type") String type,
            @Param("limit") int limit);

    // Trends (monthly default). This uses date_trunc for month and sums per type.
    @Query(value = """
    SELECT 
        CAST(
            CASE
                WHEN :period = 'month' THEN date_trunc('month', t.date)
                WHEN :period = 'week'  THEN date_trunc('week', t.date)
                WHEN :period = 'day'   THEN date_trunc('day', t.date)
                ELSE date_trunc('month', t.date)
            END 
        AS date) AS period,
        
        SUM(CASE 
            WHEN t.type = 'INCOME' THEN t.amount 
            ELSE 0 
        END) AS income,

        SUM(CASE 
            WHEN t.type = 'EXPENSE' THEN t.amount 
            ELSE 0 
        END) AS expense

    FROM transactions t
    WHERE t.group_id = :groupId
      AND t.date BETWEEN :fromDate AND :toDate
      AND t.status = 'REALIZED'

    GROUP BY period
    ORDER BY period
""", nativeQuery = true)
    List<TrendAggProjection> aggregateTrends(
            @Param("groupId") UUID groupId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("period") String period
    );

    // Balance: sum incomes - sum expenses
    @Query(value = """
        SELECT
          SUM(CASE WHEN t.type = 'INCOME' THEN t.amount ELSE 0 END)
          - SUM(CASE WHEN t.type = 'EXPENSE' THEN t.amount ELSE 0 END) as balance
        FROM transactions t
        WHERE t.group_id = :groupId
          AND t.date BETWEEN :fromDate AND :toDate
          AND t.status = 'REALIZED'
        """, nativeQuery = true)
    java.math.BigDecimal computeBalance(
            @Param("groupId") UUID groupId,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate);
}


