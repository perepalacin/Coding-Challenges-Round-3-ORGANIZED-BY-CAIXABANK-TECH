package com.round3.realestate.exception;

import com.round3.realestate.payload.responses.EmploymentResponse;
import com.round3.realestate.payload.responses.GenericResponse;
import com.round3.realestate.payload.responses.MortgageErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<GenericResponse> handleBadCredentialsException(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new GenericResponse(false, null, ex.getMessage()));
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<GenericResponse> handleNoHandlerFoundException(NoHandlerFoundException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new GenericResponse(false, null, "No handler found for the request"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GenericResponse> handleGeneralException(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new GenericResponse(false, null, "Something went wrong please try again later."));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<GenericResponse> handleRunTimeException(RuntimeException ex) {
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new GenericResponse(false, null, "Something went wrong please try again later."));
    }

    @ExceptionHandler(ScrapeException.class)
    public ResponseEntity<GenericResponse> handleScrapeException(ScrapeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new GenericResponse(false, null, "Failed to scrape the site. Aborting process: " + ex.getMessage()));
    }

    @ExceptionHandler(MortgageException.class)
    public ResponseEntity<MortgageErrorResponse> handleMortgageException(MortgageException ex) {
        return ResponseEntity.status(ex.getStatus()).body(new MortgageErrorResponse(false, ex.getMessage()));
    }

    @ExceptionHandler(AuctionException.class)
    public ResponseEntity<MortgageErrorResponse> handleAuctionException(AuctionException ex) {
        return ResponseEntity.status(ex.getStatus()).body(new MortgageErrorResponse(false, ex.getMessage()));
    }

    @ExceptionHandler(UnauthorizedRequestException.class)
    public ResponseEntity<GenericResponse> handleUnauthorizedRequestException(UnauthorizedRequestException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new GenericResponse(false,  null, "Unauthorised: Full authentication is required to access this resource"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GenericResponse> handleValidationException(MethodArgumentNotValidException ex) {
        List<String> errorMessages = ex.getBindingResult().getAllErrors().stream()
                .map(error -> (error instanceof FieldError fe) ? fe.getField() + ": " + fe.getDefaultMessage() : error.getDefaultMessage())
                .collect(Collectors.toList());

        String joinedMessages = String.join("; ", errorMessages);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new GenericResponse(false, null, joinedMessages));
    }

    @ExceptionHandler(EmploymentException.class)
    public ResponseEntity<GenericResponse> handleEmploymentException (EmploymentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new GenericResponse(false, null, ex.getMessage()));
    }
}
