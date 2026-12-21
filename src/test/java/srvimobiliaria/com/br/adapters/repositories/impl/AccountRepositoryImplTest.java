package srvimobiliaria.com.br.adapters.repositories.impl;

import srvimobiliaria.com.br.adapters.entities.JpaAccountEntity;
import srvimobiliaria.com.br.adapters.repositories.JpaAccountRepository;
import srvimobiliaria.com.br.application.exceptions.CreateAccountException;
import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.utils.mappers.AccountMapper;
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

import java.util.Optional;
import java.util.UUID;

import static srvimobiliaria.com.br.Fixtures.AccountFixture.EMAIL;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildAccount;
import static srvimobiliaria.com.br.Fixtures.AccountFixture.buildEntity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountRepositoryImplTest {

    @Mock
    private JpaAccountRepository jpaAccountRepository;

    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private AccountRepositoryImpl accountRepository;

    @Nested
    @DisplayName("save")
    class Save {

        @Test
        @DisplayName("deve salvar a entidade e retornar a conta mapeada")
        void shouldSaveAndReturnMappedAccount() {
            Account account = buildAccount();
            JpaAccountEntity savedEntity = buildEntity();
            Account expected = buildAccount();
            when(jpaAccountRepository.save(any(JpaAccountEntity.class))).thenReturn(savedEntity);
            when(accountMapper.jpaToDomainLogin(savedEntity)).thenReturn(expected);

            Account result = accountRepository.save(account);

            assertThat(result).isSameAs(expected);
        }

        @Test
        @DisplayName("deve converter a conta em entidade com os mesmos dados")
        void shouldConvertAccountToEntity() {
            Account account = buildAccount();
            when(jpaAccountRepository.save(any(JpaAccountEntity.class))).thenReturn(buildEntity());

            accountRepository.save(account);

            ArgumentCaptor<JpaAccountEntity> captor = ArgumentCaptor.forClass(JpaAccountEntity.class);
            verify(jpaAccountRepository).save(captor.capture());
            JpaAccountEntity entity = captor.getValue();
            assertThat(entity.getUuid()).isEqualTo(account.getUuid());
            assertThat(entity.getEmail()).isEqualTo(account.getEmail());
            assertThat(entity.getPassword()).isEqualTo(account.getPassword());
            assertThat(entity.isActive()).isEqualTo(account.isActive());
            assertThat(entity.getAvatar()).isEqualTo(account.getAvatar());
            assertThat(entity.getTermsAcceptedIn()).isEqualTo(account.getTermsAcceptedIn());
            assertThat(entity.getCreatedAt()).isEqualTo(account.getCreatedAt());
            assertThat(entity.getUpdatedAt()).isEqualTo(account.getUpdatedAt());
        }

        @Test
        @DisplayName("deve lançar CreateAccountException quando o repositório falhar")
        void shouldThrowCreateAccountExceptionWhenRepositoryFails() {
            Account account = buildAccount();
            when(jpaAccountRepository.save(any(JpaAccountEntity.class)))
                    .thenThrow(new DataIntegrityViolationException("violação de constraint"));

            assertThatThrownBy(() -> accountRepository.save(account))
                    .isInstanceOf(CreateAccountException.class)
                    .hasMessage("violação de constraint")
                    .satisfies(e -> {
                        CreateAccountException exception = (CreateAccountException) e;
                        assertThat(exception.getCode()).isEqualTo(ErrorMessagesEnum.MSE002.getCode());
                        assertThat(exception.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                    });

            verifyNoInteractions(accountMapper);
        }

        @Test
        @DisplayName("deve lançar CreateAccountException quando o mapeamento falhar")
        void shouldThrowCreateAccountExceptionWhenMapperFails() {
            Account account = buildAccount();
            JpaAccountEntity savedEntity = buildEntity();
            when(jpaAccountRepository.save(any(JpaAccountEntity.class))).thenReturn(savedEntity);
            when(accountMapper.jpaToDomainLogin(savedEntity))
                    .thenThrow(new IllegalStateException("erro de mapeamento"));

            assertThatThrownBy(() -> accountRepository.save(account))
                    .isInstanceOf(CreateAccountException.class)
                    .hasMessage("erro de mapeamento");
        }
    }

    @Nested
    @DisplayName("findByEmail")
    class FindByEmail {

        @Test
        @DisplayName("deve buscar pelo e-mail e retornar a conta mapeada")
        void shouldReturnMappedAccount() {
            JpaAccountEntity entity = buildEntity();
            Account expected = buildAccount();
            when(jpaAccountRepository.findByEmail(EMAIL)).thenReturn(entity);
            when(accountMapper.jpaToDomainLogin(entity)).thenReturn(expected);

            Account result = accountRepository.findByEmail(EMAIL);

            assertThat(result).isSameAs(expected);
            verify(jpaAccountRepository).findByEmail(EMAIL);
        }

        @Test
        @DisplayName("deve retornar null quando nenhuma conta for encontrada")
        void shouldReturnNullWhenAccountNotFound() {
            when(jpaAccountRepository.findByEmail(EMAIL)).thenReturn(null);
            when(accountMapper.jpaToDomainLogin(null)).thenReturn(null);

            Account result = accountRepository.findByEmail(EMAIL);

            assertThat(result).isNull();
        }

        @Test
        @DisplayName("deve propagar a exceção quando o repositório falhar")
        void shouldPropagateRepositoryException() {
            when(jpaAccountRepository.findByEmail(EMAIL))
                    .thenThrow(new DataIntegrityViolationException("falha na consulta"));

            assertThatThrownBy(() -> accountRepository.findByEmail(EMAIL))
                    .isInstanceOf(DataIntegrityViolationException.class)
                    .hasMessage("falha na consulta");

            verifyNoInteractions(accountMapper);
        }
    }

    @Nested
    @DisplayName("findById")
    class FindById {

        @Test
        @DisplayName("deve buscar pelo id e retornar a conta mapeada")
        void shouldReturnMappedAccount() {
            UUID uuid = UUID.randomUUID();
            JpaAccountEntity entity = buildEntity();
            Account expected = buildAccount();
            when(jpaAccountRepository.findById(uuid)).thenReturn(Optional.of(entity));
            when(accountMapper.jpaToDomainLogin(entity)).thenReturn(expected);

            assertThat(accountRepository.findById(uuid)).isSameAs(expected);
        }

        @Test
        @DisplayName("deve retornar null quando nenhuma conta for encontrada")
        void shouldReturnNullWhenNotFound() {
            UUID uuid = UUID.randomUUID();
            when(jpaAccountRepository.findById(uuid)).thenReturn(Optional.empty());

            assertThat(accountRepository.findById(uuid)).isNull();
            verifyNoInteractions(accountMapper);
        }
    }
}
