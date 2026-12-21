package srvimobiliaria.com.br.application.interfaces;

import srvimobiliaria.com.br.adapters.controllers.dto.request.AccountRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AccountResponse;

public interface AccountUseCase {
    AccountResponse createAccount(AccountRequest accountRequest);
}
