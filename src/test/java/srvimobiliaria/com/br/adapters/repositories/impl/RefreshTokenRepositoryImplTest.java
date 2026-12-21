package srvimobiliaria.com.br.adapters.repositories.impl;

import srvimobiliaria.com.br.adapters.entities.JpaRefreshTokenEntity;
import srvimobiliaria.com.br.adapters.repositories.JpaRefreshTokenRepository;
import srvimobiliaria.com.br.application.exceptions.SaveRefreshTokenException;
import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import srvimobiliaria.com.br.domain.dto.RefreshToken;
import srvimobiliaria.com.br.utils.mappers.RefreshTokenMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import java.util.Date;
import java.util.UUID;

import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.TOKEN_HASH;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.buildEntity;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.buildRefreshToken;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefreshTokenRepositoryImplTest {

    @Mock
    private JpaRefreshTokenRepository jpaRefreshTokenRepository;

    @Mock
    private RefreshTokenMapper refreshTokenMapper;

    @InjectMocks
    private RefreshTokenRepositoryImpl refreshTokenRepository;

    @Nested
    @DisplayName("save")
    class Save {

        @Test
        @DisplayName("deve salvar a entidade e retornar o refresh token mapeado")
        void shouldSaveAndReturnMappedToken() {
            RefreshToken refreshToken = buildRefreshToken();
            JpaRefreshTokenEntity savedEntity = buildEntity();
            RefreshToken expected = buildRefreshToken();
            when(jpaRefreshTokenRepository.save(any(JpaRefreshTokenEntity.class))).thenReturn(savedEntity);
            when(refreshTokenMapper.jpaToDomain(savedEntity)).thenReturn(expected);

            RefreshToken result = refreshTokenRepository.save(refreshToken);

            assertThat(result).isSameAs(expected);
        }

        @Test
        @DisplayName("deve converter o refresh token em entidade com os mesmos dados")
        void shouldConvertTokenToEntity() {
            RefreshToken refreshToken = buildRefreshToken();
            when(jpaRefreshTokenRepository.save(any(JpaRefreshTokenEntity.class))).thenReturn(buildEntity());

            refreshTokenRepository.save(refreshToken);

            ArgumentCaptor<JpaRefreshTokenEntity> captor = ArgumentCaptor.forClass(JpaRefreshTokenEntity.class);
            verify(jpaRefreshTokenRepository).save(captor.capture());
            JpaRefreshTokenEntity entity = captor.getValue();
            assertThat(entity.getUuid()).isEqualTo(refreshToken.getUuid());
            assertThat(entity.getAccountUuid()).isEqualTo(refreshToken.getAccountUuid());
            assertThat(entity.getTokenHash()).isEqualTo(refreshToken.getTokenHash());
            assertThat(entity.getExpiresAt()).isEqualTo(refreshToken.getExpiresAt());
            assertThat(entity.getRevokedAt()).isEqualTo(refreshToken.getRevokedAt());
            assertThat(entity.getCreatedAt()).isEqualTo(refreshToken.getCreatedAt());
        }

        @Test
        @DisplayName("deve lançar SaveRefreshTokenException quando o repositório falhar")
        void shouldThrowSaveRefreshTokenExceptionWhenRepositoryFails() {
            RefreshToken refreshToken = buildRefreshToken();
            when(jpaRefreshTokenRepository.save(any(JpaRefreshTokenEntity.class)))
                    .thenThrow(new DataIntegrityViolationException("violação de constraint"));

            assertThatThrownBy(() -> refreshTokenRepository.save(refreshToken))
                    .isInstanceOf(SaveRefreshTokenException.class)
                    .hasMessage("violação de constraint")
                    .satisfies(e -> {
                        SaveRefreshTokenException exception = (SaveRefreshTokenException) e;
                        assertThat(exception.getCode()).isEqualTo(ErrorMessagesEnum.MSE007.getCode());
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    });

            verifyNoInteractions(refreshTokenMapper);
        }
    }

    @Nested
    @DisplayName("findByTokenHash")
    class FindByTokenHash {

        @Test
        @DisplayName("deve buscar pelo hash e retornar o refresh token mapeado")
        void shouldReturnMappedToken() {
            JpaRefreshTokenEntity entity = buildEntity();
            RefreshToken expected = buildRefreshToken();
            when(jpaRefreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(entity);
            when(refreshTokenMapper.jpaToDomain(entity)).thenReturn(expected);

            RefreshToken result = refreshTokenRepository.findByTokenHash(TOKEN_HASH);

            assertThat(result).isSameAs(expected);
        }

        @Test
        @DisplayName("deve retornar null quando nenhum token for encontrado")
        void shouldReturnNullWhenNotFound() {
            when(jpaRefreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(null);
            when(refreshTokenMapper.jpaToDomain(null)).thenReturn(null);

            assertThat(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).isNull();
        }
    }

    @Nested
    @DisplayName("revokeAllActiveByAccount")
    class RevokeAllActiveByAccount {

        @Test
        @DisplayName("deve revogar todos os tokens ativos da conta")
        void shouldRevokeAllActiveByAccount() {
            UUID accountUuid = UUID.randomUUID();
            Date now = new Date();

            refreshTokenRepository.revokeAllActiveByAccount(accountUuid, now);

            verify(jpaRefreshTokenRepository).revokeAllActiveByAccountUuid(accountUuid, now);
        }
    }
}
