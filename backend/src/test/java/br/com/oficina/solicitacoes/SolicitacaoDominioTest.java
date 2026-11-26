package br.com.oficina.solicitacoes;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import br.com.oficina.domain.RegraDeNegocioException;
import br.com.oficina.domain.Endereco;
import br.com.oficina.domain.SolicitacaoAtendimento;

class SolicitacaoDominioTest {

    @Test
    void obrigatoriosFaltandoSaoRecusados() {
        assertThrows(RegraDeNegocioException.class, () -> SolicitacaoAtendimento.nova(" ", "11 99999-0000", "d", null, null));
        assertThrows(RegraDeNegocioException.class, () -> SolicitacaoAtendimento.nova("n", null, "d", null, null));
        assertThrows(RegraDeNegocioException.class, () -> SolicitacaoAtendimento.nova("n", "11 99999-0000", "", null, null));
    }

    @Test
    void descricaoAceitaAte500ECaracteresERecusaAcima() {
        assertDoesNotThrow(() -> SolicitacaoAtendimento.nova("n", "11 99999-0000", "a".repeat(500), null, null));
        assertThrows(RegraDeNegocioException.class,
                () -> SolicitacaoAtendimento.nova("n", "11 99999-0000", "a".repeat(501), null, null));
    }

    @Test
    void emailEEnderecoVaziosViramNulos() {
        SolicitacaoAtendimento s = SolicitacaoAtendimento.nova("n", "11 99999-0000", "d", " ", new Endereco(null, " ", null, ""));
        assertNull(s.email());
        assertNull(s.endereco());
    }

    @Test
    void toStringNaoExpoeDadosPessoais() {
        SolicitacaoAtendimento s = SolicitacaoAtendimento.nova("Fulano Segredo", "11 99999-0000", "problema reservado", null, null);
        assertFalse(s.toString().contains("Segredo") || s.toString().contains("99999") || s.toString().contains("reservado"));
    }
}
