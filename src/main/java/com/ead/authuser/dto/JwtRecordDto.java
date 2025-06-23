package com.ead.authuser.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(
        description = "Resposta de erro padronizada da API",
        type = "object"
)
public record JwtRecordDto(
        @Schema(
                description = "Token de acesso para autenticação e autorização",
                example = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJlNDI1OGYxNy00MjU5LTRkZjYtODEwYS05NjcwMjUxNzVmZDgiLCJyb2xlcyI6IlJPTEVfSU5TVFJVQ1RPUixST0xFX1VTRVIiLCJpYXQiOjE3NTA2MzM3ODEsImV4cCI6MTc1MDY0ODE4MX0.Fywe5hltRCVeqm8OcoGUL_NVCxUk4rmqanppvxZTukkXyUv-7eQs3URyYztivyjpIxcAjTm6aWlSDrZw_svX4Q"
        )
        @NotBlank String token,

        @Schema(description = "Tipo do token", example = "400")
        String type
) {
    public JwtRecordDto(@NotBlank String token) {
        this(token, "Bearer");
    }
}