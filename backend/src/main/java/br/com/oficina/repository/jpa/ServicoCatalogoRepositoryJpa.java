package br.com.oficina.repository.jpa;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.oficina.domain.ComponentePreco;
import br.com.oficina.domain.DadosServico;
import br.com.oficina.domain.ServicoCatalogo;
import br.com.oficina.domain.VeiculoReferencia;
import br.com.oficina.repository.ServicoCatalogoRepository;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ServicoCatalogoRepositoryJpa
        implements ServicoCatalogoRepository, PanacheRepositoryBase<ServicoCatalogoEntity, UUID> {

 private static final Comparator<ServicoCatalogo> ORDEM_EXIBICAO = Comparator
            .comparing(ServicoCatalogo::categoria)
            .thenComparingInt(ServicoCatalogo::ordemExibicao)
            .thenComparing(s -> s.dados().nome());

    @Override
    public List<ServicoCatalogo> listarOrdenado() {
        return listAll().stream().map(ServicoCatalogoRepositoryJpa::paraDominio).sorted(ORDEM_EXIBICAO).toList();
    }

    @Override
    public Optional<ServicoCatalogo> buscarPorId(UUID id) {
        return findByIdOptional(id).map(ServicoCatalogoRepositoryJpa::paraDominio);
    }

    @Override
    public void salvar(ServicoCatalogo servico) {
        ServicoCatalogoEntity existente = findById(servico.id());
        ServicoCatalogoEntity entidade = existente != null ? existente : new ServicoCatalogoEntity();
        copiarParaEntidade(servico, entidade);
        if (existente == null) {
            persist(entidade);
        }
    }

    @Override
    public void remover(UUID id) {
        deleteById(id);
    }

    private static ServicoCatalogo paraDominio(ServicoCatalogoEntity e) {
        DadosServico dados = new DadosServico(e.nome, e.categoria,
                new VeiculoReferencia(e.marca, e.modelo, e.motorVersao, e.ano), e.descricao, e.observacaoEscopo,
                e.imagemUrl, e.dataReferenciaPreco,
                e.componentes.stream()
                        .map(c -> new ComponentePreco(c.descricao, c.natureza, c.quantidade, c.unidade, c.valorUnitario))
                        .toList());
        return ServicoCatalogo.reconstituir(e.id, e.ordemExibicao, dados);
    }

    private static void copiarParaEntidade(ServicoCatalogo s, ServicoCatalogoEntity e) {
        DadosServico d = s.dados();
        e.id = s.id();
        e.nome = d.nome();
        e.categoria = d.categoria();
        e.ordemExibicao = s.ordemExibicao();
        e.marca = d.veiculoReferencia().marca();
        e.modelo = d.veiculoReferencia().modelo();
        e.motorVersao = d.veiculoReferencia().motorVersao();
        e.ano = d.veiculoReferencia().ano();
        e.descricao = d.descricao();
        e.observacaoEscopo = d.observacaoEscopo();
        e.imagemUrl = d.imagemUrl();
        e.dataReferenciaPreco = d.dataReferenciaPreco();
        e.componentes.clear();
        for (ComponentePreco c : d.componentesPreco()) {
            ComponentePrecoEmbeddable x = new ComponentePrecoEmbeddable();
            x.descricao = c.descricao();
            x.natureza = c.natureza();
            x.quantidade = c.quantidade();
            x.unidade = c.unidade();
            x.valorUnitario = c.valorUnitario();
            e.componentes.add(x);
        }
    }
}
