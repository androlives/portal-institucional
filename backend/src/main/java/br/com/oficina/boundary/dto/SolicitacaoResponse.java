package br.com.oficina.boundary.dto;

import java.util.UUID;

import br.com.oficina.domain.SolicitacaoAtendimento;

public record SolicitacaoResponse(UUID id, String nome, String telefone, String descricaoProblema, String email,
                                  EnderecoDto endereco) {

    public static SolicitacaoResponse de(SolicitacaoAtendimento s) {
        return new SolicitacaoResponse(s.id(), s.nome(), s.telefone(), s.descricaoProblema(), s.email(),
                EnderecoDto.de(s.endereco()));
    }

    @Override
    public String toString() {
        return "SolicitacaoResponse[id=" + id + "]";
    }
}
