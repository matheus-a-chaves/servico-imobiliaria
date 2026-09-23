package laminapro.com.br.domain.dto.response;

public record ErrorResponse(
        int status,
        ErrorDetailResponse error
) {
}