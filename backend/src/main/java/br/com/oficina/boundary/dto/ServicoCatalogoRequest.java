package br.com.oficina.boundary.dto;

import java.time.LocalDate;
import java.util.List;

import br.com.oficina.domain.CategoriaServico;
import br.com.oficina.domain.DadosServico;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ServicoCatalogoRequest(
        @NotBlank @Size(max = 160) String nome,
        @NotNull CategoriaServico categoria,
        @Positive Integer ordemExibicao,
        @NotNull @Valid VeiculoReferenciaDto veiculoReferencia,
        @NotBlank @Size(max = 500) String descricao,
        @Size(max = 500) String observacaoEscopo,
        @NotBlank @Size(max = 200) @Pattern(regexp = "^/assets/[A-Za-z0-9._-]+$") String imagemUrl,
        LocalDate dataReferenciaPreco,
        @NotEmpty List<@Valid ComponentePrecoRequest> componentesPreco) {

    public DadosServico paraDados() {
        return new DadosServico(nome, categoria, veiculoReferencia.paraDominio(), descricao, observacaoEscopo,
                imagemUrl, dataReferenciaPreco,
                componentesPreco.stream().map(ComponentePrecoRequest::paraDominio).toList());
    }
}
