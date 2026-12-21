package srvimobiliaria.com.br.utils.mappers;

import srvimobiliaria.com.br.adapters.entities.JpaRefreshTokenEntity;
import srvimobiliaria.com.br.domain.dto.RefreshToken;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(componentModel = "spring")
public interface RefreshTokenMapper {

    @Mappings({
            @Mapping(source = "jpa.uuid", target = "uuid"),
            @Mapping(source = "jpa.accountUuid", target = "accountUuid"),
            @Mapping(source = "jpa.tokenHash", target = "tokenHash"),
            @Mapping(source = "jpa.expiresAt", target = "expiresAt"),
            @Mapping(source = "jpa.revokedAt", target = "revokedAt"),
            @Mapping(source = "jpa.createdAt", target = "createdAt")
    })
    RefreshToken jpaToDomain(JpaRefreshTokenEntity jpa);
}
