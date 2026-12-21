package srvimobiliaria.com.br.adapters.controllers;

import jakarta.validation.Valid;
import srvimobiliaria.com.br.application.interfaces.AuthUseCase;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AuthRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AuthResponse;
import srvimobiliaria.com.br.adapters.security.RefreshTokenCookieFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthUseCase authUseCase;
    private final RefreshTokenCookieFactory refreshTokenCookieFactory;

    public AuthController(AuthUseCase authUseCase, RefreshTokenCookieFactory refreshTokenCookieFactory) {
        this.authUseCase = authUseCase;
        this.refreshTokenCookieFactory = refreshTokenCookieFactory;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {

        AuthResponse auth = authUseCase.authenticate(request);

        return withRefreshCookie(auth);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = RefreshTokenCookieFactory.COOKIE_NAME, required = false) String refreshToken
    ) {

        AuthResponse auth = authUseCase.refresh(refreshToken);

        return withRefreshCookie(auth);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = RefreshTokenCookieFactory.COOKIE_NAME, required = false) String refreshToken
    ) {

        authUseCase.logout(refreshToken);

        return ResponseEntity
                .noContent()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieFactory.clear().toString())
                .build();
    }

    private ResponseEntity<AuthResponse> withRefreshCookie(final AuthResponse auth) {
        if (Objects.isNull(auth) || Objects.isNull(auth.getRefreshToken())) {
            return ResponseEntity.ok(auth);
        }

        return ResponseEntity
                .ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookieFactory.create(auth.getRefreshToken()).toString())
                .body(auth);
    }
}
