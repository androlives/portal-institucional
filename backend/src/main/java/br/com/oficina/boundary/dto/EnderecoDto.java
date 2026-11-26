package br.com.oficina.boundary.dto;

import br.com.oficina.domain.Endereco;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoDto(@Size(max = 160) String rua, @Size(max = 20) String numero,
                          @Size(max = 80) String complemento,
                          @Pattern(regexp = "^[0-9]{5}-?[0-9]{3}$", message = "CEP inválido") String cep) {

    public static EnderecoDto de(Endereco e) {
        return e == null ? null : new EnderecoDto(e.rua(), e.numero(), e.complemento(), e.cep());
    }

    public Endereco paraDominio() {
        return new Endereco(rua, numero, complemento, cep);
    }

    @Override
    public String toString() {
        return "EnderecoDto[***]";
    }
}
