package srvimobiliaria.com.br.utils.mappers;

import srvimobiliaria.com.br.adapters.entities.JpaAccountEntity;
import srvimobiliaria.com.br.domain.dto.Account;
import srvimobiliaria.com.br.adapters.controllers.dto.request.AccountRequest;
import srvimobiliaria.com.br.adapters.controllers.dto.response.AccountResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mappings({
            @Mapping(source = "jpa.uuid", target = "uuid"),
            @Mapping(source = "jpa.email", target = "email"),
            @Mapping(source = "jpa.password", target = "password"),
            @Mapping(source = "jpa.active", target = "active"),
            @Mapping(source = "jpa.code", target = "code"),
            @Mapping(source = "jpa.resetToken", target = "resetToken"),
            @Mapping(source = "jpa.resetTokenExpiry", target = "resetTokenExpiry"),
            @Mapping(source = "jpa.avatar", target = "avatar"),
            @Mapping(source = "jpa.lastLogin", target = "lastLogin"),
            @Mapping(source = "jpa.termsAcceptedIn", target = "termsAcceptedIn"),
            @Mapping(source = "jpa.createdAt", target = "createdAt"),
            @Mapping(source = "jpa.updatedAt", target = "updatedAt")
    })
    Account jpaToDomainLogin(JpaAccountEntity jpa);

    @Mappings({
            @Mapping(source = "request.email", target = "email"),
            @Mapping(source = "request.password", target = "password"),
            @Mapping(source = "request.avatar", target = "avatar"),
            @Mapping(source = "request.termsAcceptedIn", target = "termsAcceptedIn")
    })
    JpaAccountEntity requestToJpaAccount(AccountRequest request);

    @Mappings({
            @Mapping(source = "account.uuid", target = "uuid"),
            @Mapping(source = "account.email", target = "email"),
            @Mapping(source = "account.password", target = "password"),
            @Mapping(source = "account.active", target = "active"),
            @Mapping(source = "account.avatar", target = "avatar"),
            @Mapping(source = "account.termsAcceptedIn", target = "termsAcceptedIn"),
            @Mapping(source = "account.createdAt", target = "createdAt"),
            @Mapping(source = "account.updatedAt", target = "updatedAt")
    })
    AccountResponse accountToResponse(Account account);

    @Mappings({
            @Mapping(source = "request.email", target = "email"),
            @Mapping(source = "request.password", target = "password"),
            @Mapping(source = "request.avatar", target = "avatar"),
            @Mapping(source = "request.termsAcceptedIn", target = "termsAcceptedIn")
    })
    Account requestToDomainAccount(AccountRequest request);
}
