package br.com.fiap.energy_safe.service;

import br.com.fiap.energy_safe.controller.payload.AuthRequest;
import br.com.fiap.energy_safe.controller.payload.AuthResponse;
import br.com.fiap.energy_safe.controller.payload.RegisterRequest;
import br.com.fiap.energy_safe.security.JwtService;
import br.com.fiap.energy_safe.security.user.User;
import br.com.fiap.energy_safe.security.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servico de aplicacao para cadastro e autenticacao de usuarios.
 * Coordena encoder de senha, autenticacao do Spring Security e emissao de JWT.
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        var user = User.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(request.role())
                .build();

        userRepository.save(user);

        String jwt = jwtService.generateToken(user);
        return new AuthResponse(jwt);
    }

    public AuthResponse authenticate(AuthRequest request) {
        var authToken = new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()
        );

        authenticationManager.authenticate(authToken);

        var user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        String jwt = jwtService.generateToken(user);
        return new AuthResponse(jwt);
    }
}
