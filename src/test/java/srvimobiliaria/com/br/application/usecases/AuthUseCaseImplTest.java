package srvimobiliaria.com.br.application.usecases;

import srvimobiliaria.com.br.application.exceptions.InvalidCredentialsException;
import srvimobiliaria.com.br.application.exceptions.InvalidRefreshTokenException;
import srvimobiliaria.com.br.application.exceptions.TooManyLoginAttemptsException;
import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.domain.dto.RefreshToken;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AuthRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AuthResponse;
import srvimobiliaria.com.br.domain.interfaces.repositories.AccountRepository;
import srvimobiliaria.com.br.domain.interfaces.repositories.RefreshTokenRepository;
import srvimobiliaria.com.br.domain.interfaces.security.LoginAttemptLimiter;
import srvimobiliaria.com.br.domain.interfaces.security.PasswordEncoder;
import srvimobiliaria.com.br.domain.interfaces.security.RefreshTokenProvider;
import srvimobiliaria.com.br.domain.interfaces.security.TokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Date;
import java.util.UUID;

import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildAccount;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.EMAIL;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.PASSWORD;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.buildRequest;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.ONE_HOUR_MILLIS;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.REFRESH_TOKEN;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.TOKEN_HASH;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.buildExpiredRefreshToken;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.buildRefreshToken;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.buildRevokedRefreshToken;
import static srvimobiliaria.com.br.Fixtures.RefreshTokenFixture.inMillis;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseImplTest {

    private static final String ACCESS_TOKEN = "jwt-token";
    private static final String NEW_REFRESH = "novo-refresh";
    private static final String NEW_REFRESH_HASH = "hash-novo-refresh";
    private static final long ACCESS_EXPIRATION = 900L;
    private static final long REFRESH_EXPIRATION = 604800L;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private RefreshTokenProvider refreshTokenProvider;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private LoginAttemptLimiter loginAttemptLimiter;

    @InjectMocks
    private AuthUseCaseImpl authUseCase;

    private static void assertInvalidCredentials(Throwable throwable) {
        assertThat(throwable)
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage(ErrorMessagesEnum.MSE004.getMessage());

        InvalidCredentialsException exception = (InvalidCredentialsException) throwable;
        assertThat(exception.getCode()).isEqualTo(ErrorMessagesEnum.MSE004.getCode());
        assertThat(exception.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private static void assertInvalidRefresh(Throwable throwable) {
        assertThat(throwable)
                .isInstanceOf(InvalidRefreshTokenException.class)
                .hasMessage(ErrorMessagesEnum.MSE006.getMessage());

        InvalidRefreshTokenException exception = (InvalidRefreshTokenException) throwable;
        assertThat(exception.getCode()).isEqualTo(ErrorMessagesEnum.MSE006.getCode());
        assertThat(exception.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private void mockTokenIssuing(Account account) {
        when(refreshTokenProvider.generate()).thenReturn(NEW_REFRESH);
        when(refreshTokenProvider.hash(NEW_REFRESH)).thenReturn(NEW_REFRESH_HASH);
        when(refreshTokenProvider.getExpirationInSeconds()).thenReturn(REFRESH_EXPIRATION);
        when(tokenProvider.generateToken(account)).thenReturn(ACCESS_TOKEN);
        when(tokenProvider.getExpirationInSeconds()).thenReturn(ACCESS_EXPIRATION);
    }

    private static void assertIssuedTokens(AuthResponse result) {
        assertThat(result.getAccessToken()).isEqualTo(ACCESS_TOKEN);
        assertThat(result.getTokenType()).isEqualTo("Bearer");
        assertThat(result.getExpiresIn()).isEqualTo(ACCESS_EXPIRATION);
        assertThat(result.getRefreshToken()).isEqualTo(NEW_REFRESH);
    }

    @Nested
    @DisplayName("authenticate")
    class Authenticate {

        @Test
        @DisplayName("deve autenticar e emitir access token e refresh token")
        void shouldAuthenticate() {
            AuthRequest request = buildRequest();
            Account account = buildAccount();
            when(accountRepository.findByEmail(EMAIL)).thenReturn(account);
            when(passwordEncoder.matches(PASSWORD, account.getPassword())).thenReturn(true);
            mockTokenIssuing(account);

            Date before = new Date();
            AuthResponse result = authUseCase.authenticate(request);

            assertIssuedTokens(result);

            ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
            verify(refreshTokenRepository).save(captor.capture());
            RefreshToken saved = captor.getValue();
            assertThat(saved.getAccountUuid()).isEqualTo(account.getUuid());
            assertThat(saved.getTokenHash()).isEqualTo(NEW_REFRESH_HASH);
            assertThat(saved.getRevokedAt()).isNull();
            assertThat(saved.getExpiresAt()).isAfterOrEqualTo(new Date(before.getTime() + REFRESH_EXPIRATION * 1000));
            verify(loginAttemptLimiter).reset(EMAIL.toLowerCase());
        }

        @Test
        @DisplayName("deve lançar InvalidCredentialsException quando a requisição for nula")
        void shouldThrowWhenRequestIsNull() {
            assertThatThrownBy(() -> authUseCase.authenticate(null))
                    .satisfies(AuthUseCaseImplTest::assertInvalidCredentials);

            verifyNoInteractions(accountRepository, tokenProvider, refreshTokenRepository, loginAttemptLimiter);
        }

        @Test
        @DisplayName("deve lançar InvalidCredentialsException quando o e-mail não estiver cadastrado")
        void shouldThrowWhenAccountNotFound() {
            AuthRequest request = buildRequest();
            when(accountRepository.findByEmail(EMAIL)).thenReturn(null);

            assertThatThrownBy(() -> authUseCase.authenticate(request))
                    .satisfies(AuthUseCaseImplTest::assertInvalidCredentials);

            verify(loginAttemptLimiter).registerFailure(EMAIL.toLowerCase());
            verifyNoInteractions(tokenProvider, refreshTokenRepository);
        }

        @Test
        @DisplayName("deve conferir a senha contra um hash falso quando o e-mail não existir (mesmo tempo de resposta)")
        void shouldCheckDummyHashWhenAccountNotFound() {
            AuthRequest request = buildRequest();
            when(accountRepository.findByEmail(EMAIL)).thenReturn(null);

            assertThatThrownBy(() -> authUseCase.authenticate(request))
                    .isInstanceOf(InvalidCredentialsException.class);

            verify(passwordEncoder).matches(eq(PASSWORD), any());
        }

        @Test
        @DisplayName("deve lançar TooManyLoginAttemptsException quando o e-mail estiver bloqueado")
        void shouldThrowWhenBlocked() {
            AuthRequest request = buildRequest();
            when(loginAttemptLimiter.isBlocked(EMAIL.toLowerCase())).thenReturn(true);
            when(loginAttemptLimiter.getBlockSeconds()).thenReturn(900L);

            assertThatThrownBy(() -> authUseCase.authenticate(request))
                    .isInstanceOfSatisfying(TooManyLoginAttemptsException.class, exception -> {
                        assertThat(exception.getCode()).isEqualTo(ErrorMessagesEnum.MSE008.getCode());
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
                        assertThat(exception.getRetryAfterSeconds()).isEqualTo(900L);
                    });

            verifyNoInteractions(accountRepository, tokenProvider, refreshTokenRepository);
            verify(passwordEncoder, never()).matches(any(), any());
        }

        @Test
        @DisplayName("deve lançar InvalidCredentialsException quando a senha estiver incorreta")
        void shouldThrowWhenPasswordDoesNotMatch() {
            AuthRequest request = buildRequest();
            Account account = buildAccount();
            when(accountRepository.findByEmail(EMAIL)).thenReturn(account);
            when(passwordEncoder.matches(PASSWORD, account.getPassword())).thenReturn(false);

            assertThatThrownBy(() -> authUseCase.authenticate(request))
                    .satisfies(AuthUseCaseImplTest::assertInvalidCredentials);

            verify(loginAttemptLimiter).registerFailure(EMAIL.toLowerCase());
            verify(loginAttemptLimiter, never()).reset(any());
            verifyNoInteractions(tokenProvider, refreshTokenRepository);
        }
    }

    @Nested
    @DisplayName("refresh")
    class Refresh {

        @Test
        @DisplayName("deve revogar o refresh token atual e emitir um novo par")
        void shouldRotateTokens() {
            Account account = buildAccount();
            RefreshToken stored = buildRefreshToken(account.getUuid(), inMillis(ONE_HOUR_MILLIS), null);
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(stored);
            when(accountRepository.findById(account.getUuid())).thenReturn(account);
            mockTokenIssuing(account);

            AuthResponse result = authUseCase.refresh(REFRESH_TOKEN);

            assertIssuedTokens(result);
            assertThat(stored.getRevokedAt()).isNotNull();
            verify(refreshTokenRepository).save(stored);
            verify(refreshTokenRepository, never()).revokeAllActiveByAccount(any(), any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = "   ")
        @DisplayName("deve lançar InvalidRefreshTokenException quando o token não for enviado")
        void shouldThrowWhenTokenIsBlank(String token) {
            assertThatThrownBy(() -> authUseCase.refresh(token))
                    .satisfies(AuthUseCaseImplTest::assertInvalidRefresh);

            verifyNoInteractions(refreshTokenRepository, tokenProvider);
        }

        @Test
        @DisplayName("deve lançar InvalidRefreshTokenException quando o token não existir")
        void shouldThrowWhenTokenNotFound() {
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(null);

            assertThatThrownBy(() -> authUseCase.refresh(REFRESH_TOKEN))
                    .satisfies(AuthUseCaseImplTest::assertInvalidRefresh);

            verifyNoInteractions(tokenProvider, accountRepository);
        }

        @Test
        @DisplayName("deve revogar todas as sessões da conta quando um token já usado for reapresentado")
        void shouldRevokeAllWhenTokenIsReused() {
            UUID accountUuid = UUID.randomUUID();
            RefreshToken stored = buildRevokedRefreshToken(accountUuid);
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(stored);

            assertThatThrownBy(() -> authUseCase.refresh(REFRESH_TOKEN))
                    .satisfies(AuthUseCaseImplTest::assertInvalidRefresh);

            verify(refreshTokenRepository).revokeAllActiveByAccount(eq(accountUuid), any(Date.class));
            verifyNoInteractions(tokenProvider, accountRepository);
        }

        @Test
        @DisplayName("deve lançar InvalidRefreshTokenException quando o token estiver expirado")
        void shouldThrowWhenTokenIsExpired() {
            RefreshToken stored = buildExpiredRefreshToken(UUID.randomUUID());
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(stored);

            assertThatThrownBy(() -> authUseCase.refresh(REFRESH_TOKEN))
                    .satisfies(AuthUseCaseImplTest::assertInvalidRefresh);

            verify(refreshTokenRepository, never()).save(any());
            verify(refreshTokenRepository, never()).revokeAllActiveByAccount(any(), any());
            verifyNoInteractions(tokenProvider, accountRepository);
        }

        @Test
        @DisplayName("deve lançar InvalidRefreshTokenException quando a conta não existir mais")
        void shouldThrowWhenAccountNotFound() {
            UUID accountUuid = UUID.randomUUID();
            RefreshToken stored = buildRefreshToken(accountUuid, inMillis(ONE_HOUR_MILLIS), null);
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(stored);
            when(accountRepository.findById(accountUuid)).thenReturn(null);

            assertThatThrownBy(() -> authUseCase.refresh(REFRESH_TOKEN))
                    .satisfies(AuthUseCaseImplTest::assertInvalidRefresh);

            assertThat(stored.getRevokedAt()).isNotNull();
            verifyNoInteractions(tokenProvider);
        }

        @Test
        @DisplayName("deve lançar InvalidRefreshTokenException quando a conta estiver inativa")
        void shouldThrowWhenAccountIsInactive() {
            Account account = buildAccount();
            account.setActive(false);
            RefreshToken stored = buildRefreshToken(account.getUuid(), inMillis(ONE_HOUR_MILLIS), null);
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(stored);
            when(accountRepository.findById(account.getUuid())).thenReturn(account);

            assertThatThrownBy(() -> authUseCase.refresh(REFRESH_TOKEN))
                    .satisfies(AuthUseCaseImplTest::assertInvalidRefresh);

            verifyNoInteractions(tokenProvider);
        }
    }

    @Nested
    @DisplayName("logout")
    class Logout {

        @Test
        @DisplayName("deve revogar o refresh token informado")
        void shouldRevokeToken() {
            RefreshToken stored = buildRefreshToken();
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(stored);

            authUseCase.logout(REFRESH_TOKEN);

            assertThat(stored.getRevokedAt()).isNotNull();
            verify(refreshTokenRepository).save(stored);
        }

        @Test
        @DisplayName("não deve fazer nada quando o token já estiver revogado")
        void shouldIgnoreAlreadyRevokedToken() {
            RefreshToken stored = buildRevokedRefreshToken(UUID.randomUUID());
            Date revokedAt = stored.getRevokedAt();
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(stored);

            authUseCase.logout(REFRESH_TOKEN);

            assertThat(stored.getRevokedAt()).isEqualTo(revokedAt);
            verify(refreshTokenRepository, never()).save(any());
        }

        @Test
        @DisplayName("não deve fazer nada quando o token não existir")
        void shouldIgnoreUnknownToken() {
            when(refreshTokenProvider.hash(REFRESH_TOKEN)).thenReturn(TOKEN_HASH);
            when(refreshTokenRepository.findByTokenHash(TOKEN_HASH)).thenReturn(null);

            authUseCase.logout(REFRESH_TOKEN);

            verify(refreshTokenRepository, never()).save(any());
        }

        @ParameterizedTest
        @NullAndEmptySource
        @DisplayName("não deve fazer nada quando o token não for enviado")
        void shouldIgnoreBlankToken(String token) {
            authUseCase.logout(token);

            verifyNoInteractions(refreshTokenRepository, refreshTokenProvider);
        }
    }
}
