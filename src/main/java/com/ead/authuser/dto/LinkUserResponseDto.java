package com.ead.authuser.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LinkUserResponseDto(
        @Schema(
                description = "Referência ao próprio recurso",
                example = "self"
        )
        String rel,
        @Schema(
                description = "Um link de acesso ao próprio recurso",
                example = "http://localhost:8087/ead-authuser/users/8ba18953-9093-45b0-9509-d4cbe5806409"
        )
        String href
) {
}