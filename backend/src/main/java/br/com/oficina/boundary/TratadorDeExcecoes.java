package br.com.oficina.boundary;

import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import br.com.oficina.domain.RecursoNaoEncontradoException;
import br.com.oficina.domain.RegraDeNegocioException;
import jakarta.inject.Singleton;

@Singleton
public class TratadorDeExcecoes {

    @ServerExceptionMapper
    public RestResponse<ErroResponse> regraViolada(RegraDeNegocioException e) {
        return RestResponse.status(RestResponse.Status.BAD_REQUEST, new ErroResponse(e.getMessage()));
    }

    @ServerExceptionMapper
    public RestResponse<ErroResponse> naoEncontrado(RecursoNaoEncontradoException e) {
        return RestResponse.status(RestResponse.Status.NOT_FOUND, new ErroResponse(e.getMessage()));
    }
}
