package br.com.oficina.boundary;

import br.com.oficina.application.AutenticarAdministrador;
import br.com.oficina.boundary.dto.LoginRequest;
import br.com.oficina.boundary.dto.TokenResponse;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AutenticacaoResource {

    private final AutenticarAdministrador autenticarAdministrador;

    public AutenticacaoResource(AutenticarAdministrador autenticarAdministrador) {
        this.autenticarAdministrador = autenticarAdministrador;
    }

    @POST
    @Path("/login")
    @PermitAll
    public Response login(@NotNull @Valid LoginRequest requisicao) {
        return autenticarAdministrador.autenticar(requisicao.senha())
                .map(t -> Response.ok(new TokenResponse(t.token(), t.expiraEmSegundos())).build())
                .orElseGet(() -> Response.status(Response.Status.UNAUTHORIZED)
                        .entity(new ErroResponse("Senha inválida.")).build());
    }
}
