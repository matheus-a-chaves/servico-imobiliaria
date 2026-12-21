package srvimobiliaria.com.br.domain.interfaces.repositories;

import srvimobiliaria.com.br.domain.dto.Account;

import java.util.UUID;

public interface AccountRepository {
    Account save(final Account account);

    Account findByEmail(final String email);

    Account findById(final UUID uuid);
}
