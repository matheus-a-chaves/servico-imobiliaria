package srvimobiliaria.com.br.adapters.controllers;

import srvimobiliaria.com.br.application.exceptions.ApplicationException;
import srvimobiliaria.com.br.application.exceptions.TooManyLoginAttemptsException;
import org.springframework.http.HttpHeaders;
import srvimobiliaria.com.br.adapters.controllers.dto.response.ErrorDetailResponse;
import srvimobiliaria.com.br.adapters.controllers.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExeptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ErrorResponse> handleApplicationException(
            ApplicationException exception
    ) {

        HttpStatus status = exception.getStatus();

        return ResponseEntity
                .status(status)
                .body(toErrorResponse(exception));
    }

    @ExceptionHandler(TooManyLoginAttemptsException.class)
    public ResponseEntity<ErrorResponse> handleTooManyLoginAttempts(
            TooManyLoginAttemptsException exception
    ) {

        return ResponseEntity
                .status(exception.getStatus())
                .header(HttpHeaders.RETRY_AFTER, String.valueOf(exception.getRetryAfterSeconds()))
                .body(toErrorResponse(exception));
    }

    private ErrorResponse toErrorResponse(ApplicationException exception) {
        return new ErrorResponse(exception.getStatus().value(),
                new ErrorDetailResponse(
                        exception.getCode(),
                        exception.getMessage()
                )
        );
    }

}
