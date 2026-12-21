package srvimobiliaria.com.br.Fixtures;

import srvimobiliaria.com.br.adapters.entities.JpaRefreshTokenEntity;
import srvimobiliaria.com.br.domain.dto.RefreshToken;

import java.util.Date;
import java.util.UUID;

public final class RefreshTokenFixture {

    public static final String REFRESH_TOKEN = "refresh-atual";
    public static final String TOKEN_HASH = "hash-refresh-atual";
    public static final long ONE_HOUR_MILLIS = 3_600_000L;

    private RefreshTokenFixture() {
    }

    public static RefreshToken buildRefreshToken() {
        return buildRefreshToken(UUID.randomUUID(), inMillis(ONE_HOUR_MILLIS), null);
    }

    public static RefreshToken buildRefreshToken(UUID accountUuid, Date expiresAt, Date revokedAt) {
        return new RefreshToken(UUID.randomUUID(), accountUuid, TOKEN_HASH, expiresAt, revokedAt,
                inMillis(-60_000L));
    }

    public static RefreshToken buildRevokedRefreshToken(UUID accountUuid) {
        return buildRefreshToken(accountUuid, inMillis(ONE_HOUR_MILLIS), inMillis(-10_000L));
    }

    public static RefreshToken buildExpiredRefreshToken(UUID accountUuid) {
        return buildRefreshToken(accountUuid, inMillis(-1_000L), null);
    }

    public static JpaRefreshTokenEntity buildEntity() {
        return new JpaRefreshTokenEntity(buildRefreshToken());
    }

    public static Date inMillis(long offsetMillis) {
        return new Date(System.currentTimeMillis() + offsetMillis);
    }
}
