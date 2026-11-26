package br.com.oficina.catalogo.servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import br.com.oficina.application.GerenciarCatalogoServicos;
import br.com.oficina.domain.CategoriaServico;
import br.com.oficina.domain.ComponentePreco;
import br.com.oficina.domain.DadosServico;
import br.com.oficina.domain.NaturezaComponente;
import br.com.oficina.domain.ServicoCatalogo;
import br.com.oficina.domain.UnidadeComponente;
import br.com.oficina.domain.VeiculoReferencia;
import br.com.oficina.repository.ServicoCatalogoRepository;
import br.com.oficina.domain.RecursoNaoEncontradoException;

class GerenciarCatalogoServicosTest {

    private final List<ServicoCatalogo> banco = new ArrayList<>();
    private final GerenciarCatalogoServicos servico = new GerenciarCatalogoServicos(new ServicoCatalogoRepository() {
        @Override
        public List<ServicoCatalogo> listarOrdenado() {
            return banco.stream().sorted(Comparator.comparing(ServicoCatalogo::categoria)
                    .thenComparingInt(ServicoCatalogo::ordemExibicao)).toList();
        }

        @Override
        public Optional<ServicoCatalogo> buscarPorId(UUID id) {
            return banco.stream().filter(s -> s.id().equals(id)).findFirst();
        }

        @Override
        public void salvar(ServicoCatalogo s) {
            if (!banco.contains(s)) {
                banco.add(s);
            }
        }

        @Override
        public void remover(UUID id) {
            banco.removeIf(s -> s.id().equals(id));
        }
    });

    private static DadosServico dados(String nome, CategoriaServico categoria) {
        return new DadosServico(nome, categoria, new VeiculoReferencia("Audi", "A4", null, 2018), "Descrição", null,
                "/assets/x.jpg", null, List.of(new ComponentePreco("Mão de obra", NaturezaComponente.MAO_DE_OBRA,
                BigDecimal.ONE, UnidadeComponente.HORA, new BigDecimal("100"))));
    }

    @Test
    void ordemOmitidaVaiParaOFinalDaCategoria() {
        assertEquals(1, servico.criar(dados("a", CategoriaServico.PREMIUM), null).ordemExibicao());
        assertEquals(2, servico.criar(dados("b", CategoriaServico.PREMIUM), null).ordemExibicao());
        assertEquals(1, servico.criar(dados("c", CategoriaServico.CLASSICOS), null).ordemExibicao());
        assertEquals(9100, servico.criar(dados("d", CategoriaServico.PREMIUM), 9100).ordemExibicao());
        assertEquals(9101, servico.criar(dados("e", CategoriaServico.PREMIUM), null).ordemExibicao());
    }

    @Test
    void atualizarSemOrdemMantemPosicaoNaMesmaCategoriaEVaiAoFinalSeMudar() {
        ServicoCatalogo a = servico.criar(dados("a", CategoriaServico.PREMIUM), null);
        servico.criar(dados("b", CategoriaServico.PREMIUM), null);
        servico.criar(dados("c", CategoriaServico.CLASSICOS), null);

        assertEquals(1, servico.atualizar(a.id(), dados("a2", CategoriaServico.PREMIUM), null).ordemExibicao());
        assertEquals(2, servico.atualizar(a.id(), dados("a3", CategoriaServico.CLASSICOS), null).ordemExibicao());
    }

    @Test
    void removerRecompactaAsPosicoesDaCategoria() {
        ServicoCatalogo a = servico.criar(dados("a", CategoriaServico.PREMIUM), null);
        servico.criar(dados("b", CategoriaServico.PREMIUM), null);
        servico.criar(dados("c", CategoriaServico.PREMIUM), null);

        servico.remover(a.id());

        assertEquals(List.of(1, 2), servico.listar().stream().map(ServicoCatalogo::ordemExibicao).toList());
    }

    @Test
    void idInexistenteGeraNaoEncontrado() {
        assertThrows(RecursoNaoEncontradoException.class, () -> servico.remover(UUID.randomUUID()));
        assertThrows(RecursoNaoEncontradoException.class,
                () -> servico.atualizar(UUID.randomUUID(), dados("a", CategoriaServico.PREMIUM), null));
    }
}
