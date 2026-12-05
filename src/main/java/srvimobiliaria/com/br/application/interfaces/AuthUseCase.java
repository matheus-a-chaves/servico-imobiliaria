package srvimobiliaria.com.br.application.interfaces;

import srvimobiliaria.com.br.domain.dto.request.AuthRequest;
import srvimobiliaria.com.br.domain.dto.response.AuthResponse;

public interface AuthUseCase {
    AuthResponse authenticate(AuthRequest authRequest);
}
