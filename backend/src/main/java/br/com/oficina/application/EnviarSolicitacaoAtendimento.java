package br.com.oficina.application;

import br.com.oficina.domain.Endereco;
import br.com.oficina.domain.SolicitacaoAtendimento;
import br.com.oficina.repository.SolicitacaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class EnviarSolicitacaoAtendimento {

    private final SolicitacaoRepository repositorio;

    public EnviarSolicitacaoAtendimento(SolicitacaoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional
    public void executar(String nome, String telefone, String descricaoProblema, String email, Endereco endereco) {
        repositorio.salvar(SolicitacaoAtendimento.nova(nome, telefone, descricaoProblema, email, endereco));
    }
}
