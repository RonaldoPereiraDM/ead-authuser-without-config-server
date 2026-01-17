package com.ead.authuser.exception.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorDetail(
        String detail,
        String fieldError,
        String fieldErrorValue
) { }