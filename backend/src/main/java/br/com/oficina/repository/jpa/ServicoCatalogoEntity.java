package br.com.oficina.repository.jpa;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.com.oficina.domain.CategoriaServico;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "servico_catalogo")
public class ServicoCatalogoEntity {
    @Id
    public UUID id;
    @Column(nullable = false, length = 160)
    public String nome;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public CategoriaServico categoria;
    @Column(name = "ordem_exibicao", nullable = false)
    public int ordemExibicao;
    @Column(nullable = false, length = 80)
    public String marca;
    @Column(nullable = false, length = 80)
    public String modelo;
    @Column(name = "motor_versao", length = 80)
    public String motorVersao;
    public Integer ano;
    @Column(nullable = false, length = 500)
    public String descricao;
    @Column(name = "observacao_escopo", length = 500)
    public String observacaoEscopo;
    @Column(name = "imagem_url", nullable = false, length = 200)
    public String imagemUrl;
    @Column(name = "data_referencia_preco")
    public LocalDate dataReferenciaPreco;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "componente_preco", joinColumns = @JoinColumn(name = "servico_id"))
    @OrderColumn(name = "posicao")
    public List<ComponentePrecoEmbeddable> componentes = new ArrayList<>();
}
