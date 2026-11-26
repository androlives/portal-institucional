package br.com.oficina.domain;

import br.com.oficina.domain.Textos;

public record Endereco(String rua, String numero, String complemento, String cep) {
    public boolean vazio() {
        return Textos.emBranco(rua) && Textos.emBranco(numero) && Textos.emBranco(complemento) && Textos.emBranco(cep);
    }
}
