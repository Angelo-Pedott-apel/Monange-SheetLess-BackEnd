package monange.budget.domain.model;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "sub_classificacao")
public class ExpenseSubClassification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_classificacao", nullable = false)
    private ExpenseClassification classificacao;

    @Column(name = "sub_classificacao", nullable = false, length = 100)
    private String subClassificacao;

}
