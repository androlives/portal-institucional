package br.com.oficina.boundary.dto;

import java.math.BigDecimal;

import br.com.oficina.domain.ComponentePreco;
import br.com.oficina.domain.NaturezaComponente;
import br.com.oficina.domain.UnidadeComponente;

public record ComponentePrecoResponse(String descricao, NaturezaComponente natureza, BigDecimal quantidade,
                                      UnidadeComponente unidade, BigDecimal valorUnitario, BigDecimal subtotal) {

    public static ComponentePrecoResponse de(ComponentePreco c) {
        return new ComponentePrecoResponse(c.descricao(), c.natureza(), c.quantidade(), c.unidade(),
                c.valorUnitario(), c.subtotal());
    }
}
