package br.com.fiap.energy_safe.controller.payload;

import jakarta.validation.constraints.NotBlank;
/**
 * Contrato de entrada para autenticacao de usuarios.
 * Contem credenciais necessarias para validacao e emissao de JWT.
 */
public record AuthRequest(
        @NotBlank String username,
        @NotBlank String password
) {}