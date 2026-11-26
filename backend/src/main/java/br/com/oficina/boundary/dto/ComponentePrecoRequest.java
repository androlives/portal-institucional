package br.com.oficina.boundary.dto;

import java.math.BigDecimal;

import br.com.oficina.domain.ComponentePreco;
import br.com.oficina.domain.NaturezaComponente;
import br.com.oficina.domain.UnidadeComponente;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ComponentePrecoRequest(@NotBlank @Size(max = 160) String descricao, @NotNull NaturezaComponente natureza,
                                     @NotNull @Positive BigDecimal quantidade, @NotNull UnidadeComponente unidade,
                                     @NotNull @PositiveOrZero BigDecimal valorUnitario) {

    public ComponentePreco paraDominio() {
        return new ComponentePreco(descricao, natureza, quantidade, unidade, valorUnitario);
    }
}
