package com.ead.authuser.exception;

import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.dto.UserResponseDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(
        description = "Standardized API error response",
        type = "object"
)
@ArraySchema(
        schema = @Schema(implementation = ErrorRecordResponse.class)
)
public record ErrorRecordResponse(
        @Schema(
                description = "Numeric HTTP status code indicating the type of error",
                example = "400"
        )
        int errorCode,
        @Schema(
                description = "Human-readable error message describing what went wrong",
                example = "Invalid data provided"
        )
        String errorMessage,
        @Schema(
                description = "Map of field-level validation errors. Keys represent field names and values contain specific error messages for each field",
                example = """
           {
             "email": "Email inválido",
             "nome": "Nome é obrigatório"
           }
           """
        )
        Map<String, String> errosDetails
) { }