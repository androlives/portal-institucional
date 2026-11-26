package br.com.oficina.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.oficina.domain.SolicitacaoAtendimento;

public interface SolicitacaoRepository {
    void salvar(SolicitacaoAtendimento solicitacao);

    List<SolicitacaoAtendimento> listar();

    Optional<SolicitacaoAtendimento> buscarPorId(UUID id);

    void remover(UUID id);
}
