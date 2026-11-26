package br.com.oficina.repository.jpa;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.oficina.domain.Endereco;
import br.com.oficina.domain.SolicitacaoAtendimento;
import br.com.oficina.repository.SolicitacaoRepository;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SolicitacaoRepositoryJpa
        implements SolicitacaoRepository, PanacheRepositoryBase<SolicitacaoEntity, UUID> {

    private static final Comparator<SolicitacaoAtendimento> POR_NOME_E_ID = Comparator
            .comparing((SolicitacaoAtendimento s) -> s.nome().toLowerCase())
            .thenComparing(SolicitacaoAtendimento::id);

    @Override
    public void salvar(SolicitacaoAtendimento solicitacao) {
        persist(paraEntidade(solicitacao));
    }

    @Override
    public List<SolicitacaoAtendimento> listar() {
        return listAll().stream().map(SolicitacaoRepositoryJpa::paraDominio).sorted(POR_NOME_E_ID).toList();
    }

    @Override
    public Optional<SolicitacaoAtendimento> buscarPorId(UUID id) {
        return findByIdOptional(id).map(SolicitacaoRepositoryJpa::paraDominio);
    }

    @Override
    public void remover(UUID id) {
        deleteById(id);
    }

    private static SolicitacaoEntity paraEntidade(SolicitacaoAtendimento s) {
        SolicitacaoEntity e = new SolicitacaoEntity();
        e.id = s.id();
        e.nome = s.nome();
        e.telefone = s.telefone();
        e.email = s.email();
        e.descricaoProblema = s.descricaoProblema();
        if (s.endereco() != null) {
            e.rua = s.endereco().rua();
            e.numero = s.endereco().numero();
            e.complemento = s.endereco().complemento();
            e.cep = s.endereco().cep();
        }
        return e;
    }

    private static SolicitacaoAtendimento paraDominio(SolicitacaoEntity e) {
        return SolicitacaoAtendimento.reconstituir(e.id, e.nome, e.telefone, e.descricaoProblema, e.email,
                new Endereco(e.rua, e.numero, e.complemento, e.cep));
    }
}
