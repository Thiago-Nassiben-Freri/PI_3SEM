package com.example.pi3sem.backend.dto;

/**
 * Dados enviados para autenticação do usuário.
 *
 * @param login identificador usado no acesso
 * @param senha senha informada pelo usuário
 */
// Corpo de POST /auth/login
public record LoginDTO(String login, String senha) {
}
