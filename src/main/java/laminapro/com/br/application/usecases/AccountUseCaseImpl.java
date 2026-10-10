package laminapro.com.br.application.usecases;

import laminapro.com.br.application.exceptions.ApplicationException;
import laminapro.com.br.application.exceptions.CreateAccountException;
import laminapro.com.br.application.exceptions.EmailAlreadyRegisteredException;
import laminapro.com.br.application.interfaces.AccountUseCase;
import laminapro.com.br.domain.dto.Account;
import laminapro.com.br.domain.dto.request.AccountRequest;
import laminapro.com.br.domain.dto.response.AccountResponse;
import laminapro.com.br.domain.interfaces.repositories.AccountRepository;
import laminapro.com.br.domain.interfaces.security.PasswordEncoder;
import laminapro.com.br.utils.mappers.AccountMapper;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class AccountUseCaseImpl implements AccountUseCase {

    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    public AccountUseCaseImpl(PasswordEncoder passwordEncoder, AccountRepository accountRepository, AccountMapper accountMapper) {
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
        this.accountMapper = accountMapper;
    }

    @Override
    public AccountResponse createAccount(AccountRequest accountRequest) {
        try {
            if (isEmailExists(accountRequest.getEmail())) {
                throw new EmailAlreadyRegisteredException();
            }
            final String passwordWithBcrypt = passwordEncoder.encode(accountRequest.getPassword());
            accountRequest.setPassword(passwordWithBcrypt);

            final Account account = accountMapper.requestToDomainAccount(accountRequest);
            account.setActive(true);

            return accountMapper.accountToResponse(
                    accountRepository.save(account)
            );

        } catch (ApplicationException exception) {
            throw exception;
        } catch (Exception ex) {
            throw new CreateAccountException(ex.getMessage());
        }
    }

    private boolean isEmailExists(final String email) {
        Account accountCreated = accountRepository.findByEmail(email);
        return !Objects.isNull(accountCreated);
    }
}
