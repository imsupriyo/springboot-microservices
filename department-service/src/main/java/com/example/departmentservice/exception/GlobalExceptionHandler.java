package com.example.departmentservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDate;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ResourceNotFoundException.class, DepartmentNotFoundException.class})
    public ResponseEntity<ErrorDetails> handleNotFoundException(RuntimeException e, WebRequest webRequest) {
        return errorResponse(e, webRequest, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(MissingDepartmentCodeException.class)
    public ResponseEntity<ErrorDetails> handleMissingDepartmentCode(MissingDepartmentCodeException e, WebRequest webRequest) {
        return errorResponse(e, webRequest, HttpStatus.BAD_REQUEST);
    }

    private ResponseEntity<ErrorDetails> errorResponse(RuntimeException e, WebRequest webRequest, HttpStatus status) {
        ErrorDetails errorDetails = ErrorDetails.builder()
                .timestamp(LocalDate.now())
                .message(e.getMessage())
                .details(webRequest.getDescription(false))
                .build();
        return new ResponseEntity<>(errorDetails, status);
    }
}
