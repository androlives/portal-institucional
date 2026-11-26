package br.com.oficina.domain;

import java.time.LocalDate;
import java.util.List;


public record DadosServico(String nome, CategoriaServico categoria, VeiculoReferencia veiculoReferencia,
                           String descricao, String observacaoEscopo, String imagemUrl,
                           LocalDate dataReferenciaPreco, List<ComponentePreco> componentesPreco) {
    public DadosServico {
        if (Textos.emBranco(nome) || Textos.emBranco(descricao) || Textos.emBranco(imagemUrl)
                || categoria == null || veiculoReferencia == null) {
            throw new RegraDeNegocioException("Nome, categoria, veículo de referência, descrição e imagem são obrigatórios.");
        }
        if (componentesPreco == null || componentesPreco.isEmpty()) {
            throw new RegraDeNegocioException("O serviço precisa de ao menos um componente de preço.");
        }
        nome = nome.trim();
        descricao = descricao.trim();
        observacaoEscopo = Textos.aparadoOuNulo(observacaoEscopo);
        componentesPreco = List.copyOf(componentesPreco);
    }
}
