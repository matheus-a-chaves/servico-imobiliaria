package srvimobiliaria.com.br.application.exceptions;

import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import org.springframework.http.HttpStatus;

public class CreateAccountException extends ApplicationException {

    public CreateAccountException(String message) {
        super(
                message,
                ErrorMessagesEnum.MSE002.getCode(),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
