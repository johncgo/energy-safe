package br.com.fiap.energy_safe.controller.payload;
/**
 * Contrato de saida do processo de autenticacao.
 * Retorna o token JWT que sera utilizado nas requisicoes autenticadas.
 */
public record AuthResponse(
        String token
) {}
