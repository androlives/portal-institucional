package br.com.oficina.boundary;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import br.com.oficina.application.GerenciarCatalogoServicos;
import br.com.oficina.boundary.dto.ServicoCatalogoRequest;
import br.com.oficina.boundary.dto.ServicoCatalogoResponse;
import br.com.oficina.Papeis;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/servicos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ServicoCatalogoResource {

    private final GerenciarCatalogoServicos catalogo;

    public ServicoCatalogoResource(GerenciarCatalogoServicos catalogo) {
        this.catalogo = catalogo;
    }

    @GET
    @PermitAll
    public List<ServicoCatalogoResponse> listar() {
        return catalogo.listar().stream().map(ServicoCatalogoResponse::de).toList();
    }

    @POST
    @RolesAllowed(Papeis.ADMIN)
    public Response criar(@NotNull @Valid ServicoCatalogoRequest requisicao) {
        ServicoCatalogoResponse criado = ServicoCatalogoResponse
                .de(catalogo.criar(requisicao.paraDados(), requisicao.ordemExibicao()));
        return Response.created(URI.create("/api/servicos/" + criado.id())).entity(criado).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed(Papeis.ADMIN)
    public ServicoCatalogoResponse atualizar(@PathParam("id") UUID id, @NotNull @Valid ServicoCatalogoRequest requisicao) {
        return ServicoCatalogoResponse
                .de(catalogo.atualizar(id, requisicao.paraDados(), requisicao.ordemExibicao()));
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed(Papeis.ADMIN)
    public void remover(@PathParam("id") UUID id) {
        catalogo.remover(id);
    }
}
