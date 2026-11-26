package br.com.oficina.application;

import java.util.List;
import java.util.UUID;

import br.com.oficina.domain.CategoriaServico;
import br.com.oficina.domain.DadosServico;
import br.com.oficina.domain.ServicoCatalogo;
import br.com.oficina.repository.ServicoCatalogoRepository;
import br.com.oficina.domain.RecursoNaoEncontradoException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Transactional
public class GerenciarCatalogoServicos {

    private final ServicoCatalogoRepository repositorio;

    public GerenciarCatalogoServicos(ServicoCatalogoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<ServicoCatalogo> listar() {
        return repositorio.listarOrdenado();
    }

    public ServicoCatalogo criar(DadosServico dados, Integer ordem) {
        ServicoCatalogo novo = ServicoCatalogo.novo(dados, ordem != null ? ordem : proximaOrdem(dados.categoria()));
        repositorio.salvar(novo);
        return novo;
    }


    public ServicoCatalogo atualizar(UUID id, DadosServico dados, Integer ordem) {
        ServicoCatalogo servico = obter(id);
        int posicao = ordem != null ? ordem
                : dados.categoria() == servico.categoria() ? servico.ordemExibicao() : proximaOrdem(dados.categoria());
        servico.atualizar(dados, posicao);
        repositorio.salvar(servico);
        return servico;
    }

    public void remover(UUID id) {
        CategoriaServico categoria = obter(id).categoria();
        repositorio.remover(id);
        int posicao = 1;
        for (ServicoCatalogo s : daCategoria(categoria)) {
            if (s.ordemExibicao() != posicao) {
                s.definirOrdem(posicao);
                repositorio.salvar(s);
            }
            posicao++;
        }
    }

    private ServicoCatalogo obter(UUID id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Serviço não encontrado."));
    }

    private List<ServicoCatalogo> daCategoria(CategoriaServico categoria) {
        return repositorio.listarOrdenado().stream().filter(s -> s.categoria() == categoria).toList();
    }

    private int proximaOrdem(CategoriaServico categoria) {
        return daCategoria(categoria).stream().mapToInt(ServicoCatalogo::ordemExibicao).max().orElse(0) + 1;
    }
}
