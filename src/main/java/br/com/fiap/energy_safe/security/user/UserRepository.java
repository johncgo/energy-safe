package br.com.fiap.energy_safe.security.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
/**
 * Repositorio JPA para operacoes de persistencia de usuarios.
 * Disponibiliza consulta por username para o fluxo de autenticacao.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
}
