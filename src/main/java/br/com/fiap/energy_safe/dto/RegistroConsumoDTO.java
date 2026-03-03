package br.com.fiap.energy_safe.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
/**
 * DTO de transferencia para o dominio de consumo de energia.
 * Representa o modelo exposto pela API para leitura e atualizacao dos registros.
 */
public record RegistroConsumoDTO(
        Long id,
        @NotBlank String local,
        @NotNull Double consumoKwh,
        @NotNull LocalDateTime dataHora,
        Boolean alerta
) {}
