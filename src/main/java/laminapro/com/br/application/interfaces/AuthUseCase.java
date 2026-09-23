package laminapro.com.br.application.interfaces;

import laminapro.com.br.domain.dto.request.AuthRequest;
import laminapro.com.br.domain.dto.response.AuthResponse;

public interface AuthUseCase {
    AuthResponse authenticate(AuthRequest authRequest);
}
