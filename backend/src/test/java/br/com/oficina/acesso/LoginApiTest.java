package br.com.oficina.acesso;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;

import java.time.Duration;
import java.util.Base64;
import java.util.Set;
import javax.crypto.spec.SecretKeySpec;

import org.eclipse.microprofile.config.ConfigProvider;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import io.smallrye.jwt.build.Jwt;

@QuarkusTest
@TestProfile(PerfilDeTeste.class)
class LoginApiTest {

    private static String config(String nome) {
        return ConfigProvider.getConfig().getValue(nome, String.class);
    }

    private static String login(String senha) {
        return given().contentType(ContentType.JSON).body("{\"senha\":\"" + senha + "\"}")
                .when().post("/api/auth/login")
                .then().statusCode(200).extract().path("token");
    }

    @Test
    void senhaValidaRetornaTokenAdminComExpiracao() throws Exception {
        given().contentType(ContentType.JSON).body("{\"senha\":\"" + config("oficina.admin.senha") + "\"}")
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .body("token", not(emptyString()))
                .body("expiraEmSegundos", equalTo(1800));

        String token = login(config("oficina.admin.senha"));
        JsonNode payload = new ObjectMapper().readTree(Base64.getUrlDecoder().decode(token.split("\\.")[1]));
        org.junit.jupiter.api.Assertions.assertEquals("ADMIN", payload.get("groups").get(0).asText());
        org.junit.jupiter.api.Assertions.assertTrue(payload.get("exp").asLong() > payload.get("iat").asLong());
    }

    @Test
    void senhaInvalidaRetorna401() {
        given().contentType(ContentType.JSON).body("{\"senha\":\"errada\"}")
                .when().post("/api/auth/login").then().statusCode(401);
    }

    @Test
    void corpoSemSenhaRetorna400() {
        given().contentType(ContentType.JSON).body("{}")
                .when().post("/api/auth/login").then().statusCode(400);
    }

    @Test
    void rotaAdminSemTokenRetorna401() {
        given().when().get("/test/somente-admin").then().statusCode(401);
    }

    @Test
    void rotaAdminComTokenEmitidoRetorna204() {
        given().auth().oauth2(login(config("oficina.admin.senha")))
                .when().get("/test/somente-admin").then().statusCode(204);
    }

    @Test
    void rotaAdminComGrupoDiferenteRetorna403() {
        byte[] chave = Base64.getUrlDecoder().decode(config("oficina.jwt.chave"));
        String tokenOutroGrupo = Jwt.issuer(config("oficina.jwt.issuer")).subject("outro")
                .groups(Set.of("OUTRO")).expiresIn(Duration.ofMinutes(5))
                .sign(new SecretKeySpec(chave, "HmacSHA256"));
        given().auth().oauth2(tokenOutroGrupo)
                .when().get("/test/somente-admin").then().statusCode(403);
    }

    @Test
    void tokenExpiradoRetorna401() {
        byte[] chave = Base64.getUrlDecoder().decode(config("oficina.jwt.chave"));
        String expirado = Jwt.issuer(config("oficina.jwt.issuer")).subject("admin")
                .groups(Set.of("ADMIN")).expiresIn(Duration.ofSeconds(-60))
                .sign(new SecretKeySpec(chave, "HmacSHA256"));
        given().auth().oauth2(expirado)
                .when().get("/test/somente-admin").then().statusCode(401);
    }
}
