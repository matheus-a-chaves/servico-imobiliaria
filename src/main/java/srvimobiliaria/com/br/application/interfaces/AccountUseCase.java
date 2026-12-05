package srvimobiliaria.com.br.application.interfaces;

import srvimobiliaria.com.br.domain.dto.request.AccountRequest;
import srvimobiliaria.com.br.domain.dto.response.AccountResponse;

public interface AccountUseCase {
    AccountResponse createAccount(AccountRequest accountRequest);
}
