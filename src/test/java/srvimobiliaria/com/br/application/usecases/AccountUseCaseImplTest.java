package srvimobiliaria.com.br.application.usecases;

import srvimobiliaria.com.br.application.exceptions.CreateAccountException;
import srvimobiliaria.com.br.application.exceptions.EmailAlreadyRegisteredException;
import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AccountRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AccountResponse;
import srvimobiliaria.com.br.domain.interfaces.repositories.AccountRepository;
import srvimobiliaria.com.br.domain.interfaces.security.PasswordEncoder;
import srvimobiliaria.com.br.utils.mappers.AccountMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static srvimobiliaria.com.br.Fixtures.AccountFixture.EMAIL;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.PASSWORD;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildAccount;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildRequest;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountUseCaseImplTest {

    private static final String ENCODED_PASSWORD = "2432622431302468617368";

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private AccountUseCaseImpl accountUseCase;

    @Test
    @DisplayName("deve criar a conta ativa, com senha criptografada, e retornar a resposta mapeada")
    void shouldCreateAccount() {
        AccountRequest request = buildRequest();
        Account mappedAccount = new Account();
        Account savedAccount = buildAccount();
        AccountResponse expected = buildResponse();
        when(accountRepository.findByEmail(EMAIL)).thenReturn(null);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(accountMapper.requestToDomainAccount(request)).thenReturn(mappedAccount);
        when(accountRepository.save(mappedAccount)).thenReturn(savedAccount);
        when(accountMapper.accountToResponse(savedAccount)).thenReturn(expected);

        AccountResponse result = accountUseCase.createAccount(request);

        assertThat(result).isSameAs(expected);
        assertThat(request.getPassword()).isEqualTo(ENCODED_PASSWORD);

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
        assertThat(captor.getValue().isActive()).isTrue();
    }

    @Test
    @DisplayName("deve lançar EmailAlreadyRegisteredException quando o e-mail já estiver cadastrado")
    void shouldThrowWhenEmailAlreadyRegistered() {
        AccountRequest request = buildRequest();
        when(accountRepository.findByEmail(EMAIL)).thenReturn(buildAccount());

        assertThatThrownBy(() -> accountUseCase.createAccount(request))
                .isInstanceOf(EmailAlreadyRegisteredException.class)
                .hasMessage(ErrorMessagesEnum.MSE001.getMessage());

        verifyNoInteractions(passwordEncoder, accountMapper);
        verify(accountRepository, never()).save(any());
    }

    @Test
    @DisplayName("deve relançar a ApplicationException original sem encapsular")
    void shouldRethrowApplicationException() {
        AccountRequest request = buildRequest();
        Account mappedAccount = new Account();
        CreateAccountException repositoryException = new CreateAccountException("falha ao salvar");
        when(accountRepository.findByEmail(EMAIL)).thenReturn(null);
        when(passwordEncoder.encode(PASSWORD)).thenReturn(ENCODED_PASSWORD);
        when(accountMapper.requestToDomainAccount(request)).thenReturn(mappedAccount);
        when(accountRepository.save(mappedAccount)).thenThrow(repositoryException);

        assertThatThrownBy(() -> accountUseCase.createAccount(request))
                .isSameAs(repositoryException);

        verify(accountMapper, never()).accountToResponse(any());
    }

    @Test
    @DisplayName("deve encapsular exceções inesperadas em CreateAccountException")
    void shouldWrapUnexpectedException() {
        AccountRequest request = buildRequest();
        when(accountRepository.findByEmail(EMAIL)).thenReturn(null);
        when(passwordEncoder.encode(PASSWORD)).thenThrow(new IllegalStateException("erro inesperado"));

        assertThatThrownBy(() -> accountUseCase.createAccount(request))
                .isInstanceOf(CreateAccountException.class)
                .hasMessage("erro inesperado")
                .satisfies(e -> {
                    CreateAccountException exception = (CreateAccountException) e;
                    assertThat(exception.getCode()).isEqualTo(ErrorMessagesEnum.MSE002.getCode());
                    assertThat(exception.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                });

        verifyNoInteractions(accountMapper);
        verify(accountRepository, never()).save(any());
    }
}
