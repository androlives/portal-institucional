package br.com.oficina.catalogo.servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import br.com.oficina.domain.RegraDeNegocioException;
import br.com.oficina.domain.CategoriaServico;
import br.com.oficina.domain.ComponentePreco;
import br.com.oficina.domain.DadosServico;
import br.com.oficina.domain.NaturezaComponente;
import br.com.oficina.domain.ServicoCatalogo;
import br.com.oficina.domain.UnidadeComponente;
import br.com.oficina.domain.VeiculoReferencia;

class ServicoCatalogoDominioTest {

    private static ComponentePreco c(String desc, NaturezaComponente n, String qtd, UnidadeComponente u, String valor) {
        return new ComponentePreco(desc, n, new BigDecimal(qtd), u, new BigDecimal(valor));
    }

    private static ServicoCatalogo servico(List<ComponentePreco> componentes) {
        return ServicoCatalogo.novo(new DadosServico("Revisão essencial", CategoriaServico.PREMIUM,
                new VeiculoReferencia("Audi", "A4", "2.0 TFSI", 2018), "Troca de óleo e filtro.", null,
                "/assets/servico-revisao-audi-a4.jpg", null, componentes), 1);
    }

    @Test
    void totalDaRevisaoA4EhNoventaEOitocentos() {
        ServicoCatalogo s = servico(List.of(
                c("Óleo e filtro", NaturezaComponente.PECA_MATERIAL, "1", UnidadeComponente.CONJUNTO, "450.00"),
                c("Consumíveis e checagem", NaturezaComponente.OUTRO, "1", UnidadeComponente.ITEM, "110.00"),
                c("Mão de obra", NaturezaComponente.MAO_DE_OBRA, "1.50", UnidadeComponente.HORA, "220.00")));
        assertEquals(new BigDecimal("330.00"), s.dados().componentesPreco().get(2).subtotal());
        assertEquals(new BigDecimal("890.00"), s.precoTotalReferencia());
    }

    @Test
    void subtotalArredondaComDuasCasasHalfUp() {
        ComponentePreco comp = c("x", NaturezaComponente.OUTRO, "0.33", UnidadeComponente.ITEM, "10.05"); // 3.3165
        assertEquals(new BigDecimal("3.32"), comp.subtotal());
    }

    @Test
    void semComponentesEhRecusado() {
        assertThrows(RegraDeNegocioException.class, () -> servico(List.of()));
    }

    @Test
    void quantidadeZeroEValorNegativoSaoRecusados() {
        assertThrows(RegraDeNegocioException.class,
                () -> c("x", NaturezaComponente.OUTRO, "0", UnidadeComponente.ITEM, "1"));
        assertThrows(RegraDeNegocioException.class,
                () -> c("x", NaturezaComponente.OUTRO, "1", UnidadeComponente.ITEM, "-1"));
    }
}
