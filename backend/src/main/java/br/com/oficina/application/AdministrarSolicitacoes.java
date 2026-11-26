package br.com.oficina.application;

import java.util.List;
import java.util.UUID;

import br.com.oficina.domain.RecursoNaoEncontradoException;
import br.com.oficina.domain.SolicitacaoAtendimento;
import br.com.oficina.repository.SolicitacaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class AdministrarSolicitacoes {

    private final SolicitacaoRepository repositorio;

    public AdministrarSolicitacoes(SolicitacaoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<SolicitacaoAtendimento> listar() {
        return repositorio.listar();
    }

    public SolicitacaoAtendimento obter(UUID id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada."));
    }

    public void excluir(UUID id) {
        repositorio.remover(obter(id).id());
    }
}
