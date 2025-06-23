package com.ead.authuser.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(
        description = "Dados de usuário necessário para login"
)
public record LoginRecordDto(
        @Schema(
                description = "User name do usuário",
                example = "ronaldo.silva"
        )
        @NotBlank String username,

        @Schema(
                description = "Senha do usuário",
                example = "RONA@ldo1943543545"
        )
        @NotBlank String password
) { }