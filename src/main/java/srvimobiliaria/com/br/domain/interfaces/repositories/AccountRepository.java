package srvimobiliaria.com.br.domain.interfaces.repositories;

import srvimobiliaria.com.br.domain.dto.Account;

public interface AccountRepository {
    Account save(final Account account);

    Account findByEmail(final String email);
}
