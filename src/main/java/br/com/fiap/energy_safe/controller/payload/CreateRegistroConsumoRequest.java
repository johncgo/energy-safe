package br.com.fiap.energy_safe.controller.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
/**
 * Contrato de entrada para criacao de registros de consumo.
 * Define os campos obrigatorios recebidos no endpoint de cadastro.
 */
public record CreateRegistroConsumoRequest(@NotBlank String local,
                                           @NotNull Double consumoKwh,
                                           @NotNull LocalDateTime dataHora,
                                           Boolean alerta) {
}
