package com.ead.authuser.exception.dto;

import com.ead.authuser.exception.enums.ApiErrorTitle;
import com.ead.authuser.exception.enums.ApiErrorType;

import java.util.List;

public class ApiErrorResponseBuilder {

    private String type;
    private Integer status;
    private String title;
    private ErrorDetail error;
    private List<ErrorDetail> errors;

    private final ApiErrorResponse apiErrorResponse = new ApiErrorResponse();

    public ApiErrorResponseBuilder type(String type){
        apiErrorResponse.setType(type);
        return this;
    }

    public ApiErrorResponseBuilder status(Integer status){
        apiErrorResponse.setStatus(status);
        return this;
    }

    public ApiErrorResponseBuilder title(String title){
        apiErrorResponse.setTitle(title);
        return this;
    }

    public ApiErrorResponseBuilder error(ErrorDetail error){
        apiErrorResponse.setError(error);
        return this;
    }

    public ApiErrorResponseBuilder errors(List<ErrorDetail> errors){
        apiErrorResponse.setErrors(errors);
        return this;
    }

    public ApiErrorResponse build(){
        return this.apiErrorResponse;
    }

}
