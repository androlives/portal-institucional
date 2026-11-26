package br.com.oficina.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record ComponentePreco(String descricao, NaturezaComponente natureza, BigDecimal quantidade,
                              UnidadeComponente unidade, BigDecimal valorUnitario) {
    public ComponentePreco {
        if (Textos.emBranco(descricao) || natureza == null || unidade == null) {
            throw new RegraDeNegocioException("Descrição, natureza e unidade do componente são obrigatórias.");
        }
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new RegraDeNegocioException("A quantidade do componente deve ser maior que zero.");
        }
        if (valorUnitario == null || valorUnitario.signum() < 0) {
            throw new RegraDeNegocioException("O valor unitário do componente não pode ser negativo.");
        }
    }

    public BigDecimal subtotal() {
        return quantidade.multiply(valorUnitario).setScale(2, RoundingMode.HALF_UP);
    }
}
