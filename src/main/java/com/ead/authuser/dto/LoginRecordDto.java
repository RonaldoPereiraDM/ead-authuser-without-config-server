package com.ead.authuser.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRecordDto(
        @NotBlank String username,
        @NotBlank String password
) { }