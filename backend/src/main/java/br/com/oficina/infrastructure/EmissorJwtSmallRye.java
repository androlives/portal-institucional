package br.com.oficina.infrastructure;

import java.time.Duration;
import java.util.Base64;
import java.util.Set;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import br.com.oficina.application.port.EmissorToken;
import br.com.oficina.application.port.TokenEmitido;
import br.com.oficina.Papeis;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EmissorJwtSmallRye implements EmissorToken {

    private static final int TAMANHO_MINIMO_CHAVE_BYTES = 32;

    @ConfigProperty(name = "oficina.jwt.chave")
    String chaveBase64Url;

    @ConfigProperty(name = "oficina.jwt.issuer")
    String issuer;

    @ConfigProperty(name = "oficina.jwt.validade-minutos")
    long validadeMinutos;

    @Override
    public TokenEmitido emitir() {
        Duration validade = Duration.ofMinutes(validadeMinutos);
        String token = Jwt.issuer(issuer)
                .subject("admin")
                .groups(Set.of(Papeis.ADMIN))
                .expiresIn(validade)
                .sign(chave());
        return new TokenEmitido(token, validade.toSeconds());
    }

    private SecretKey chave() {
        byte[] bytes = Base64.getUrlDecoder().decode(chaveBase64Url);
        if (bytes.length < TAMANHO_MINIMO_CHAVE_BYTES) {
            throw new IllegalStateException("OFICINA_JWT_CHAVE deve ter ao menos 32 bytes (base64url).");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
