package br.com.oficina.boundary.dto;

public record TokenResponse(String token, long expiraEmSegundos) {
}
