package com.example.pi3sem.backend.exception;

import java.time.LocalDateTime;

/**
 * Representa o conteúdo padronizado de uma resposta HTTP de erro.
 *
 * @param status código HTTP do erro
 * @param mensagem descrição apresentada ao cliente
 * @param timestamp momento em que o erro foi registrado
 */
public record ErroResposta(int status, String mensagem, LocalDateTime timestamp) {

    public ErroResposta(int status, String mensagem) {
        this(status, mensagem, LocalDateTime.now());
    }
}
