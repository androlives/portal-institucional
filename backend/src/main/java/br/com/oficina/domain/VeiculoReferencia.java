package br.com.oficina.domain;

import br.com.oficina.domain.RegraDeNegocioException;
import br.com.oficina.domain.Textos;

public record VeiculoReferencia(String marca, String modelo, String motorVersao, Integer ano) {
    public VeiculoReferencia {
        if (Textos.emBranco(marca) || Textos.emBranco(modelo)) {
            throw new RegraDeNegocioException("Marca e modelo do veículo de referência são obrigatórios.");
        }
    }
}
