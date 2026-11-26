package br.com.oficina.catalogo.servicos;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import br.com.oficina.acesso.PerfilDeTeste;
import br.com.oficina.acesso.TokenDeTeste;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

@QuarkusTest
@TestProfile(PerfilDeTeste.class)
class ServicoCatalogoApiTest {

    private String token;
    private final List<String> criados = new ArrayList<>();

    @BeforeEach
    void autenticar() {
        token = TokenDeTeste.admin();
    }

    @AfterEach
    void limpar() {
        criados.forEach(id -> given().auth().oauth2(token).delete("/api/servicos/" + id));
    }

    private static String corpo(String nome, String categoria, String ordem) {
        return """
                {"nome":"%s","categoria":"%s"%s,
                 "veiculoReferencia":{"marca":"Audi","modelo":"A4","motorVersao":"2.0 TFSI","ano":2018},
                 "descricao":"Troca de óleo e filtro com inspeção básica.",
                 "observacaoEscopo":"Filtros adicionais não incluídos.",
                 "imagemUrl":"/assets/servico-revisao-audi-a4.jpg",
                 "precoTotalReferencia": 1,
                 "componentesPreco":[
                   {"descricao":"Óleo e filtro","natureza":"PECA_MATERIAL","quantidade":1,"unidade":"CONJUNTO","valorUnitario":450.00},
                   {"descricao":"Consumíveis e checagem","natureza":"OUTRO","quantidade":1,"unidade":"ITEM","valorUnitario":110.00},
                   {"descricao":"Mão de obra","natureza":"MAO_DE_OBRA","quantidade":1.5,"unidade":"HORA","valorUnitario":220.00}]}
                """.formatted(nome, categoria, ordem == null ? "" : ",\"ordemExibicao\":" + ordem);
    }

    private String criar(String nome, String categoria, String ordem) {
        Response r = given().auth().oauth2(token).contentType(ContentType.JSON).body(corpo(nome, categoria, ordem)).post("/api/servicos");
        r.then().statusCode(201);
        String id = r.path("id");
        criados.add(id);
        return id;
    }

    @Test
    void consultaPublicaNaoExigeToken() {
        given().get("/api/servicos").then().statusCode(200);
    }

    @Test
    void escritaSemTokenRetorna401EComGrupoErradoNaoPassa() {
        given().contentType(ContentType.JSON).body(corpo("X", "PREMIUM", null)).post("/api/servicos").then().statusCode(401);
        given().contentType(ContentType.JSON).delete("/api/servicos/" + UUID.randomUUID()).then().statusCode(401);
    }

    @Test
    void criaComTotalDerivadoEIgnoraTotalEnviado() {
        given().auth().oauth2(token).contentType(ContentType.JSON).body(corpo("Revisão T1", "PREMIUM", null))
                .post("/api/servicos").then().statusCode(201)
                .body("precoTotalReferencia", equalTo(890.00f))
                .body("moeda", equalTo("BRL"))
                .body("componentesPreco[2].subtotal", equalTo(330.00f))
                .body("veiculoReferencia.motorVersao", equalTo("2.0 TFSI"))
                .extract().path("id");
        // limpeza dos criados fora do helper
        List<String> ids = given().get("/api/servicos").path("findAll { it.nome == 'Revisão T1' }.id");
        criados.addAll(ids);
    }

    @Test
    void listaAgrupadaPremiumAntesDeClassicosEOrdenadaPorPosicao() {
        criar("T-classico-1", "CLASSICOS", null);
        criar("T-premium-2", "PREMIUM", "9001");
        criar("T-premium-1", "PREMIUM", "9000");
        List<String> nomes = given().get("/api/servicos").path("nome");
        int p1 = nomes.indexOf("T-premium-1"), p2 = nomes.indexOf("T-premium-2"), c1 = nomes.indexOf("T-classico-1");
        assertTrue(p1 >= 0 && p1 < p2, "premium ordenado por ordemExibicao");
        assertTrue(p2 < c1, "premium antes de clássicos");
    }

    @Test
    void semOrdemEntraAoFinalDoGrupo() {
        criar("T-fim-a", "CLASSICOS", "9100");
        String b = criar("T-fim-b", "CLASSICOS", null);
        given().get("/api/servicos").then().body("find { it.id == '" + b + "' }.ordemExibicao", equalTo(9101));
    }

    @Test
    void atualizaERetornaNovoTotal() {
        String id = criar("T-upd", "PREMIUM", null);
        String atualizado = corpo("T-upd-novo", "PREMIUM", null).replace("\"valorUnitario\":450.00", "\"valorUnitario\":500.00");
        given().auth().oauth2(token).contentType(ContentType.JSON).body(atualizado).put("/api/servicos/" + id)
                .then().statusCode(200).body("nome", equalTo("T-upd-novo")).body("precoTotalReferencia", equalTo(940.00f));
    }

    @Test
    void removeERecompactaPosicoesDaCategoria() {
        String a = criar("T-rm-a", "CLASSICOS", "1");
        criar("T-rm-b", "CLASSICOS", "2");
        given().auth().oauth2(token).delete("/api/servicos/" + a).then().statusCode(204);
        criados.remove(a);
        given().get("/api/servicos").then().body("id", org.hamcrest.Matchers.not(hasItem(a)));
        List<Integer> ordens = given().get("/api/servicos").path("findAll { it.categoria == 'CLASSICOS' }.ordemExibicao");
        for (int i = 0; i < ordens.size(); i++) {
            assertEquals(i + 1, ordens.get(i), "posições da categoria devem ser 1..n sem lacunas");
        }
    }

    @Test
    void idInexistenteRetorna404() {
        String id = UUID.randomUUID().toString();
        given().auth().oauth2(token).contentType(ContentType.JSON).body(corpo("X", "PREMIUM", null)).put("/api/servicos/" + id).then().statusCode(404);
        given().auth().oauth2(token).delete("/api/servicos/" + id).then().statusCode(404);
    }

    @Test
    void dadosInvalidosRetornam400() {
        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(corpo("X", "PREMIUM", null).replace("/assets/servico-revisao-audi-a4.jpg", "http://externo/x.jpg"))
                .post("/api/servicos").then().statusCode(400);
        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(corpo("X", "PREMIUM", null).replaceAll("(?s)\"componentesPreco\":\\[.*\\]\\}", "\"componentesPreco\":[]}"))
                .post("/api/servicos").then().statusCode(400);
        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(corpo("X", "INEXISTENTE", null)).post("/api/servicos").then().statusCode(400);
    }
}
