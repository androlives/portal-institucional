package br.com.oficina.acesso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import br.com.oficina.application.AutenticarAdministrador;
import br.com.oficina.application.port.TokenEmitido;

class AutenticarAdministradorTest {

    private final AutenticarAdministrador caso = new AutenticarAdministrador(
            senha -> "ok".equals(senha), () -> new TokenEmitido("tkn", 1800));

    @Test
    void senhaCorretaEmiteToken() {
        assertEquals("tkn", caso.autenticar("ok").orElseThrow().token());
    }

    @Test
    void senhaIncorretaOuNulaNaoEmite() {
        assertTrue(caso.autenticar("x").isEmpty());
        assertTrue(caso.autenticar(null).isEmpty());
    }
}
