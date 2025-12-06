package monange.budget.domain.model;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "tipo_pagamento")
public class PaymentType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pagamento", nullable = false)
    private Payment pagamento;

    @Column(name = "tipo_pagamento", nullable = false, length = 100)
    private String tipoPagamento;

    @Column(name = "dia_fechamento", nullable = false)
    private Integer diaFechamento;
}
