package srvimobiliaria.com.br.adapters.repositories.impl;

import srvimobiliaria.com.br.adapters.entities.JpaAccountEntity;
import srvimobiliaria.com.br.adapters.repositories.JpaAccountRepository;
import srvimobiliaria.com.br.application.exceptions.CreateAccountException;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.domain.interfaces.repositories.AccountRepository;
import srvimobiliaria.com.br.utils.mappers.AccountMapper;
import org.springframework.stereotype.Repository;

import java.util.UUID;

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

    @Override
    public Account findById(UUID uuid) {
        return jpaAccountRepository.findById(uuid)
                .map(accountMapper::jpaToDomainLogin)
                .orElse(null);
    }
}
