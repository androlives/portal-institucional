package br.com.oficina.acesso;

import static io.restassured.RestAssured.given;

import org.eclipse.microprofile.config.ConfigProvider;
import io.restassured.http.ContentType;

public final class TokenDeTeste {
    private TokenDeTeste() {
    }

    public static String admin() {
        String senha = ConfigProvider.getConfig().getValue("oficina.admin.senha", String.class);
        return given().contentType(ContentType.JSON).body("{\"senha\":\"" + senha + "\"}")
                .post("/api/auth/login").then().statusCode(200).extract().path("token");
    }
}
