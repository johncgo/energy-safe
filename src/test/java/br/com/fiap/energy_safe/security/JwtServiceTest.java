package br.com.fiap.energy_safe.security;

import br.com.fiap.energy_safe.security.user.Role;
import br.com.fiap.energy_safe.security.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
/**
 * Testes unitarios do servico de JWT.
 * Garante emissao, leitura de claims e validacao de expiracao dos tokens.
 */
class JwtServiceTest {

    private static final String VALID_SECRET = "YWFhYWFhYWFhYWFhYWFhYWFhYWFhYWFhYWFhYWFhYWE=";

    @Test
    void shouldInitWithValidSecret() {
        var service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", VALID_SECRET);
        ReflectionTestUtils.setField(service, "expiration", 3600000L);

        service.init();

        var user = User.builder().username("john").password("pwd").role(Role.USER).build();
        String token = service.generateToken(user);
        assertThat(token).isNotBlank();
    }

    @Test
    void shouldFailInitWithShortSecret() {
        var service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", "YWFh");
        ReflectionTestUtils.setField(service, "expiration", 3600000L);

        assertThatThrownBy(service::init)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("too short");
    }

    @Test
    void shouldGenerateTokenWithSubjectAndRoles() {
        var service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", VALID_SECRET);
        ReflectionTestUtils.setField(service, "expiration", 3600000L);
        service.init();
        var user = User.builder().username("john").password("pwd").role(Role.ADMIN).build();

        String token = service.generateToken(user);
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(io.jsonwebtoken.io.Decoders.BASE64.decode(VALID_SECRET))
                .build()
                .parseClaimsJws(token)
                .getBody();

        assertThat(claims.getSubject()).isEqualTo("john");
        assertThat((List<String>) claims.get("roles")).contains("ROLE_ADMIN");
    }

    @Test
    void shouldExtractUsername() {
        var service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", VALID_SECRET);
        ReflectionTestUtils.setField(service, "expiration", 3600000L);
        service.init();
        var user = User.builder().username("maria").password("pwd").role(Role.USER).build();
        String token = service.generateToken(user);

        assertThat(service.extractUsername(token)).isEqualTo("maria");
    }

    @Test
    void shouldValidateMatchingUserToken() {
        var service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", VALID_SECRET);
        ReflectionTestUtils.setField(service, "expiration", 3600000L);
        service.init();
        var user = User.builder().username("maria").password("pwd").role(Role.USER).build();
        String token = service.generateToken(user);

        assertThat(service.isTokenValid(token, user)).isTrue();
    }

    @Test
    void shouldInvalidateTokenForDifferentUser() {
        var service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", VALID_SECRET);
        ReflectionTestUtils.setField(service, "expiration", 3600000L);
        service.init();
        var user = User.builder().username("maria").password("pwd").role(Role.USER).build();
        var other = User.builder().username("outro").password("pwd").role(Role.USER).build();
        String token = service.generateToken(user);

        assertThat(service.isTokenValid(token, other)).isFalse();
    }

    @Test
    void shouldInvalidateExpiredToken() {
        var service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", VALID_SECRET);
        ReflectionTestUtils.setField(service, "expiration", -1L);
        service.init();
        var user = User.builder().username("maria").password("pwd").role(Role.USER).build();
        String token = service.generateToken(user);

        assertThatThrownBy(() -> service.isTokenValid(token, user))
                .isInstanceOf(ExpiredJwtException.class);
    }
}
