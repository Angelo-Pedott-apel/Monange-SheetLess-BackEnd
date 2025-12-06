package monange.budget.domain.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "classificacao")
public class ExpenseClassification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "classificacao", nullable = false, length = 100)
    private String classificacao;

    @OneToMany(mappedBy = "classificacao", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ExpenseSubClassification> subClassificacoes;
}
