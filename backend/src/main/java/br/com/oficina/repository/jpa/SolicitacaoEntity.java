package br.com.oficina.repository.jpa;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "solicitacao_atendimento")
public class SolicitacaoEntity {
    @Id
    public UUID id;
    @Column(nullable = false, length = 120)
    public String nome;
    @Column(nullable = false, length = 30)
    public String telefone;
    @Column(length = 120)
    public String email;
    @Column(length = 160)
    public String rua;
    @Column(length = 20)
    public String numero;
    @Column(length = 80)
    public String complemento;
    @Column(length = 9)
    public String cep;
    @Column(name = "descricao_problema", nullable = false, length = 500)
    public String descricaoProblema;
}
