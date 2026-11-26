package br.com.oficina.repository.jpa;

import java.math.BigDecimal;

import br.com.oficina.domain.NaturezaComponente;
import br.com.oficina.domain.UnidadeComponente;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class ComponentePrecoEmbeddable {
    @Column(nullable = false, length = 160)
    public String descricao;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public NaturezaComponente natureza;
    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal quantidade;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public UnidadeComponente unidade;
    @Column(name = "valor_unitario", nullable = false, precision = 12, scale = 2)
    public BigDecimal valorUnitario;
}
