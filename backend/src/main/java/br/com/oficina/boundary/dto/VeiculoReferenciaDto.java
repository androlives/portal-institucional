package br.com.oficina.boundary.dto;

import br.com.oficina.domain.VeiculoReferencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record VeiculoReferenciaDto(@NotBlank @Size(max = 80) String marca, @NotBlank @Size(max = 80) String modelo,
                                   @Size(max = 80) String motorVersao, @Positive Integer ano) {

    public static VeiculoReferenciaDto de(VeiculoReferencia v) {
        return new VeiculoReferenciaDto(v.marca(), v.modelo(), v.motorVersao(), v.ano());
    }

    public VeiculoReferencia paraDominio() {
        return new VeiculoReferencia(marca, modelo, motorVersao, ano);
    }
}
