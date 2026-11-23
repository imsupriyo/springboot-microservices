package com.example.organizationservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDate;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ResourceNotFoundException.class, OrganizationNotFoundException.class})
    public ResponseEntity<ErrorDetails> handleNotFoundException(RuntimeException exception, WebRequest webRequest) {
        return errorResponse(exception, webRequest, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MissingOrganizationCodeException.class)
    public ResponseEntity<ErrorDetails> handleMissingOrganizationCode(MissingOrganizationCodeException exception, WebRequest webRequest) {
        return errorResponse(exception, webRequest, HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<ErrorDetails> errorResponse(RuntimeException exception, WebRequest webRequest, HttpStatus status) {
        ErrorDetails errorDetails = ErrorDetails.builder()
                .timestamp(LocalDate.now())
                .message(exception.getMessage())
                .details(webRequest.getDescription(false))
                .build();
        return new ResponseEntity<>(errorDetails, status);
    }
}
