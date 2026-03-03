package br.com.fiap.energy_safe.service;

import br.com.fiap.energy_safe.controller.payload.AuthRequest;
import br.com.fiap.energy_safe.controller.payload.RegisterRequest;
import br.com.fiap.energy_safe.security.JwtService;
import br.com.fiap.energy_safe.security.user.Role;
import br.com.fiap.energy_safe.security.user.User;
import br.com.fiap.energy_safe.security.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios do servico de autenticacao.
 * Cobre cenarios de cadastro, autenticacao e tratamento de usuario inexistente.
 */
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService service;

    @Test
    void shouldRegisterUserAndReturnToken() {
        var request = new RegisterRequest("admin", "123456", Role.ADMIN);
        when(passwordEncoder.encode("123456")).thenReturn("hashed");
        when(jwtService.generateToken(any(User.class))).thenReturn("token");

        var response = service.register(request);

        assertThat(response.token()).isEqualTo("token");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getUsername()).isEqualTo("admin");
        assertThat(captor.getValue().getPassword()).isEqualTo("hashed");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void shouldAuthenticateAndReturnToken() {
        var request = new AuthRequest("john", "pwd");
        var user = User.builder().username("john").password("hash").role(Role.USER).build();
        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt");

        var response = service.authenticate(request);

        assertThat(response.token()).isEqualTo("jwt");
        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken("john", "pwd"));
    }

    @Test
    void shouldThrowWhenAuthenticatedUserNotFound() {
        var request = new AuthRequest("john", "pwd");
        when(userRepository.findByUsername("john")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.authenticate(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Usu");
    }
}
