package laminapro.com.br.application.exceptions;

import laminapro.com.br.application.exceptions.enums.ErrorMessagesEnum;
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
