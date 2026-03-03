package br.com.fiap.energy_safe.security;

import br.com.fiap.energy_safe.security.user.Role;
import br.com.fiap.energy_safe.security.user.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Key;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
/**
 * Testes unitarios do filtro JWT.
 * Verifica processamento do cabecalho Authorization e populacao do SecurityContext.
 */
class JwtAuthenticationFilterTest {

    private static final String VALID_SECRET = "YWFhYWFhYWFhYWFhYWFhYWFhYWFhYWFhYWFhYWFhYWE=";

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldSkipWhenAuthorizationHeaderIsMissing() throws Exception {
        UserDetailsService uds = mock(UserDetailsService.class);
        var filter = new JwtAuthenticationFilter(uds);
        ReflectionTestUtils.setField(filter, "secret", VALID_SECRET);
        var req = new MockHttpServletRequest();
        var res = new MockHttpServletResponse();

        filter.doFilter(req, res, new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldSkipWhenHeaderIsNotBearer() throws Exception {
        UserDetailsService uds = mock(UserDetailsService.class);
        var filter = new JwtAuthenticationFilter(uds);
        ReflectionTestUtils.setField(filter, "secret", VALID_SECRET);
        var req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Basic abc");
        var res = new MockHttpServletResponse();

        filter.doFilter(req, res, new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldClearContextWhenTokenIsInvalid() throws Exception {
        UserDetailsService uds = mock(UserDetailsService.class);
        var filter = new JwtAuthenticationFilter(uds);
        ReflectionTestUtils.setField(filter, "secret", VALID_SECRET);
        var req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer invalid.token");
        var res = new MockHttpServletResponse();

        filter.doFilter(req, res, new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void shouldAuthenticateWhenTokenIsValid() throws Exception {
        UserDetailsService uds = mock(UserDetailsService.class);
        var user = User.builder().username("john").password("pwd").role(Role.USER).build();
        when(uds.loadUserByUsername("john")).thenReturn(user);
        var filter = new JwtAuthenticationFilter(uds);
        ReflectionTestUtils.setField(filter, "secret", VALID_SECRET);
        var req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer " + createToken("john"));
        var res = new MockHttpServletResponse();

        filter.doFilter(req, res, new MockFilterChain());

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("john");
    }

    private String createToken(String subject) {
        byte[] keyBytes = Decoders.BASE64.decode(VALID_SECRET);
        Key key = Keys.hmacShaKeyFor(keyBytes);
        return JWT.create()
                .withSubject(subject)
                .sign(Algorithm.HMAC256(key.getEncoded()));
    }
}
