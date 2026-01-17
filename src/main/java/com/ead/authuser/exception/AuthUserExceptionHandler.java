package com.ead.authuser.exception;

import com.ead.authuser.exception.dto.ApiErrorResponse;
import com.ead.authuser.exception.dto.ErrorDetail;
import com.ead.authuser.exception.enums.ApiErrorTitle;
import com.ead.authuser.exception.enums.ApiErrorType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.ResponseEntity.status;

@ControllerAdvice
public class AuthUserExceptionHandler extends ResponseEntityExceptionHandler {

    private final Logger logger = LoggerFactory.getLogger(AuthUserExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorRecordResponse> handlerNotFoundException(NotFoundException ex){
        logger.warn("Init handlerNotFoundException");
        var errorResponse = new ErrorRecordResponse(NOT_FOUND.value(), ex.getMessage(), null);
        logger.warn("End handlerNotFoundException");
        return status(NOT_FOUND).body(errorResponse);
    }

//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<ErrorRecordResponse> handlerMethodArgumentNotValidException(MethodArgumentNotValidException ex){
//        Map<String,String> errors = new HashMap<>();
//        logger.error("MethodArgumentNotValidException message: {}", ex.getMessage());
//
//        ex.getBindingResult().getAllErrors().forEach(error ->{
//            String fieldName = ((FieldError) error).getField();
//            String errorMessage = error.getDefaultMessage();
//            errors.put(fieldName, errorMessage);
//        });
//
//        var errorResponse = new ErrorRecordResponse(
//                BAD_REQUEST.value(),
//                "Error: Validation failed",
//                errors
//        );
//        return status(BAD_REQUEST).body(errorResponse);
//    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        logger.warn("Init handleMethodArgumentNotValid");

        //getObjectName retorna nome do dto
        //getRejectedValue() mostra o valor inválido do campo
        ex.getBindingResult().getAllErrors().forEach(e -> {
            System.out.println("-----");
            System.out.println("Fields: " + ((FieldError) e).getField());
            System.out.println("fieldMessageError: " + e.getDefaultMessage());
            System.out.println("RejectedValue: " + ((FieldError) e).getRejectedValue());
            System.out.println("-----");
        });

        List<ErrorDetail> errors = ex.getBindingResult().getAllErrors().stream()
                .map(e -> {
                    String fieldErrorValue = null;
                    if(((FieldError) e).getRejectedValue() != null){
                        fieldErrorValue = ((FieldError) e).getRejectedValue().toString();
                    }
                    return new ErrorDetail(e.getDefaultMessage(), ((FieldError) e).getField(), fieldErrorValue);
                }).toList();

        ApiErrorResponse responseBody = ApiErrorResponse.builder()
                .type(ApiErrorType.INVALID_DATA.getMessage())
                .title(ApiErrorTitle.INVALID_DATA.getMessage())
                .status(status.value())
                .errors(errors).build();

        logger.warn("End handleMethodArgumentNotValid");
        return handleExceptionInternal(ex, responseBody, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }
}