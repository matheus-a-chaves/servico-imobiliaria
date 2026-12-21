package srvimobiliaria.com.br.adapters.controllers.dto.response;

import lombok.Getter;
import lombok.Setter;
import srvimobiliaria.com.br.domain.dto.Address;

import java.util.UUID;

@Getter
@Setter
public class UsuarioResponse {
    private UUID uuid;
    private String cpf;
    private String name;
    private String active;
    private Address address;
    private String accountId;
    private String phoneNumber;
}
