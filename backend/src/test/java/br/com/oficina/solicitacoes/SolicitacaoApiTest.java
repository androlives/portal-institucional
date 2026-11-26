package br.com.oficina.solicitacoes;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import br.com.oficina.acesso.PerfilDeTeste;
import br.com.oficina.acesso.TokenDeTeste;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;

@QuarkusTest
@TestProfile(PerfilDeTeste.class)
class SolicitacaoApiTest {

    private String token;
    private final List<String> marcadores = new ArrayList<>();

    @BeforeEach
    void autenticar() {
        token = TokenDeTeste.admin();
    }

    @AfterEach
    void limpar() {
        for (String marcador : marcadores) {
            List<String> ids = given().auth().oauth2(token).get("/api/admin/solicitacoes")
                    .path("findAll { it.nome == '" + marcador + "' }.id");
            ids.forEach(id -> given().auth().oauth2(token).delete("/api/admin/solicitacoes/" + id));
        }
    }

    private String nome() {
        String m = "Teste-" + UUID.randomUUID();
        marcadores.add(m);
        return m;
    }

    private static String minimo(String nome) {
        return "{\"nome\":\"" + nome + "\",\"telefone\":\"(11) 99999-0000\",\"descricaoProblema\":\"Barulho no freio\"}";
    }

    private String enviarEPegarId(String nome) {
        given().contentType(ContentType.JSON).body(minimo(nome)).post("/api/solicitacoes").then().statusCode(201);
        List<String> ids = given().auth().oauth2(token).get("/api/admin/solicitacoes").path("findAll { it.nome == '" + nome + "' }.id");
        return ids.get(0);
    }

    @Test
    void envioPublicoSemToken201SemEcoDosDados() {
        String n = nome();
        String corpo = given().contentType(ContentType.JSON).body(minimo(n)).post("/api/solicitacoes")
                .then().statusCode(201).extract().asString();
        assertFalse(corpo.contains(n), "a resposta pública não deve ecoar os dados informados");
    }

    @Test
    void opcionaisPodemSerEnviados() {
        String n = nome();
        String corpo = "{\"nome\":\"" + n + "\",\"telefone\":\"11 99999-0000\",\"descricaoProblema\":\"Ruído\",\"email\":\"a@b.com\","
                + "\"endereco\":{\"rua\":\"Rua A\",\"numero\":\"10\",\"complemento\":\"ap 2\",\"cep\":\"01234-567\"}}";
        given().contentType(ContentType.JSON).body(corpo).post("/api/solicitacoes").then().statusCode(201);
        String id = given().auth().oauth2(token).get("/api/admin/solicitacoes").path("findAll { it.nome == '" + n + "' }[0].id");
        given().auth().oauth2(token).get("/api/admin/solicitacoes/" + id).then().statusCode(200)
                .body("email", equalTo("a@b.com")).body("endereco.cep", equalTo("01234-567"));
    }

    @Test
    void obrigatoriosFaltandoRetorna400() {
        given().contentType(ContentType.JSON).body("{\"telefone\":\"11 99999-0000\",\"descricaoProblema\":\"x\"}").post("/api/solicitacoes").then().statusCode(400);
        given().contentType(ContentType.JSON).body("{\"nome\":\"a\",\"descricaoProblema\":\"x\"}").post("/api/solicitacoes").then().statusCode(400);
        given().contentType(ContentType.JSON).body("{\"nome\":\"a\",\"telefone\":\"11 99999-0000\"}").post("/api/solicitacoes").then().statusCode(400);
        given().contentType(ContentType.JSON).body("{}").post("/api/solicitacoes").then().statusCode(400);
    }

    @Test
    void descricaoLimitadaA500() {
        String n = nome();
        String base = "{\"nome\":\"" + n + "\",\"telefone\":\"11 99999-0000\",\"descricaoProblema\":\"%s\"}";
        given().contentType(ContentType.JSON).body(base.formatted("a".repeat(500))).post("/api/solicitacoes").then().statusCode(201);
        given().contentType(ContentType.JSON).body(base.formatted("a".repeat(501))).post("/api/solicitacoes").then().statusCode(400);
    }

    @Test
    void formatosInvalidosRetornam400() {
        String base = "{\"nome\":\"a\",\"telefone\":\"%s\",\"descricaoProblema\":\"x\"%s}";
        given().contentType(ContentType.JSON).body(base.formatted("abc", "")).post("/api/solicitacoes").then().statusCode(400);
        given().contentType(ContentType.JSON).body(base.formatted("11 99999-0000", ",\"email\":\"nao-e-email\"")).post("/api/solicitacoes").then().statusCode(400);
        given().contentType(ContentType.JSON).body(base.formatted("11 99999-0000", ",\"endereco\":{\"cep\":\"123\"}")).post("/api/solicitacoes").then().statusCode(400);
    }

    @Test
    void consultaEExclusaoExigemAdmin() {
        String id = UUID.randomUUID().toString();
        given().get("/api/admin/solicitacoes").then().statusCode(401);
        given().get("/api/admin/solicitacoes/" + id).then().statusCode(401);
        given().delete("/api/admin/solicitacoes/" + id).then().statusCode(401);
    }

    @Test
    void adminListaLeEExcluiESegundaExclusaoRetorna404() {
        String n = nome();
        String id = enviarEPegarId(n);
        given().auth().oauth2(token).get("/api/admin/solicitacoes/" + id).then().statusCode(200)
                .body("nome", equalTo(n)).body("descricaoProblema", equalTo("Barulho no freio"));
        given().auth().oauth2(token).delete("/api/admin/solicitacoes/" + id).then().statusCode(204);
        given().auth().oauth2(token).get("/api/admin/solicitacoes").then().body("id", not(hasItem(id)));
        given().auth().oauth2(token).delete("/api/admin/solicitacoes/" + id).then().statusCode(404);
        given().auth().oauth2(token).get("/api/admin/solicitacoes/" + id).then().statusCode(404);
    }

    @Test
    void naoExisteEdicaoNemInclusaoAdministrativa() {
        String id = UUID.randomUUID().toString();
        given().auth().oauth2(token).contentType(ContentType.JSON).body(minimo("x")).put("/api/admin/solicitacoes/" + id).then().statusCode(405);
        given().auth().oauth2(token).contentType(ContentType.JSON).body(minimo("x")).post("/api/admin/solicitacoes").then().statusCode(405);
    }

    @Test
    void dadosPessoaisNaoVaoParaOsLogs() {
        String marcador = "Marcador-" + UUID.randomUUID();
        nome();
        List<String> mensagens = new ArrayList<>();
        Handler h = new Handler() {
            @Override
            public void publish(LogRecord r) {
                mensagens.add(String.valueOf(r.getMessage()) + (r.getParameters() == null ? "" : java.util.Arrays.toString(r.getParameters())));
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        Logger raiz = Logger.getLogger("");
        raiz.addHandler(h);
        try {
            given().contentType(ContentType.JSON)
                    .body("{\"nome\":\"" + marcador + "\",\"telefone\":\"11 99999-0000\",\"descricaoProblema\":\"" + marcador + "\"}")
                    .post("/api/solicitacoes").then().statusCode(201);
            given().contentType(ContentType.JSON).body("{\"nome\":\"" + marcador + "\",\"telefone\":\"x\",\"descricaoProblema\":\"" + marcador + "\"}")
                    .post("/api/solicitacoes").then().statusCode(400);
        } finally {
            raiz.removeHandler(h);
        }
        marcadores.add(marcador);
        assertFalse(mensagens.stream().anyMatch(m -> m.contains(marcador)), "nenhum log pode conter dados informados");
    }
}
