package laminapro.com.br.adapters.repositories.impl;

import laminapro.com.br.adapters.entities.JpaAccountEntity;
import laminapro.com.br.adapters.repositories.JpaAccountRepository;
import laminapro.com.br.application.exceptions.CreateAccountException;
import laminapro.com.br.domain.dto.Account;
import laminapro.com.br.domain.interfaces.repositories.AccountRepository;
import laminapro.com.br.utils.mappers.AccountMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AccountRepositoryImpl implements AccountRepository {

    private final JpaAccountRepository jpaAccountRepository;
    private final AccountMapper accountMapper;

    public AccountRepositoryImpl(final JpaAccountRepository jpaAccountRepository, final AccountMapper accountMapper) {
        this.jpaAccountRepository = jpaAccountRepository;
        this.accountMapper = accountMapper;
    }

    @Override
    public Account save(Account account) {
        try {
            JpaAccountEntity loginEntity = jpaAccountRepository.save(new JpaAccountEntity(account));
            return accountMapper.jpaToDomainLogin(loginEntity);
        } catch (Exception e) {
            throw new CreateAccountException(e.getMessage());
        }
    }

    @Override
    public Account findByEmail(String email) {
        JpaAccountEntity loginEntity = jpaAccountRepository.findByEmail(email);
        return accountMapper.jpaToDomainLogin(loginEntity);
    }
}
