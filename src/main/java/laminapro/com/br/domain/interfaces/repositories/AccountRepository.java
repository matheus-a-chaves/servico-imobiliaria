package laminapro.com.br.domain.interfaces.repositories;

import laminapro.com.br.domain.dto.Account;

import java.util.Optional;

public interface AccountRepository {
    Account save(final Account account);

    Account findByEmail(final String email);
}
