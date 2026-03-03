package br.com.fiap.energy_safe.service;

import br.com.fiap.energy_safe.security.user.Role;
import br.com.fiap.energy_safe.security.user.User;
import br.com.fiap.energy_safe.security.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/**
 * Testes unitarios de {@link br.com.fiap.energy_safe.service.CustomUserDetailsService}.
 * Valida carregamento de usuario e erro de credencial inexistente.
 */
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void shouldLoadUserByUsername() {
        var user = User.builder()
                .username("user1")
                .password("hash")
                .role(Role.USER)
                .build();
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));

        var loaded = service.loadUserByUsername("user1");

        assertThat(loaded.getUsername()).isEqualTo("user1");
        assertThat(loaded.getAuthorities()).hasSize(1);
        assertThat(loaded.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_USER");
    }

    @Test
    void shouldThrowWhenUsernameNotFound() {
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("missing"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("missing");
    }
}
