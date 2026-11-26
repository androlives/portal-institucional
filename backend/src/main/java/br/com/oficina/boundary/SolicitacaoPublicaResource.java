package br.com.oficina.boundary;

import br.com.oficina.application.EnviarSolicitacaoAtendimento;
import br.com.oficina.boundary.dto.EnderecoDto;
import br.com.oficina.boundary.dto.NovaSolicitacaoRequest;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/solicitacoes")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SolicitacaoPublicaResource {

    private final EnviarSolicitacaoAtendimento enviar;

    public SolicitacaoPublicaResource(EnviarSolicitacaoAtendimento enviar) {
        this.enviar = enviar;
    }

    @POST
    @PermitAll
    public Response enviar(@NotNull @Valid NovaSolicitacaoRequest requisicao) {
        EnderecoDto endereco = requisicao.endereco();
        enviar.executar(requisicao.nome(), requisicao.telefone(), requisicao.descricaoProblema(), requisicao.email(),
                endereco == null ? null : endereco.paraDominio());
        return Response.status(Response.Status.CREATED).build();
    }
}
