package com.ead.authuser.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.ResponseEntity.status;

@ControllerAdvice
public class GloblalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorRecordResponse> handlerNotFoundException(NotFoundException ex){
        ErrorRecordResponse errorResponse = new ErrorRecordResponse(NOT_FOUND.value(), ex.getMessage(), null);
        return status(NOT_FOUND).body(errorResponse);
    }

}