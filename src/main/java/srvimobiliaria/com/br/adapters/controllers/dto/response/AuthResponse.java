package srvimobiliaria.com.br.adapters.controllers.dto.response;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AuthResponse {
    private String accessToken;
    private String tokenType;
    private long expiresIn;
    private String refreshToken;
    private UsuarioResponse user;

}
