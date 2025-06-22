package com.ead.authuser.exception;

import com.ead.authuser.dto.CourseRecordDto;
import com.ead.authuser.dto.UserResponseDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(
        description = "Resposta de erro padronizada da API",
        type = "object"
)
@ArraySchema(
        schema = @Schema(implementation = ErrorRecordResponse.class)
)
public record ErrorRecordResponse(
        @Schema(description = "Código numérico do erro", example = "400")
        int errorCode,
        @Schema(description = "Mensagem descritiva do erro", example = "Dados inválidos")
        String errorMessage,
        @Schema(
                description = "Detalhes específicos dos erros de validação",
                example = """
           {
             "email": "Email inválido",
             "nome": "Nome é obrigatório"
           }
           """
        )
        Map<String, String>errosDetails
) { }