package srvimobiliaria.com.br.adapters.controllers.dto.response;

public record ErrorResponse(
        int status,
        ErrorDetailResponse error
) {
}