package br.com.oficina.acesso;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/test/somente-admin")
public class RotaProtegidaDeTeste {

    @GET
    @RolesAllowed("ADMIN")
    public Response acessar() {
        return Response.noContent().build();
    }
}
