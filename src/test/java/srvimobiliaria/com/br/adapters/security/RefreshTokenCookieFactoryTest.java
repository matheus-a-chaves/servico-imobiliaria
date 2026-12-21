package srvimobiliaria.com.br.adapters.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenCookieFactoryTest {

    @Test
    @DisplayName("deve criar cookie HttpOnly, Secure, SameSite=Strict, restrito a /auth")
    void shouldCreateSecureCookie() {
        ResponseCookie cookie = new RefreshTokenCookieFactory(true, 604800L).create("token");

        assertThat(cookie.getName()).isEqualTo(RefreshTokenCookieFactory.COOKIE_NAME);
        assertThat(cookie.getValue()).isEqualTo("token");
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.isSecure()).isTrue();
        assertThat(cookie.getSameSite()).isEqualTo("Strict");
        assertThat(cookie.getPath()).isEqualTo("/auth");
        assertThat(cookie.getMaxAge()).isEqualTo(Duration.ofSeconds(604800L));
    }

    @Test
    @DisplayName("deve respeitar a configuração de Secure desligado (ambiente local)")
    void shouldAllowInsecureCookieLocally() {
        ResponseCookie cookie = new RefreshTokenCookieFactory(false, 604800L).create("token");

        assertThat(cookie.isSecure()).isFalse();
        assertThat(cookie.isHttpOnly()).isTrue();
    }

    @Test
    @DisplayName("deve criar cookie vazio com Max-Age 0 para apagar no navegador")
    void shouldClearCookie() {
        ResponseCookie cookie = new RefreshTokenCookieFactory(true, 604800L).clear();

        assertThat(cookie.getValue()).isEmpty();
        assertThat(cookie.getMaxAge()).isEqualTo(Duration.ZERO);
        assertThat(cookie.getPath()).isEqualTo("/auth");
        assertThat(cookie.isHttpOnly()).isTrue();
    }
}
