package srvimobiliaria.com.br.application.exceptions;

import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import org.springframework.http.HttpStatus;

public class InvalidRefreshTokenException extends ApplicationException {

    public InvalidRefreshTokenException() {
        super(
                ErrorMessagesEnum.MSE006.getMessage(),
                ErrorMessagesEnum.MSE006.getCode(),
                HttpStatus.UNAUTHORIZED
        );
    }
}
