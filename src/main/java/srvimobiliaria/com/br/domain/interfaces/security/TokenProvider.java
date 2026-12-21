package srvimobiliaria.com.br.domain.interfaces.security;

import srvimobiliaria.com.br.domain.dto.Account;

public interface TokenProvider {
    String generateToken(Account account);

    long getExpirationInSeconds();
}
