package br.com.fiap.energy_safe.security.user;
/**
 * Perfis de autorizacao suportados pelo sistema.
 * Cada valor e convertido para autoridade no formato ROLE_<NOME>.
 */
public enum Role {
    USER,
    ADMIN
}
