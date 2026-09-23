package laminapro.com.br.application.exceptions;

import laminapro.com.br.application.exceptions.enums.ErrorMessagesEnum;
import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends ApplicationException {

    public InvalidCredentialsException() {
        super(
                ErrorMessagesEnum.MSE004.getMessage(),
                ErrorMessagesEnum.MSE004.getCode(),
                HttpStatus.UNAUTHORIZED
        );
    }
}
