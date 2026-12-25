package srvimobiliaria.com.br.application.usecases;

import srvimobiliaria.com.br.application.exceptions.InvalidCredentialsException;
import srvimobiliaria.com.br.application.exceptions.InvalidRefreshTokenException;
import srvimobiliaria.com.br.application.exceptions.TooManyLoginAttemptsException;
import srvimobiliaria.com.br.application.interfaces.AuthUseCase;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Service
public class AuthUseCaseImpl implements AuthUseCase {

    private static final String TOKEN_TYPE = "Bearer";

    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;
    private final TokenProvider tokenProvider;
    private final RefreshTokenProvider refreshTokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginAttemptLimiter loginAttemptLimiter;
    private final String dummyPasswordHash;

    public AuthUseCaseImpl(
            PasswordEncoder passwordEncoder,
            AccountRepository accountRepository,
            TokenProvider tokenProvider,
            RefreshTokenProvider refreshTokenProvider,
            RefreshTokenRepository refreshTokenRepository,
            LoginAttemptLimiter loginAttemptLimiter
    ) {
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
        this.tokenProvider = tokenProvider;
        this.refreshTokenProvider = refreshTokenProvider;
        this.refreshTokenRepository = refreshTokenRepository;
        this.loginAttemptLimiter = loginAttemptLimiter;
        this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    @Transactional
    public AuthResponse authenticate(AuthRequest authRequest) {
        if (authRequest == null) {
            throw new InvalidCredentialsException();
        }

        final String attemptKey = attemptKey(authRequest.getEmail());
        if (loginAttemptLimiter.isBlocked(attemptKey)) {
            throw new TooManyLoginAttemptsException(loginAttemptLimiter.getBlockSeconds());
        }

        Account account = accountRepository.findByEmail(authRequest.getEmail());

        if (account == null) {
            // Confere contra um hash falso para o tempo de resposta não revelar se o e-mail existe.
            passwordEncoder.matches(authRequest.getPassword(), dummyPasswordHash);
            throw failedAttempt(attemptKey);
        }
        if (isPasswordInvalid(authRequest, account)) {
            throw failedAttempt(attemptKey);
        }

        loginAttemptLimiter.reset(attemptKey);
        return issueTokens(account);
    }

    @Override
    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public AuthResponse refresh(String refreshToken) {
        if (isBlank(refreshToken)) {
            throw new InvalidRefreshTokenException();
        }

        final Date now = new Date();
        final RefreshToken storedToken = findStoredToken(refreshToken);

        if (Objects.isNull(storedToken)) {
            throw new InvalidRefreshTokenException();
        }
        if (isRevoked(storedToken)) {
            refreshTokenRepository.revokeAllActiveByAccount(storedToken.getAccountUuid(), now);
            throw new InvalidRefreshTokenException();
        }
        if (isExpired(storedToken, now)) {
            throw new InvalidRefreshTokenException();
        }

        storedToken.setRevokedAt(now);
        refreshTokenRepository.save(storedToken);

        final Account account = accountRepository.findById(storedToken.getAccountUuid());
        if (Objects.isNull(account) || !account.isActive()) {
            throw new InvalidRefreshTokenException();
        }

        return issueTokens(account);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        if (isBlank(refreshToken)) {
            return;
        }

        final RefreshToken storedToken = findStoredToken(refreshToken);
        if (!Objects.isNull(storedToken) && !isRevoked(storedToken)) {
            storedToken.setRevokedAt(new Date());
            refreshTokenRepository.save(storedToken);
        }
    }

    private AuthResponse issueTokens(final Account account) {
        final String rawRefreshToken = refreshTokenProvider.generate();
        final Date refreshExpiresAt = new Date(
                System.currentTimeMillis() + refreshTokenProvider.getExpirationInSeconds() * 1000
        );

        refreshTokenRepository.save(new RefreshToken(
                account.getUuid(),
                refreshTokenProvider.hash(rawRefreshToken),
                refreshExpiresAt
        ));

        final AuthResponse response = new AuthResponse();
        response.setAccessToken(tokenProvider.generateToken(account));
        response.setTokenType(TOKEN_TYPE);
        response.setExpiresIn(tokenProvider.getExpirationInSeconds());
        response.setRefreshToken(rawRefreshToken);
        return response;
    }

    private RefreshToken findStoredToken(final String refreshToken) {
        return refreshTokenRepository.findByTokenHash(refreshTokenProvider.hash(refreshToken));
    }

    private boolean isPasswordInvalid(AuthRequest authRequest, Account account) {
        return !passwordEncoder.matches(authRequest.getPassword(), account.getPassword());
    }

    private InvalidCredentialsException failedAttempt(final String attemptKey) {
        loginAttemptLimiter.registerFailure(attemptKey);
        return new InvalidCredentialsException();
    }

    private String attemptKey(final String email) {
        return Objects.isNull(email) ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isRevoked(final RefreshToken refreshToken) {
        return !Objects.isNull(refreshToken.getRevokedAt());
    }

    private boolean isExpired(final RefreshToken refreshToken, final Date now) {
        return Objects.isNull(refreshToken.getExpiresAt()) || !refreshToken.getExpiresAt().after(now);
    }

    private boolean isBlank(final String value) {
        return Objects.isNull(value) || value.isBlank();
    }
}
