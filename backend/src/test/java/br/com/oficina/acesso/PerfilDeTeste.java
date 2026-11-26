package br.com.oficina.acesso;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

import io.quarkus.test.junit.QuarkusTestProfile;

public class PerfilDeTeste implements QuarkusTestProfile {

    private static final String SENHA = "senha-" + UUID.randomUUID();
    private static final String CHAVE = gerarChave();
    private static final String ARQUIVO_JWK = gerarArquivoJwk();

    private static String gerarArquivoJwk() {
        try {
            Path arquivo = Files.createTempFile("oficina-jwk-", ".json");
            Files.writeString(arquivo, "{\"kty\":\"oct\",\"alg\":\"HS256\",\"k\":\"" + CHAVE + "\"}");
            arquivo.toFile().deleteOnExit();
            return arquivo.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String gerarChave() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    @Override
    public Map<String, String> getConfigOverrides() {
        return Map.of("oficina.admin.senha", SENHA, "oficina.jwt.chave", CHAVE, "smallrye.jwt.verify.key.location", ARQUIVO_JWK);
    }
}
