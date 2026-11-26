package br.com.oficina.boundary.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String senha) {
    @Override
    public String toString() {
        return "LoginRequest[senha=***]";
    }
}
