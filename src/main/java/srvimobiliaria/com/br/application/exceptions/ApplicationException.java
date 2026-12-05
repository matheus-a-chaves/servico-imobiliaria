package srvimobiliaria.com.br.application.exceptions;

import org.springframework.http.HttpStatus;

public abstract class ApplicationException extends RuntimeException {

    private final HttpStatus status;
    private String code;

    protected ApplicationException(
            String message,
            String detail,
            HttpStatus status
    ) {
        super(message);
        this.code = detail;
        this.status = status;
    }

    protected ApplicationException(
            String message,
            HttpStatus status
    ) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}