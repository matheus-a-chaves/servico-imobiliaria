package srvimobiliaria.com.br.Fixtures;

import srvimobiliaria.com.br.adapters.entities.JpaAccountEntity;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AccountRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AccountResponse;

import java.util.Date;
import java.util.UUID;

public final class AccountFixture {

    public static final String EMAIL = "user@laminapro.com.br";
    public static final String PASSWORD = "senha123";
    public static final String AVATAR = "avatar.png";
    public static final long TERMS_ACCEPTED_IN_MILLIS = 1760000000000L;

    private AccountFixture() {
    }

    public static AccountRequest buildRequest() {
        return new AccountRequest(EMAIL, PASSWORD, AVATAR, new Date(TERMS_ACCEPTED_IN_MILLIS));
    }

    public static AccountResponse buildResponse() {
        Date now = new Date();
        return new AccountResponse(UUID.randomUUID(), EMAIL, null, true, AVATAR,
                new Date(TERMS_ACCEPTED_IN_MILLIS), now, now);
    }

    public static Account buildAccount() {
        Date now = new Date();
        return new Account(UUID.randomUUID(), EMAIL, PASSWORD, true, null, null, null, AVATAR,
                null, new Date(TERMS_ACCEPTED_IN_MILLIS), now, now);
    }

    public static JpaAccountEntity buildEntity() {
        return new JpaAccountEntity(buildAccount());
    }
}
