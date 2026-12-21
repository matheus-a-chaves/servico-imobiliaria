package srvimobiliaria.com.br.application.interfaces;

import srvimobiliaria.com.br.adapters.controllers.dto.request.AuthRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AuthResponse;

public interface AuthUseCase {
    AuthResponse authenticate(AuthRequest authRequest);

    AuthResponse refresh(String refreshToken);

    void logout(String refreshToken);
}
