package laminapro.com.br.application.interfaces;

import laminapro.com.br.domain.dto.request.AccountRequest;
import laminapro.com.br.domain.dto.response.AccountResponse;

public interface AccountUseCase {
    AccountResponse createAccount(AccountRequest accountRequest);
}
