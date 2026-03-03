package br.com.fiap.energy_safe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicacao Spring Boot Energy Safe.
 * Inicializa o contexto e registra os componentes de infraestrutura e dominio.
 */
@SpringBootApplication
public class EnergySafeApplication {

	public static void main(String[] args) {
		SpringApplication.run(EnergySafeApplication.class, args);
	}

}
