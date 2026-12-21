package srvimobiliaria.com.br.adapters.repositories.impl;

import srvimobiliaria.com.br.adapters.entities.JpaRefreshTokenEntity;
import srvimobiliaria.com.br.adapters.repositories.JpaRefreshTokenRepository;
import srvimobiliaria.com.br.application.exceptions.SaveRefreshTokenException;
import srvimobiliaria.com.br.domain.dto.RefreshToken;
import srvimobiliaria.com.br.domain.interfaces.repositories.RefreshTokenRepository;
import srvimobiliaria.com.br.utils.mappers.RefreshTokenMapper;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.UUID;

@Repository
public class RefreshTokenRepositoryImpl implements RefreshTokenRepository {

    private final JpaRefreshTokenRepository jpaRefreshTokenRepository;
    private final RefreshTokenMapper refreshTokenMapper;

    public RefreshTokenRepositoryImpl(final JpaRefreshTokenRepository jpaRefreshTokenRepository,
                                      final RefreshTokenMapper refreshTokenMapper) {
        this.jpaRefreshTokenRepository = jpaRefreshTokenRepository;
        this.refreshTokenMapper = refreshTokenMapper;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        try {
            JpaRefreshTokenEntity refreshTokenEntity = jpaRefreshTokenRepository.save(new JpaRefreshTokenEntity(refreshToken));
            return refreshTokenMapper.jpaToDomain(refreshTokenEntity);
        } catch (Exception e) {
            throw new SaveRefreshTokenException(e.getMessage());
        }
    }

    @Override
    public RefreshToken findByTokenHash(String tokenHash) {
        JpaRefreshTokenEntity refreshTokenEntity = jpaRefreshTokenRepository.findByTokenHash(tokenHash);
        return refreshTokenMapper.jpaToDomain(refreshTokenEntity);
    }

    @Override
    public void revokeAllActiveByAccount(UUID accountUuid, Date revokedAt) {
        jpaRefreshTokenRepository.revokeAllActiveByAccountUuid(accountUuid, revokedAt);
    }
}
