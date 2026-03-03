package br.com.fiap.energy_safe.repository;

import br.com.fiap.energy_safe.entity.RegistroConsumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
/**
 * Repositorio JPA do agregado de registros de consumo.
 * Encapsula operacoes de persistencia para a entidade {@link br.com.fiap.energy_safe.entity.RegistroConsumo}.
 */
@Repository
public interface RegistroConsumoRepository extends JpaRepository<RegistroConsumo, Long> {
}
