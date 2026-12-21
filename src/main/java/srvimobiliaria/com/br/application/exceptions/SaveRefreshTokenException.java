package srvimobiliaria.com.br.application.exceptions;

import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import org.springframework.http.HttpStatus;

public class SaveRefreshTokenException extends ApplicationException {

    public SaveRefreshTokenException(String message) {
        super(
                message,
                ErrorMessagesEnum.MSE007.getCode(),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
