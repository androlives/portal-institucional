package br.com.oficina.application.port;

public record TokenEmitido(String token, long expiraEmSegundos) {
}
