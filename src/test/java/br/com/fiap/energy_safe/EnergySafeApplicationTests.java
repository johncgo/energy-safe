package br.com.fiap.energy_safe;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de contexto e smoke tests da aplicacao principal.
 * Verifica inicializacao de beans criticos e comportamento basico de endpoints publicos/protegidos.
 */
class EnergySafeApplicationTests {

	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void shouldLoadCriticalBeans() {
		assertThat(applicationContext.getBean("securityConfig")).isNotNull();
		assertThat(applicationContext.getBean("jwtService")).isNotNull();
		assertThat(applicationContext.getBean("authController")).isNotNull();
		assertThat(applicationContext.getBean("registroConsumoController")).isNotNull();
	}

	@Test
	void shouldExposePublicWhoiamEndpoint() throws Exception {
		mockMvc.perform(get("/whoiam"))
				.andExpect(status().isOk())
				.andExpect(content().string("whoiam"));
	}

	@Test
	void shouldExposeOpenApiDocument() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.openapi").isNotEmpty());
	}

	@Test
	void shouldProtectConsumoEndpointWithoutToken() throws Exception {
		mockMvc.perform(get("/consumo"))
				.andExpect(status().isUnauthorized());
	}

}
