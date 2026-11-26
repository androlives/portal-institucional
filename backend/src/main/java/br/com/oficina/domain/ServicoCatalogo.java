package br.com.oficina.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class ServicoCatalogo {
    public static final String MOEDA = "BRL";

    private final UUID id;
    private int ordemExibicao;
    private DadosServico dados;

    private ServicoCatalogo(UUID id, int ordemExibicao, DadosServico dados) {
        this.id = id;
        this.ordemExibicao = validarOrdem(ordemExibicao);
        this.dados = dados;
    }

    public static ServicoCatalogo novo(DadosServico dados, int ordemExibicao) {
        return new ServicoCatalogo(UUID.randomUUID(), ordemExibicao, dados);
    }

    public static ServicoCatalogo reconstituir(UUID id, int ordemExibicao, DadosServico dados) {
        return new ServicoCatalogo(id, ordemExibicao, dados);
    }

    public void atualizar(DadosServico dados, int ordemExibicao) {
        this.ordemExibicao = validarOrdem(ordemExibicao);
        this.dados = dados;
    }

    public void definirOrdem(int novaOrdem) {
        this.ordemExibicao = validarOrdem(novaOrdem);
    }

    private static int validarOrdem(int ordem) {
        if (ordem < 1) {
            throw new RegraDeNegocioException("A ordem de exibição deve ser maior ou igual a 1.");
        }
        return ordem;
    }

    public BigDecimal precoTotalReferencia() {
        return dados.componentesPreco().stream().map(ComponentePreco::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public UUID id() {
        return id;
    }

    public int ordemExibicao() {
        return ordemExibicao;
    }

    public DadosServico dados() {
        return dados;
    }

    public CategoriaServico categoria() {
        return dados.categoria();
    }
}
