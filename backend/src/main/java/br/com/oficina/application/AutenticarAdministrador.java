package br.com.oficina.application;

import java.util.Optional;

import br.com.oficina.application.port.EmissorToken;
import br.com.oficina.application.port.TokenEmitido;
import br.com.oficina.application.port.VerificadorCredencialAdmin;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AutenticarAdministrador {

    private final VerificadorCredencialAdmin verificador;
    private final EmissorToken emissor;

    @Inject
    public AutenticarAdministrador(VerificadorCredencialAdmin verificador, EmissorToken emissor) {
        this.verificador = verificador;
        this.emissor = emissor;
    }

    public Optional<TokenEmitido> autenticar(String senha) {
        if (senha == null || !verificador.confere(senha)) {
            return Optional.empty();
        }
        return Optional.of(emissor.emitir());
    }
}
