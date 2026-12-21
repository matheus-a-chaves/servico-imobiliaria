package srvimobiliaria.com.br.adapters.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SecureRefreshTokenProviderAdapterTest {

    private static final long EXPIRATION = 604800L;

    private final SecureRefreshTokenProviderAdapter adapter = new SecureRefreshTokenProviderAdapter(EXPIRATION);

    @Test
    @DisplayName("deve gerar tokens aleatórios de 32 bytes em base64 url-safe")
    void shouldGenerateRandomUrlSafeTokens() {
        Set<String> tokens = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            tokens.add(adapter.generate());
        }

        assertThat(tokens).hasSize(100);
        assertThat(tokens).allSatisfy(token -> assertThat(token).matches("[A-Za-z0-9_-]{43}"));
    }

    @Test
    @DisplayName("deve gerar o mesmo hash SHA-256 para o mesmo token")
    void shouldHashDeterministically() {
        String token = adapter.generate();

        String hash = adapter.hash(token);

        assertThat(hash).isEqualTo(adapter.hash(token)).matches("[0-9a-f]{64}").isNotEqualTo(token);
    }

    @Test
    @DisplayName("deve gerar o hash SHA-256 esperado")
    void shouldHashWithSha256() {
        assertThat(adapter.hash("abc"))
                .isEqualTo("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad");
    }

    @Test
    @DisplayName("deve informar o tempo de expiração configurado")
    void shouldReturnExpiration() {
        assertThat(adapter.getExpirationInSeconds()).isEqualTo(EXPIRATION);
    }
}
