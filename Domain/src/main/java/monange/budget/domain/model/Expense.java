package monange.budget.domain.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Entity
@Table(name = "despesas")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_tipo_pagamento", nullable = false)
    private PaymentType tipoPagamento;

    @Column(name = "descricao", columnDefinition = "TEXT")
    private String descricao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_classificacao", nullable = false)
    private ExpenseClassification classificacao;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_sub_classificacao")
    private ExpenseSubClassification subClassificacao;

    @Column(name = "data", nullable = false)
    private LocalDate data;

    @Column(name = "valor", nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "parcela_atual")
    private Integer parcelaAtual;

    @Column(name = "parcela_total")
    private Integer parcelaTotal;

    public ExpenseSubClassification getSubClassificacao(){

        ExpenseSubClassification subClassification = this.subClassificacao;

        if(this.subClassificacao == null){
            subClassification = new ExpenseSubClassification();
        }
        return subClassification;
    }



}
