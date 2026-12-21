package srvimobiliaria.com.br.domain.interfaces.repositories;

import srvimobiliaria.com.br.domain.dto.RefreshToken;

import java.util.Date;
import java.util.UUID;

public interface RefreshTokenRepository {
    RefreshToken save(final RefreshToken refreshToken);

    RefreshToken findByTokenHash(final String tokenHash);

    void revokeAllActiveByAccount(final UUID accountUuid, final Date revokedAt);
}
