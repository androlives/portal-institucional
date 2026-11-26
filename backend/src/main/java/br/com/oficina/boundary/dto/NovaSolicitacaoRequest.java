package br.com.oficina.boundary.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NovaSolicitacaoRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Pattern(regexp = "^[0-9()+\\-.\\s]{8,20}$", message = "Telefone inválido") String telefone,
        @NotBlank @Size(max = 500) String descricaoProblema,
        @Email @Size(max = 120) String email,
        @Valid EnderecoDto endereco) {
    @Override
    public String toString() {
        return "NovaSolicitacaoRequest[***]";
    }
}
