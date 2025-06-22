package com.ead.authuser.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@JsonIgnoreProperties(allowGetters = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(
        name = "InstructorRecordDto",
        description = "Corpo da requisição o identificador único do usuário que será salvo como instrutor de um curso",
        example = """
                {
                    "userId": "28a0cf7e-9f79-49a5-9673-951ddcccebb5"
                }
                """
)
public record InstructorRecordDto(
        @Schema(
                description = "identificador único do usuário",
                example = "28a0cf7e-9f79-49a5-9673-951ddcccebb5",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "UserId is mandatory")
        UUID userId
) { }