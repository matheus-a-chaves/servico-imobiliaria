package laminapro.com.br.utils.mappers;

import laminapro.com.br.adapters.entities.JpaAccountEntity;
import laminapro.com.br.domain.dto.Account;
import laminapro.com.br.domain.dto.request.AccountRequest;
import laminapro.com.br.domain.dto.response.AccountResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mappings({
            @Mapping(source = "jpa.uuid", target = "uuid"),
            @Mapping(source = "jpa.email", target = "email"),
            @Mapping(source = "jpa.password", target = "password")
    })
    Account jpaToDomainLogin(JpaAccountEntity jpa);

    @Mappings({
            @Mapping(source = "request.email", target = "email"),
            @Mapping(source = "request.password", target = "password")
    })
    JpaAccountEntity requestToJpaAccount(AccountRequest request);

    @Mappings({
            @Mapping(source = "account.email", target = "email"),
            @Mapping(source = "account.password", target = "password")
    })
    AccountResponse accountToResponse(Account account);

    @Mappings({
            @Mapping(source = "request.email", target = "email"),
            @Mapping(source = "request.password", target = "password")
    })
    Account requestToDomainAccount(AccountRequest request);
}
