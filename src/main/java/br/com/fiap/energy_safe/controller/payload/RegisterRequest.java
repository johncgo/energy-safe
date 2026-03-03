package br.com.fiap.energy_safe.controller.payload;

import br.com.fiap.energy_safe.security.user.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
/**
 * Contrato de entrada para cadastro de novos usuarios.
 * Transporta credenciais iniciais e papel de autorizacao do usuario.
 */
public record RegisterRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotNull Role role
) {}
