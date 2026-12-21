package srvimobiliaria.com.br.application.usecases;

import srvimobiliaria.com.br.application.exceptions.InvalidCredentialsException;
import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AuthRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AuthResponse;
import srvimobiliaria.com.br.domain.interfaces.repositories.AccountRepository;
import srvimobiliaria.com.br.domain.interfaces.security.PasswordEncoder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildAccount;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.EMAIL;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.PASSWORD;
import static srvimobiliaria.com.br.Fixtures.AuthFixture.buildRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthUseCaseImplTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccountRepository accountRepository;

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

    @Test
    @DisplayName("deve autenticar quando o e-mail existir e a senha estiver correta")
    void shouldAuthenticate() {
        AuthRequest request = buildRequest();
        Account account = buildAccount();
        when(accountRepository.findByEmail(EMAIL)).thenReturn(account);
        when(passwordEncoder.matches(PASSWORD, account.getPassword())).thenReturn(true);

        AuthResponse result = authUseCase.authenticate(request);

        assertThat(result).isNotNull();
        verify(passwordEncoder).matches(PASSWORD, account.getPassword());
    }

    @Test
    @DisplayName("deve lançar InvalidCredentialsException quando a requisição for nula")
    void shouldThrowWhenRequestIsNull() {
        assertThatThrownBy(() -> authUseCase.authenticate(null))
                .satisfies(AuthUseCaseImplTest::assertInvalidCredentials);

        verifyNoInteractions(accountRepository, passwordEncoder);
    }

    @Test
    @DisplayName("deve lançar InvalidCredentialsException quando o e-mail não estiver cadastrado")
    void shouldThrowWhenAccountNotFound() {
        AuthRequest request = buildRequest();
        when(accountRepository.findByEmail(EMAIL)).thenReturn(null);

        assertThatThrownBy(() -> authUseCase.authenticate(request))
                .satisfies(AuthUseCaseImplTest::assertInvalidCredentials);

        verifyNoInteractions(passwordEncoder);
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
    }
}
