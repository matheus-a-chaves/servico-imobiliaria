package srvimobiliaria.com.br.adapters.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.test.util.ReflectionTestUtils;
import srvimobiliaria.com.br.domain.dto.Account;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildAccount;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderAdapterTest {

    private static final String SECRET = "segredo-de-teste-com-pelo-menos-32-bytes!!";
    private static final String ISSUER = "imobiliaria-teste";
    private static final long EXPIRATION = 3600L;

    private final JwtTokenProviderAdapter adapter = buildAdapter(SECRET);

    private static JwtTokenProviderAdapter buildAdapter(String secret) {
        JwtTokenProviderAdapter adapter = new JwtTokenProviderAdapter();
        ReflectionTestUtils.setField(adapter, "secret", secret);
        ReflectionTestUtils.setField(adapter, "issuer", ISSUER);
        ReflectionTestUtils.setField(adapter, "expirationInSeconds", EXPIRATION);
        adapter.init();
        return adapter;
    }

    private Jwt decode(String token) {
        return NimbusJwtDecoder
                .withSecretKey(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"))
                .macAlgorithm(MacAlgorithm.HS256)
                .build()
                .decode(token);
    }

    @Test
    @DisplayName("deve gerar um JWT assinado com o uuid e o e-mail da conta")
    void shouldGenerateSignedToken() {
        Account account = buildAccount();

        Jwt jwt = decode(adapter.generateToken(account));

        assertThat(jwt.getSubject()).isEqualTo(account.getUuid().toString());
        assertThat(jwt.getClaimAsString("email")).isEqualTo(account.getEmail());
        assertThat(jwt.getClaimAsString("iss")).isEqualTo(ISSUER);
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt()).getSeconds()).isEqualTo(EXPIRATION);
    }

    @Test
    @DisplayName("deve informar o tempo de expiração configurado")
    void shouldReturnExpiration() {
        assertThat(adapter.getExpirationInSeconds()).isEqualTo(EXPIRATION);
    }

    @Test
    @DisplayName("deve recusar segredo com menos de 32 bytes")
    void shouldRejectShortSecret() {
        assertThatThrownBy(() -> buildAdapter("curto"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("deve recusar segredo nulo")
    void shouldRejectNullSecret() {
        assertThatThrownBy(() -> buildAdapter(null))
                .isInstanceOf(IllegalStateException.class);
    }
}
