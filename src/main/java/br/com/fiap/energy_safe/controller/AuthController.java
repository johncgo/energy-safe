package br.com.fiap.energy_safe.controller;

import br.com.fiap.energy_safe.controller.payload.AuthRequest;
import br.com.fiap.energy_safe.controller.payload.AuthResponse;
import br.com.fiap.energy_safe.controller.payload.RegisterRequest;
import br.com.fiap.energy_safe.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST responsavel pelos fluxos de autenticacao e registro de usuarios.
 * Exponibiliza endpoints publicos para emissao de token JWT.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationService authenticationService;

    /**
     * Realiza autentica o de um usuario.
     *
     * <p>Exemplo de requisicao:
     * <pre>
     * {
     *   "username": "usuario",
     *   "password": "senha"
     * }
     * </pre>
     *
     * @param request Request de autentica o contendo o username e password do usuario.
     * @return Resposta contendo o token JWT de autentica o, caso a autentica o seja bem sucedida.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody @Valid AuthRequest request) {
        return ResponseEntity.ok(authenticationService.authenticate(request));
    }

    /**
     * Realiza o cadastro de um novo usuario.
     *
     * <p>Exemplo de requisicao:
     * <pre>
     * {
     *   "username": "novo_usuario",
     *   "password": "senha_segura",
     *   "role": "USER"
     * }
     * </pre>
     *
     * @param request Request de cadastro contendo o username, password e papel do usuario.
     * @return Resposta contendo o token JWT de autentica o, caso o cadastro seja bem sucedido.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody @Valid RegisterRequest request) {
        return ResponseEntity.ok(authenticationService.register(request));
    }
}
