package srvimobiliaria.com.br.Fixtures;

import srvimobiliaria.com.br.adapters.controllers.dto.request.AuthRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AuthResponse;

public final class AuthFixture {

    public static final String EMAIL = "user@laminapro.com.br";
    public static final String PASSWORD = "senha123";
    public static final String REFRESH_TOKEN = "refresh-token-opaco";

    private AuthFixture() {
    }

    public static AuthRequest buildRequest() {
        return new AuthRequest(EMAIL, PASSWORD);
    }

    public static AuthResponse buildResponse() {
        AuthResponse response = new AuthResponse();
        response.setAccessToken("jwt-token");
        response.setTokenType("Bearer");
        response.setExpiresIn(900L);
        response.setRefreshToken(REFRESH_TOKEN);
        return response;
    }
}
