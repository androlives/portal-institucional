package br.com.oficina.infrastructure;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import br.com.oficina.application.port.VerificadorCredencialAdmin;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CredencialAdminLocal implements VerificadorCredencialAdmin {

    @ConfigProperty(name = "oficina.admin.senha")
    String senhaConfigurada;

    @Override
    public boolean confere(String senhaInformada) {
        return MessageDigest.isEqual(sha256(senhaInformada), sha256(senhaConfigurada));
    }

    private static byte[] sha256(String valor) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
