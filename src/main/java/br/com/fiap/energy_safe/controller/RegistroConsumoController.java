package br.com.fiap.energy_safe.controller;

import br.com.fiap.energy_safe.controller.payload.CreateRegistroConsumoRequest;
import br.com.fiap.energy_safe.dto.RegistroConsumoDTO;
import br.com.fiap.energy_safe.exception.ResourceNotFoundException;
import br.com.fiap.energy_safe.service.RegistroConsumoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST do dominio de consumo de energia.
 * Orquestra operacoes CRUD e delega as regras de negocio para a camada de servico.
 */
@RestController
@RequestMapping("/consumo")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
public class RegistroConsumoController {

    private final RegistroConsumoService service;

    /**
     * Lista todos os registros de consumo.
     *
     * <p>Essa operação é permitida apenas para usuários com o papel de USER ou ADMIN.</p>
     *
     * @return uma resposta HTTP com o status 200 OK, contendo a lista de registros de consumo
     */
    @GetMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<RegistroConsumoDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    /**
     * Busca um registro de consumo pelo seu id.
     *
     * <p>Essa operação é permitida apenas para usuários com o papel de USER ou ADMIN.</p>
     *
     * @param id id do registro de consumo
     * @return uma resposta HTTP com o status 200 OK, contendo o registro de consumo encontrado
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<RegistroConsumoDTO> buscarPorId(@PathVariable Long id) throws ResourceNotFoundException {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * Cadastra um novo registro de consumo.
     *
     * <p>Essa operacao e permitida apenas para usuarios com o papel de USER ou ADMIN.</p>
     *
     * @param dto dados do registro de consumo a ser cadastrado
     * @return uma resposta HTTP com o status 200 OK, contendo o registro de consumo cadastrado
     */

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RegistroConsumoDTO> cadastrar(@RequestBody @Valid CreateRegistroConsumoRequest dto) {
        return ResponseEntity.ok(service.cadastrar(dto));
    }

    /**
     * Atualiza um registro de consumo existente.
     *
     * <p>Essa operacao e permitida apenas para usuarios com o papel de USER ou ADMIN.</p>
     *
     * @param id   id do registro de consumo a ser atualizado
     * @param dto  dados do registro de consumo a ser atualizado
     * @return uma resposta HTTP com o status 200 OK, contendo o registro de consumo atualizado
     */
    @PutMapping("/{id}")@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<RegistroConsumoDTO> atualizar(@PathVariable Long id, @RequestBody @Valid RegistroConsumoDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * Deleta um registro de consumo pelo seu id.
     *
     * <p>Essa operacao e permitida apenas para usuarios com o papel de ADMIN.</p>
     *
     * @param id id do registro de consumo
     * @return uma resposta HTTP sem corpo, com o status 204 No Content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
