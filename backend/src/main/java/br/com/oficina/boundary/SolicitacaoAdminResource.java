package br.com.oficina.boundary;

import java.util.List;
import java.util.UUID;

import br.com.oficina.Papeis;
import br.com.oficina.application.AdministrarSolicitacoes;
import br.com.oficina.boundary.dto.SolicitacaoResponse;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/admin/solicitacoes")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed(Papeis.ADMIN)
public class SolicitacaoAdminResource {

    private final AdministrarSolicitacoes solicitacoes;

    public SolicitacaoAdminResource(AdministrarSolicitacoes solicitacoes) {
        this.solicitacoes = solicitacoes;
    }

    @GET
    public List<SolicitacaoResponse> listar() {
        return solicitacoes.listar().stream().map(SolicitacaoResponse::de).toList();
    }

    @GET
    @Path("/{id}")
    public SolicitacaoResponse obter(@PathParam("id") UUID id) {
        return SolicitacaoResponse.de(solicitacoes.obter(id));
    }

    @DELETE
    @Path("/{id}")
    public void excluir(@PathParam("id") UUID id) {
        solicitacoes.excluir(id);
    }
}
