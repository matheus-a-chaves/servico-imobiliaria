package srvimobiliaria.com.br.adapters.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RefreshTokenCookieFactory {

    public static final String COOKIE_NAME = "refresh_token";
    private static final String COOKIE_PATH = "/auth";
    private static final String SAME_SITE = "Strict";

    private final boolean secure;
    private final long maxAgeInSeconds;

    public RefreshTokenCookieFactory(
            @Value("${app.auth.cookie-secure}") boolean secure,
            @Value("${app.jwt.refresh-expiration}") long maxAgeInSeconds
    ) {
        this.secure = secure;
        this.maxAgeInSeconds = maxAgeInSeconds;
    }

    public ResponseCookie create(String refreshToken) {
        return build(refreshToken, Duration.ofSeconds(maxAgeInSeconds));
    }

    public ResponseCookie clear() {
        return build("", Duration.ZERO);
    }

    private ResponseCookie build(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite(SAME_SITE)
                .path(COOKIE_PATH)
                .maxAge(maxAge)
                .build();
    }
}
