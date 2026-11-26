package br.com.oficina.domain;

import java.util.UUID;

public class SolicitacaoAtendimento {
    public static final int MAX_DESCRICAO = 500;

    private final UUID id;
    private final String nome;
    private final String telefone;
    private final String descricaoProblema;
    private final String email;
    private final Endereco endereco;

    private SolicitacaoAtendimento(UUID id, String nome, String telefone, String descricaoProblema, String email,
                                   Endereco endereco) {
        if (Textos.emBranco(nome) || Textos.emBranco(telefone) || Textos.emBranco(descricaoProblema)) {
            throw new RegraDeNegocioException("Nome, telefone e descrição do problema são obrigatórios.");
        }
        if (descricaoProblema.length() > MAX_DESCRICAO) {
            throw new RegraDeNegocioException("A descrição do problema aceita no máximo " + MAX_DESCRICAO + " caracteres.");
        }
        this.id = id;
        this.nome = nome.trim();
        this.telefone = telefone.trim();
        this.descricaoProblema = descricaoProblema.trim();
        this.email = Textos.aparadoOuNulo(email);
        this.endereco = endereco == null || endereco.vazio() ? null : endereco;
    }

    public static SolicitacaoAtendimento nova(String nome, String telefone, String descricaoProblema, String email,
                                              Endereco endereco) {
        return new SolicitacaoAtendimento(UUID.randomUUID(), nome, telefone, descricaoProblema, email, endereco);
    }

    public static SolicitacaoAtendimento reconstituir(UUID id, String nome, String telefone, String descricaoProblema,
                                                      String email, Endereco endereco) {
        return new SolicitacaoAtendimento(id, nome, telefone, descricaoProblema, email, endereco);
    }

    public UUID id() {
        return id;
    }

    public String nome() {
        return nome;
    }

    public String telefone() {
        return telefone;
    }

    public String descricaoProblema() {
        return descricaoProblema;
    }

    public String email() {
        return email;
    }

    public Endereco endereco() {
        return endereco;
    }

    @Override
    public String toString() {
        return "SolicitacaoAtendimento[id=" + id + "]";
    }
}
