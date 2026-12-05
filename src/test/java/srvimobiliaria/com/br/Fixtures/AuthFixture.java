package srvimobiliaria.com.br.Fixtures;

import srvimobiliaria.com.br.domain.dto.request.AuthRequest;
import srvimobiliaria.com.br.domain.dto.response.AuthResponse;

public final class AuthFixture {

    public static final String EMAIL = "user@laminapro.com.br";
    public static final String PASSWORD = "senha123";

    private AuthFixture() {
    }

    public static AuthRequest buildRequest() {
        return new AuthRequest(EMAIL, PASSWORD);
    }

    public static AuthResponse buildResponse() {
        return new AuthResponse();
    }
}
