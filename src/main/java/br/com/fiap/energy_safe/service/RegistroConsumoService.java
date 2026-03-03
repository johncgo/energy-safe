package br.com.fiap.energy_safe.service;

import br.com.fiap.energy_safe.controller.payload.CreateRegistroConsumoRequest;
import br.com.fiap.energy_safe.dto.RegistroConsumoDTO;
import br.com.fiap.energy_safe.entity.RegistroConsumo;
import br.com.fiap.energy_safe.exception.ResourceNotFoundException;
import br.com.fiap.energy_safe.repository.RegistroConsumoRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servico de negocio do dominio de registros de consumo.
 * Aplica regras de consulta, criacao, atualizacao e remocao com mapeamento Entity/DTO.
 */
@Service
@RequiredArgsConstructor
public class RegistroConsumoService {

    private final RegistroConsumoRepository repository;

    public List<RegistroConsumoDTO> listar() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public RegistroConsumoDTO buscarPorId(Long id) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro não encontrado com ID: " + id));
        return toDTO(entity);
    }

    @Transactional
    public RegistroConsumoDTO cadastrar(CreateRegistroConsumoRequest dto) {
        RegistroConsumo entity = toEntity(dto);
        entity.setId(null);
        entity = repository.save(entity);
        return toDTO(entity);
    }

    @Transactional
    public RegistroConsumoDTO atualizar(Long id, RegistroConsumoDTO dto) {
        RegistroConsumo entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro não encontrado com ID: " + id));

        entity.setLocal(dto.local());
        entity.setConsumoKwh(dto.consumoKwh());
        entity.setDataHora(dto.dataHora());
        entity.setAlerta(dto.alerta());

        entity = repository.save(entity);
        return toDTO(entity);
    }

    @Transactional
    public void deletar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Registro não encontrado com ID: " + id);
        }
        repository.deleteById(id);
    }



    private RegistroConsumoDTO toDTO(RegistroConsumo entity) {
        return new RegistroConsumoDTO(
                entity.getId(),
                entity.getLocal(),
                entity.getConsumoKwh(),
                entity.getDataHora(),
                entity.getAlerta()
        );
    }

    private RegistroConsumo toEntity(RegistroConsumoDTO dto) {
        return RegistroConsumo.builder()
                .id(dto.id())
                .local(dto.local())
                .consumoKwh(dto.consumoKwh())
                .dataHora(dto.dataHora())
                .alerta(dto.alerta())
                .build();
    }

    private RegistroConsumo toEntity(CreateRegistroConsumoRequest dto) {
        return RegistroConsumo.builder()
                .local(dto.local())
                .consumoKwh(dto.consumoKwh())
                .dataHora(dto.dataHora())
                .alerta(dto.alerta())
                .build();
    }
}
