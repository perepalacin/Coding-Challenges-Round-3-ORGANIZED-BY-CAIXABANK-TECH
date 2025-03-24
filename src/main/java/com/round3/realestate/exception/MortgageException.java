package com.round3.realestate.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class MortgageException extends RuntimeException {
    private final HttpStatus status;

    public MortgageException(String message, HttpStatus httpStatus) {
        super(message);
        this.status = httpStatus;
    }

}
