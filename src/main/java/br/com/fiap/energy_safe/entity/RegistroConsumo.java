package br.com.fiap.energy_safe.entity;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade JPA que representa um registro de consumo de energia persistido em banco.
 * Mapeia a estrutura da tabela "registro_consumo".
 */
public class RegistroConsumo {

    @Id
    @GeneratedValue(generator = "seq_registro_consumo", strategy = GenerationType.SEQUENCE)
    @SequenceGenerator(
            name = "seq_registro_consumo",
            sequenceName = "seq_registro_consumo",
            allocationSize = 1
    )
    private Long id;

    private String local;

    @Column(name = "consumo_kwh")
    private Double consumoKwh;

    @Column(name = "data_hora")
    private LocalDateTime dataHora;

    private Boolean alerta;
}

