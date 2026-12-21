package srvimobiliaria.com.br.adapters.repositories;

import srvimobiliaria.com.br.adapters.entities.JpaRefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.UUID;

public interface JpaRefreshTokenRepository extends JpaRepository<JpaRefreshTokenEntity, UUID> {
    JpaRefreshTokenEntity findByTokenHash(String tokenHash);

    @Modifying
    @Query("""
            update JpaRefreshTokenEntity r
               set r.revokedAt = :revokedAt
             where r.accountUuid = :accountUuid
               and r.revokedAt is null
            """)
    int revokeAllActiveByAccountUuid(@Param("accountUuid") UUID accountUuid,
                                     @Param("revokedAt") Date revokedAt);
}
