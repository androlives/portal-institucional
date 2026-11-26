package br.com.oficina.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.oficina.domain.ServicoCatalogo;

public interface ServicoCatalogoRepository {
    List<ServicoCatalogo> listarOrdenado();

    Optional<ServicoCatalogo> buscarPorId(UUID id);


    void salvar(ServicoCatalogo servico);

    void remover(UUID id);
}
