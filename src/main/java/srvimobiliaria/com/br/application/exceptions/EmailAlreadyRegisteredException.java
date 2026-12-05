package srvimobiliaria.com.br.application.exceptions;

import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import org.springframework.http.HttpStatus;

public class EmailAlreadyRegisteredException extends ApplicationException {

    public EmailAlreadyRegisteredException() {
        super(
                ErrorMessagesEnum.MSE001.getMessage(),
                ErrorMessagesEnum.MSE001.getCode(),
                HttpStatus.CONFLICT
        );
    }
}