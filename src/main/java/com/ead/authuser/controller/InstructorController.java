package com.ead.authuser.controller;

import com.ead.authuser.dto.InstructorRecordDto;
import com.ead.authuser.dto.ResponsePageUserDto;
import com.ead.authuser.exception.ErrorRecordResponse;
import com.ead.authuser.models.UserModel;
import com.ead.authuser.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.OK;
import static org.springframework.http.ResponseEntity.status;


@RestController
@Tag(name = "InstructorController", description = "API para cadastrar usuário do tipo Instrutor de curso.")
@SecurityRequirement(name = "Bearer Authentication")
@RequestMapping("/instructors")
public class InstructorController {

    private final UserService userService;

    public InstructorController(UserService userService) {
        this.userService = userService;
    }

    @Operation(
            summary = "Cadastrar instrutor",
            description = """
                    End point responsável por cadastrar um instrutor de um curso.
                    Esta ação é exclusiva para usuário do tipo ADMIN.
                    """
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Cadastro de instrutor de curso feito com sucesso.",
                    content = @Content(
                            schema = @Schema(implementation = InstructorRecordDto.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos na requisição",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Token inválido, expirado ou ausente",
                    content = @Content(schema = @Schema(implementation = ErrorRecordResponse.class))
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = """
                Acesso negado por falta de permissões. Ocorre quando:
                - Usuário não possui role ADMIN
                - Token válido mas sem autorização para este recurso da API
                - Token inválido
                """,
                    content = @Content(schema = @Schema(implementation = ErrorRecordResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Erro interno do sistema",
                    content = @Content(
                            schema = @Schema(implementation = ErrorRecordResponse.class)
                    )
            )
    })
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping("/subscription")
    public ResponseEntity<Object> saveSubscriptionInstructor(
            @RequestBody @Valid InstructorRecordDto instructorRecordDto
    ) {
        UserModel userModel = userService.findbyId(instructorRecordDto.userId()).get();
        userModel = userService.registerInstructor(userModel);
        return status(OK).body(userModel);
    }
}