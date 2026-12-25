package srvimobiliaria.com.br.application.exceptions;

import srvimobiliaria.com.br.application.exceptions.enums.ErrorMessagesEnum;
import org.springframework.http.HttpStatus;

public class TooManyLoginAttemptsException extends ApplicationException {

    private final long retryAfterSeconds;

    public TooManyLoginAttemptsException(long retryAfterSeconds) {
        super(
                ErrorMessagesEnum.MSE008.getMessage(),
                ErrorMessagesEnum.MSE008.getCode(),
                HttpStatus.TOO_MANY_REQUESTS
        );
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
