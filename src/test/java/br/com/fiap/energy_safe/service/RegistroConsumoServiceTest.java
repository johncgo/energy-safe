package br.com.fiap.energy_safe.service;

import br.com.fiap.energy_safe.controller.payload.CreateRegistroConsumoRequest;
import br.com.fiap.energy_safe.dto.RegistroConsumoDTO;
import br.com.fiap.energy_safe.entity.RegistroConsumo;
import br.com.fiap.energy_safe.exception.ResourceNotFoundException;
import br.com.fiap.energy_safe.repository.RegistroConsumoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios do servico de registros de consumo.
 * Garante regras de negocio, mapeamentos e interacao correta com o repositorio.
 */
class RegistroConsumoServiceTest {

    @Mock
    private RegistroConsumoRepository repository;

    @InjectMocks
    private RegistroConsumoService service;

    @Test
    void shouldListAllRegistros() {
        var now = LocalDateTime.now();
        var entity = RegistroConsumo.builder()
                .id(1L)
                .local("Sala")
                .consumoKwh(10.5)
                .dataHora(now)
                .alerta(true)
                .build();
        when(repository.findAll()).thenReturn(List.of(entity));

        List<RegistroConsumoDTO> result = service.listar();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).local()).isEqualTo("Sala");
        assertThat(result.get(0).consumoKwh()).isEqualTo(10.5);
        assertThat(result.get(0).dataHora()).isEqualTo(now);
        assertThat(result.get(0).alerta()).isTrue();
    }

    @Test
    void shouldReturnEmptyListWhenNoRegistros() {
        when(repository.findAll()).thenReturn(List.of());

        List<RegistroConsumoDTO> result = service.listar();

        assertThat(result).isEmpty();
    }

    @Test
    void shouldFindRegistroById() {
        var now = LocalDateTime.now();
        var entity = RegistroConsumo.builder()
                .id(1L)
                .local("Lab")
                .consumoKwh(20.0)
                .dataHora(now)
                .alerta(false)
                .build();
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        RegistroConsumoDTO result = service.buscarPorId(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.local()).isEqualTo("Lab");
    }

    @Test
    void shouldThrowWhenRegistroNotFoundById() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void shouldCreateRegistro() {
        var now = LocalDateTime.now();
        var request = new CreateRegistroConsumoRequest("Sala 1", 45.0, now, true);
        var saved = RegistroConsumo.builder()
                .id(1L)
                .local("Sala 1")
                .consumoKwh(45.0)
                .dataHora(now)
                .alerta(true)
                .build();
        when(repository.save(any(RegistroConsumo.class))).thenReturn(saved);

        RegistroConsumoDTO result = service.cadastrar(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.local()).isEqualTo("Sala 1");
        verify(repository, times(1)).save(any(RegistroConsumo.class));
    }

    @Test
    void shouldUpdateRegistro() {
        var now = LocalDateTime.now();
        var existing = RegistroConsumo.builder()
                .id(1L)
                .local("Old")
                .consumoKwh(10.0)
                .dataHora(now.minusHours(1))
                .alerta(false)
                .build();
        var dto = new RegistroConsumoDTO(1L, "New", 12.0, now, true);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        RegistroConsumoDTO result = service.atualizar(1L, dto);

        assertThat(result.local()).isEqualTo("New");
        assertThat(result.alerta()).isTrue();
    }

    @Test
    void shouldThrowWhenUpdateMissingRegistro() {
        var dto = new RegistroConsumoDTO(1L, "New", 12.0, LocalDateTime.now(), true);
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.atualizar(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void shouldDeleteRegistroWhenExists() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deletar(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeleteMissingRegistro() {
        when(repository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.deletar(1L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).deleteById(1L);
    }
}
