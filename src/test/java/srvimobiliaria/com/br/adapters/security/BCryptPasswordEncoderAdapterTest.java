package srvimobiliaria.com.br.adapters.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.assertj.core.api.Assertions.assertThat;

class BCryptPasswordEncoderAdapterTest {

    private static final String PASSWORD = "senha123";

    /**
     * Hash de "senha123" gerado no formato do monolito: bcrypt $2b$, custo 10, em hexadecimal.
     */
    private static final String LEGACY_HASH =
            "2432622431302457725473316f387839786457694a6e7a4e2f4e4b712e2e6344795533494e6f666c51594f6e414f73334348623668437033396a424f";

    private final BCryptPasswordEncoderAdapter encoder = new BCryptPasswordEncoderAdapter();

    private static String decodeHex(String hex) {
        return new String(HexFormat.of().parseHex(hex), StandardCharsets.UTF_8);
    }

    @Nested
    @DisplayName("encode")
    class Encode {

        @Test
        @DisplayName("deve gerar o hash em hexadecimal")
        void shouldReturnHex() {
            String encoded = encoder.encode(PASSWORD);

            assertThat(encoded).matches("[0-9a-f]+").hasSize(120);
        }

        @Test
        @DisplayName("deve gerar bcrypt na versão $2b$ com custo 10")
        void shouldUseLegacyBcryptFormat() {
            String hash = decodeHex(encoder.encode(PASSWORD));

            assertThat(hash).startsWith("$2b$10$").hasSize(60);
        }

        @Test
        @DisplayName("deve gerar hashes diferentes para a mesma senha")
        void shouldUseRandomSalt() {
            assertThat(encoder.encode(PASSWORD)).isNotEqualTo(encoder.encode(PASSWORD));
        }
    }

    @Nested
    @DisplayName("matches")
    class Matches {

        @Test
        @DisplayName("deve validar a senha de um hash gerado pelo próprio encoder")
        void shouldMatchOwnHash() {
            assertThat(encoder.matches(PASSWORD, encoder.encode(PASSWORD))).isTrue();
        }

        @Test
        @DisplayName("deve validar a senha de um hash vindo do monolito")
        void shouldMatchLegacyHash() {
            assertThat(encoder.matches(PASSWORD, LEGACY_HASH)).isTrue();
        }

        @Test
        @DisplayName("deve aceitar hash legado em letras maiúsculas")
        void shouldMatchUppercaseLegacyHash() {
            assertThat(encoder.matches(PASSWORD, LEGACY_HASH.toUpperCase())).isTrue();
        }

        @Test
        @DisplayName("deve recusar senha incorreta")
        void shouldNotMatchWrongPassword() {
            assertThat(encoder.matches("senha-errada", LEGACY_HASH)).isFalse();
        }

        @Test
        @DisplayName("deve recusar hash que não está em hexadecimal")
        void shouldNotMatchInvalidHex() {
            assertThat(encoder.matches(PASSWORD, "nao-e-hexadecimal")).isFalse();
        }

        @Test
        @DisplayName("deve recusar hash em texto puro, sem hexadecimal")
        void shouldNotMatchRawBcrypt() {
            assertThat(encoder.matches(PASSWORD, decodeHex(LEGACY_HASH))).isFalse();
        }

        @Test
        @DisplayName("deve recusar senha ou hash nulos ou vazios")
        void shouldNotMatchNullOrBlank() {
            assertThat(encoder.matches(null, LEGACY_HASH)).isFalse();
            assertThat(encoder.matches(PASSWORD, null)).isFalse();
            assertThat(encoder.matches(PASSWORD, "  ")).isFalse();
        }
    }
}
