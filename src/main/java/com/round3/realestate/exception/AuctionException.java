package com.round3.realestate.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class AuctionException extends RuntimeException {
    private final HttpStatus status;

    public AuctionException(String message, HttpStatus httpStatus) {
        super(message);
        this.status = httpStatus;
    }

}

