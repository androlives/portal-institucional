package br.com.oficina.boundary.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import br.com.oficina.domain.CategoriaServico;
import br.com.oficina.domain.DadosServico;
import br.com.oficina.domain.ServicoCatalogo;

public record ServicoCatalogoResponse(UUID id, String nome, CategoriaServico categoria, int ordemExibicao,
                                      VeiculoReferenciaDto veiculoReferencia, String descricao,
                                      String observacaoEscopo, String imagemUrl, LocalDate dataReferenciaPreco,
                                      List<ComponentePrecoResponse> componentesPreco,
                                      BigDecimal precoTotalReferencia, String moeda) {

    public static ServicoCatalogoResponse de(ServicoCatalogo s) {
        DadosServico d = s.dados();
        return new ServicoCatalogoResponse(s.id(), d.nome(), d.categoria(), s.ordemExibicao(),
                VeiculoReferenciaDto.de(d.veiculoReferencia()), d.descricao(), d.observacaoEscopo(), d.imagemUrl(),
                d.dataReferenciaPreco(), d.componentesPreco().stream().map(ComponentePrecoResponse::de).toList(),
                s.precoTotalReferencia(), ServicoCatalogo.MOEDA);
    }
}
