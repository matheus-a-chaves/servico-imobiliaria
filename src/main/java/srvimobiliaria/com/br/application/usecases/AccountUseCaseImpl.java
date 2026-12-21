package srvimobiliaria.com.br.application.usecases;

import srvimobiliaria.com.br.application.exceptions.ApplicationException;
import srvimobiliaria.com.br.application.exceptions.CreateAccountException;
import srvimobiliaria.com.br.application.exceptions.EmailAlreadyRegisteredException;
import srvimobiliaria.com.br.application.interfaces.AccountUseCase;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AccountRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AccountResponse;
import srvimobiliaria.com.br.domain.interfaces.repositories.AccountRepository;
import srvimobiliaria.com.br.domain.interfaces.security.PasswordEncoder;
import srvimobiliaria.com.br.utils.mappers.AccountMapper;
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
