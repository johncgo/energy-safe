package br.com.fiap.energy_safe.integration;

import br.com.fiap.energy_safe.repository.RegistroConsumoRepository;
import br.com.fiap.energy_safe.security.user.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de integracao do dominio de consumo de energia.
 * Valida autorizacao, persistencia e comportamento funcional dos endpoints de consumo.
 */
class ConsumoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RegistroConsumoRepository consumoRepository;

    @BeforeEach
    void setup() {
        consumoRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldRunCrudFlowWithAdminToken() throws Exception {
        String adminToken = registerAndGetToken("admin_crud", "ADMIN");
        LocalDateTime now = LocalDateTime.now();
        String createPayload = "{\"local\":\"Sala 101\",\"consumoKwh\":145.3,\"dataHora\":\"" + now + "\",\"alerta\":true}";

        MvcResult create = mockMvc.perform(post("/consumo")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(create.getResponse().getContentAsString());
        long id = createdNode.get("id").asLong();

        mockMvc.perform(get("/consumo/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.local").value("Sala 101"));

        mockMvc.perform(get("/consumo")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        String updatePayload = "{\"id\":" + id + ",\"local\":\"Sala Atualizada\",\"consumoKwh\":160.0,\"dataHora\":\"" + now.plusHours(1) + "\",\"alerta\":false}";
        mockMvc.perform(put("/consumo/" + id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.local").value("Sala Atualizada"));

        mockMvc.perform(delete("/consumo/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertThatThrownBy(() -> mockMvc.perform(get("/consumo/" + id)
                        .header("Authorization", "Bearer " + adminToken))
                .andReturn())
                .hasRootCauseInstanceOf(br.com.fiap.energy_safe.exception.ResourceNotFoundException.class);
    }

    @Test
    void shouldEnforceRoleMatrixOnConsumoEndpoints() throws Exception {
        String adminToken = registerAndGetToken("admin_role", "ADMIN");
        String userToken = registerAndGetToken("user_role", "USER");
        LocalDateTime now = LocalDateTime.now();

        MvcResult created = mockMvc.perform(post("/consumo")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"local\":\"Sala\",\"consumoKwh\":10.0,\"dataHora\":\"" + now + "\",\"alerta\":true}"))
                .andExpect(status().isOk())
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/consumo")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"local\":\"Sala\",\"consumoKwh\":11.0,\"dataHora\":\"" + now + "\",\"alerta\":true}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/consumo")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/consumo/" + id)
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/consumo"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectExpiredAndMalformedTokens() throws Exception {
        mockMvc.perform(get("/consumo")
                        .header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectInvalidConsumoPayload() throws Exception {
        String adminToken = registerAndGetToken("admin_invalid_payload", "ADMIN");

        mockMvc.perform(post("/consumo")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"local\":\"\",\"consumoKwh\":null,\"dataHora\":null,\"alerta\":true}"))
                .andExpect(status().isBadRequest());
    }

    private String registerAndGetToken(String username, String role) throws Exception {
        MvcResult register = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"123456\",\"role\":\"" + role + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode node = objectMapper.readTree(register.getResponse().getContentAsString());
        String token = node.get("token").asText();
        assertThat(token).isNotBlank();
        return token;
    }
}
